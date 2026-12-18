package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;


final class P90WalkPose {
    private static final float UNIT = 1f / 16f;
    private static final float RAD = (float) Math.PI / 180f;
    private static final long FORWARD_BLEND = 400_000_000L, AIM_BLEND = 300_000_000L;
    private static final PackAnimation EMPTY = new PackAnimation(1, Map.of());
    private final GunPackModel model;
    private final int mount, root, constraint;
    private final Matrix4f mountInverse, baseConstraint, fabricMount;
    private final PackAnimation base;
    private final Tracks tracks;
    private final long equipment;
    private float blendFrom;
    private float replacesBob;
    private Layer active;
    private long start, last;
    private float anchor;
    private Motion source = Motion.none(), movement = Motion.none();

    private enum Layer {
        STILL(FORWARD_BLEND), FORWARD(FORWARD_BLEND), AIMING(AIM_BLEND), COOLING(AIM_BLEND);
        final long blend;
        Layer(long blend) { this.blend = blend; }
    }
    private record Motion(Vector3f position, Quaternionf rotation) {
        static Motion none() { return new Motion(new Vector3f(), new Quaternionf()); }
        Motion blend(Motion to, float amount) {
            return new Motion(new Vector3f(position).lerp(to.position, amount), new Quaternionf(rotation).slerp(to.rotation, amount));
        }
        Motion add(Motion to) {
            var angles = rotation.getEulerAnglesZYX(new Vector3f()).add(to.rotation.getEulerAnglesZYX(new Vector3f()));
            return new Motion(new Vector3f(position).add(to.position), new Quaternionf().rotationZYX(angles.z, angles.y, angles.x));
        }
    }
    record Tracks(PackAnimation forward, PackAnimation aiming, PackAnimation idle, int cooldownMillis,
                  long burstCooldownMillis) {
        static Tracks read(Path root, JsonObject definition) throws IOException {
            int rpm = definition.get("rpm").getAsInt();
            double burstInterval = definition.getAsJsonObject("burst_data").get("min_interval").getAsDouble();
            if (rpm <= 0 || !Double.isFinite(burstInterval) || burstInterval < 0) {
                throw new IllegalArgumentException("Invalid P90 firing interval");
            }
            var tracks = GunPackModel.json(GunPackModel.resource(root, "assets", "tacz:rifle_default",
                    "animations/", ".animation.json")).getAsJsonObject("animations");
            return new Tracks(P90WalkPose.read(tracks, "walk_forward"), P90WalkPose.read(tracks, "walk_aiming"),
                    P90WalkPose.read(tracks, "idle"), 60_000 / rpm, (long) (burstInterval * 1000));
        }
    }

    P90WalkPose(GunPackModel model, OpticPackModel optic, long equipment) {
        this.model = model;
        this.equipment = equipment;
        tracks = model.p90Walk();
        mount = optic.mount();
        root = GunPackModel.boneIndex(model.bones(), "root");
        constraint = GunPackModel.boneIndex(model.bones(), "constraint");
        base = model.clips().get("static_idle");
        var staticMotion = Motion.none();
        mountInverse = path(mount, staticMotion, false).invert();
        baseConstraint = path(constraint, staticMotion, true);
        var bone = model.bones().get(mount);
        fabricMount = GunPackModel.bindTransform(model.bones(), mount).translate(bone.pivot());
    }

    boolean matches(GunPackModel model, long equipment) {
        return this.model == model && this.equipment == equipment;
    }

    float replacesBob() {
        return replacesBob;
    }

    private static PackAnimation read(com.google.gson.JsonObject tracks, String name) {
        var clip = PackAnimation.read(tracks.getAsJsonObject(name), false);
        if (!clip.bones().keySet().equals(java.util.Set.of("root"))) { throw new IllegalArgumentException("unsupported rifle track " + name); }
        return clip;
    }

    private static Quaternionf rotation(Vector3f angles) {
        return new Quaternionf().rotationZYX(angles.z * RAD, angles.y * RAD, angles.x * RAD);
    }

    private static Motion readRoot(PackAnimation clip, float seconds) {
        var transform = clip.sample("root", seconds, EMPTY);
        return new Motion(new Vector3f(transform.position()).mul(UNIT, -UNIT, UNIT), rotation(transform.rotation()));
    }

    void tick(long now, float distance, float aim, boolean walking, long shotAt, boolean burst) {
        long delta = active == null ? 0 : Math.max(0, now - last);
        long cooldownMillis = burst ? tracks.burstCooldownMillis() : tracks.cooldownMillis();
        boolean cooling = shotAt != Kar98HandPose.NO_ACTION
                && Math.floorDiv(now, 1_000_000L) - Math.floorDiv(shotAt, 1_000_000L) < cooldownMillis;
        Layer next = !walking ? Layer.STILL : cooling ? Layer.COOLING : aim > .5f ? Layer.AIMING : Layer.FORWARD;
        if (next != active) {
            start = active == null ? now - next.blend : now - delta;
            active = next;
            if (next == Layer.FORWARD) {
                anchor = distance;
            }
            source = movement;
            blendFrom = replacesBob;
        }
        PackAnimation clip = switch (active) {
            case FORWARD -> tracks.forward();
            case AIMING -> tracks.aiming();
            case COOLING -> tracks.idle();
            case STILL -> null;
        };
        float phase = active == Layer.COOLING ? (now - start) / 1e9f
                : (distance - anchor) % 2f * .5f + delta / 1e9f;
        var target = clip == null ? Motion.none() : readRoot(clip, phase % clip.duration());
        float t = Math.clamp((float) (now - start) / active.blend, 0f, 1f);
        float x = 1f - t;
        float blend = 1f - x * x * x;
        movement = source.blend(target, blend);
        replacesBob = net.minecraft.util.Mth.lerp(blend, blendFrom, walking ? 1f : 0f);
        last = now;
    }

    private Matrix4f path(int i, Motion m, boolean constraining) {
        var b = model.bones().get(i);
        int parent = b.parent();
        var pose = parent < 0 ? new Matrix4f() : path(parent, m, constraining);
        if (i == root) { pose.translate(m.position()); }
        var p = new Vector3f(b.pivot());
        if (parent >= 0) { p.sub(model.bones().get(parent).pivot()); }
        pose.translate(p.x * UNIT, -p.y * UNIT + (parent < 0 && !constraining ? 1.5f : 0), p.z * UNIT);
        if (i == root && constraining) { pose.rotate(m.rotation()); }
        pose.rotate(rotation(b.rotation()));
        if (i == root && !constraining) { pose.rotate(m.rotation()); }
        return pose;
    }

    Matrix4f difference(GlockPackRender.Pose f, Matrix4f placement) {
        // Compare the same action pose with and without locomotion in Fabric hand coordinates.
        // Applying this difference preserves the action and transforms shared by the gun and optic.
        float constraintWeight = f.aim();
        var mirror = new Matrix4f().scaling(f.leftHanded() ? -1f : 1f, 1f, 1f);
        var inModel = new Matrix4f(mirror).mul(placement).mul(fabricMount).scale(16, -16, 16).mul(mountInverse);
        var action = f.clip() == f.idle() ? readRoot(base, 0) : readRoot(f.clip(), f.seconds());
        var weights = base.sample("constraint", 0, EMPTY);
        var position = new Vector3f(weights.position()).absolute();
        var rotation = new Vector3f(weights.rotation()).absolute();
        if (f.clip() != f.idle()) {
            var current = f.clip().sample("constraint", f.seconds(), EMPTY);
            position.max(new Vector3f(current.position()).absolute());
            rotation.max(new Vector3f(current.rotation()).absolute());
        }
        var standing = mount(new Matrix4f(inModel), mirror, action, position, rotation, constraintWeight);
        var walked = mount(inModel, mirror, action.add(movement), position, rotation, constraintWeight);
        return walked.mul(standing.invert());
    }

    private Matrix4f mount(Matrix4f stage, Matrix4f mirror, Motion pose,
                          Vector3f position, Vector3f rotation, float weight) {
        var joint = path(constraint, pose, true);
        var pivot = joint.getTranslation(new Vector3f());
        var offset = baseConstraint.getTranslation(new Vector3f()).sub(pivot);
        stage.transformDirection(offset);
        offset.mul(position.x - 1, position.y - 1, 1 - position.z);
        var angles = joint.getEulerAnglesZYX(new Vector3f()).sub(baseConstraint.getEulerAnglesZYX(new Vector3f()));
        angles.mul(rotation.x - 1, rotation.y - 1, rotation.z - 1).mul(weight);
        pivot.y += 1.5f;
        stage.translate(pivot).rotateX(angles.x).rotateY(angles.y).rotateZ(angles.z).translate(pivot.negate());
        stage.m30(stage.m30() - offset.x * weight);
        stage.m31(stage.m31() - offset.y * weight);
        stage.m32(stage.m32() + offset.z * weight);
        return stage.mul(path(mount, pose, false)).scale(UNIT, -UNIT, UNIT).mulLocal(mirror);
    }
}
