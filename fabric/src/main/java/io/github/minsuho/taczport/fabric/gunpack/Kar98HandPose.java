package io.github.minsuho.taczport.fabric.gunpack;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

final class Kar98HandPose {
    static final String HOST = "tacz:kar98";
    static final long NO_ACTION = Long.MIN_VALUE;
    private static final float UNIT = 1f / 16f;
    private static final float RADIANS = (float) Math.PI / 180f;
    private static final long SHOT_COOLDOWN_MS = 240;
    private static final long WALK_BLEND_NS = 300_000_000L;
    private static final long BOLT_BLEND_NS = 50_000_000L;
    private static final long CAMERA_OPTION_BLEND_NS = 50_000_000L;

    private final GunPackModel model;
    private final OpticPackModel optic;
    private final RifleTracks rifle;
    private final long equipment;
    private final int mount;
    private final int constraint;
    private final int root;
    private final Matrix4f restMountInverse;
    private final Matrix4f originConstraint;
    private final Matrix4f restFabricMount;
    private final PackAnimation empty = new PackAnimation(1, Map.of());
    private final PackAnimation idle;
    private final PackAnimation shot;
    private final PackAnimation bolt;
    private final Quaternionf previousCamera = new Quaternionf();
    private final Quaternionf camera = new Quaternionf();
    private final Quaternionf shownCamera = new Quaternionf();
    private final Quaternionf cameraBlendFrom = new Quaternionf();
    private boolean cameraMotion;
    private boolean cameraInitialized;
    private long cameraBlendAt = NO_ACTION;
    private Motion from = Motion.empty();
    private Motion movement = Motion.empty();
    private Motion mixed;
    private Layer layer;
    private long blendAt;
    private long lastFrame;
    private float targetPhase;
    private Vector3f translationWeight;
    private Vector3f rotationWeight;

    Kar98HandPose(GunPackModel model, OpticPackModel optic, RifleTracks rifle, long equipment, long now) {
        this.model = model;
        this.optic = optic;
        this.rifle = rifle;
        this.equipment = equipment;
        lastFrame = now;
        mount = optic.mount();
        constraint = GunPackModel.boneIndex(model.bones(), "constraint");
        root = GunPackModel.boneIndex(model.bones(), "root");
        idle = model.clips().get("static_idle");
        shot = model.clips().get("shoot_scope");
        bolt = model.clips().get("bolt_scope");
        restMountInverse = path(mount, Motion.empty(), false).invert();
        originConstraint = path(constraint, Motion.empty(), true);
        restFabricMount = bind(mount).translate(model.bones().get(mount).pivot());
    }

    boolean matches(GunPackModel model, OpticPackModel optic, long equipment) {
        return this.model == model && this.optic == optic && this.equipment == equipment;
    }

    void tick(long now, float distance, float aim, long shotAt, long boltAt, boolean walking) {
        previousCamera.set(camera);
        updateMovement(now, distance, aim, shotAt, walking);
        lastFrame = now;

        mixed = sample(idle, 0f);
        var initial = idle.sample("constraint", 0f, empty);
        translationWeight = new Vector3f(initial.position()).absolute();
        rotationWeight = new Vector3f(initial.rotation()).absolute();

        // The bolt replaces the main track. The shot and walking tracks then add their motion.
        if (boltAt != NO_ACTION) {
            float age = (now - boltAt) / 1e9f;
            if (age < bolt.duration()) {
                float blend = easeOut((float) (now - boltAt) / BOLT_BLEND_NS);
                mixed = mixed.lerp(sample(bolt, age), blend);
                var weights = bolt.sample("constraint", age, empty);
                translationWeight.lerp(new Vector3f(weights.position()).absolute(), blend);
                rotationWeight.lerp(new Vector3f(weights.rotation()).absolute(), blend);
            }
        }
        if (shotAt != NO_ACTION) {
            float age = (now - shotAt) / 1e9f;
            if (age < shot.duration()) {
                mixed = mixed.add(sample(shot, age));
                var weights = shot.sample("constraint", age, empty);
                translationWeight.max(new Vector3f(weights.position()).absolute());
                rotationWeight.max(new Vector3f(weights.rotation()).absolute());
            }
        }
        mixed = mixed.add(movement);
        camera.set(mixed.camera);
    }

    private void updateMovement(long now, float distance, float aim, long shotAt, boolean walking) {
        if (!walking) {
            if (layer != null) {
                movement = Motion.empty();
                layer = null;
            }
            return;
        }
        long delta = Math.max(0, now - lastFrame);
        boolean cooling = shotAt != NO_ACTION && now / 1_000_000L - shotAt / 1_000_000L < SHOT_COOLDOWN_MS;
        Layer next = cooling ? Layer.IDLE : aim > .5f ? Layer.AIM : Layer.WALK;
        if (next != layer) {
            from = movement;
            layer = next;
            blendAt = now;
            targetPhase = 0f;
        }
        if (layer == Layer.IDLE) {
            targetPhase += delta / 1e9f;
        } else {
            targetPhase = distance % 2f * .5f + delta / 1e9f;
        }
        PackAnimation clip = rifle.clip(layer);
        float blend = easeOut((float) (now - blendAt + delta) / WALK_BLEND_NS);
        movement = from.lerp(sample(clip, targetPhase % clip.duration()), blend);
    }

    private Quaternionf handCamera(float scale, boolean enabled) {
        if (cameraInitialized && enabled != cameraMotion) {
            cameraBlendFrom.set(shownCamera);
            cameraBlendAt = lastFrame;
        }
        cameraMotion = enabled;
        cameraInitialized = true;
        var target = shownCamera.identity();
        if (enabled) {
            target.slerp(previousCamera, scale);
        }
        if (cameraBlendAt != NO_ACTION) {
            float progress = (float) (lastFrame - cameraBlendAt) / CAMERA_OPTION_BLEND_NS;
            if (progress < 1f) {
                cameraBlendFrom.slerp(target, easeOut(progress), target);
            } else {
                cameraBlendAt = NO_ACTION;
            }
        }
        return target;
    }

    Matrix4f place(GlockPackRender.Pose frame, Matrix4f placement, boolean cameraMotion) {
        var mirror = new Matrix4f().scaling(frame.leftHanded() ? -1f : 1f, 1f, 1f);
        float aim = frame.aim();
        float cameraScale = 1f - aim + aim / (float) Math.sqrt(optic.zoom());
        // The setting gates the hand-camera correction, while the tracks and constraint keep updating.
        var stage = new Matrix4f().rotate(handCamera(cameraScale, cameraMotion));
        // Enter the Bedrock model basis for the joint constraint, then return to the Fabric mount basis.
        stage.mul(mirror).mul(placement).mul(restFabricMount).scale(16f, -16f, 16f).mul(restMountInverse);
        var constraintPose = path(constraint, mixed, true);
        var pivot = constraintPose.getTranslation(new Vector3f());
        var translation = originConstraint.getTranslation(new Vector3f()).sub(pivot);
        stage.transformDirection(translation);
        translation.mul(translationWeight.x - 1f, translationWeight.y - 1f, 1f - translationWeight.z);
        var angles = constraintPose.getEulerAnglesZYX(new Vector3f())
                .sub(originConstraint.getEulerAnglesZYX(new Vector3f()));
        angles.mul(rotationWeight.x - 1f, rotationWeight.y - 1f, rotationWeight.z - 1f).mul(aim);
        pivot.y += 1.5f;
        stage.translate(pivot).rotateX(angles.x).rotateY(angles.y).rotateZ(angles.z).translate(pivot.negate());
        stage.m30(stage.m30() - translation.x * aim);
        stage.m31(stage.m31() - translation.y * aim);
        stage.m32(stage.m32() + translation.z * aim);
        return stage.mul(path(mount, mixed, false)).scale(UNIT, -UNIT, UNIT).mulLocal(mirror);
    }

    private Matrix4f path(int index, Motion motion, boolean constraintPath) {
        var bone = model.bones().get(index);
        int parent = bone.parent();
        var pose = parent < 0 ? new Matrix4f() : path(parent, motion, constraintPath);
        boolean animated = index == root;
        if (animated) {
            pose.translate(motion.position);
        }
        var pivot = new Vector3f(bone.pivot());
        if (parent >= 0) {
            pivot.sub(model.bones().get(parent).pivot());
        }
        float baseHeight = parent < 0 && !constraintPath ? 1.5f : 0f;
        pose.translate(pivot.x * UNIT, -pivot.y * UNIT + baseHeight, pivot.z * UNIT);
        if (animated && constraintPath) {
            pose.rotate(motion.rotation);
        }
        pose.rotate(euler(bone.rotation(), false));
        if (animated && !constraintPath) {
            pose.rotate(motion.rotation);
        }
        return pose;
    }

    private Matrix4f bind(int index) {
        var bone = model.bones().get(index);
        var pivot = bone.pivot();
        var pose = bone.parent() < 0 ? new Matrix4f() : bind(bone.parent());
        pose.translate(pivot);
        GunPackModel.rotate(pose, bone.rotation());
        return pose.translate(-pivot.x, -pivot.y, -pivot.z);
    }

    private Motion sample(PackAnimation clip, float seconds) {
        var part = clip.sample("root", seconds, empty);
        return new Motion(new Vector3f(part.position()).mul(UNIT, -UNIT, UNIT), euler(part.rotation(), false),
                euler(clip.sample("camera", seconds, empty).rotation(), true));
    }

    private static Quaternionf euler(Vector3f degrees, boolean view) {
        float z = view ? -degrees.z : degrees.z;
        return new Quaternionf().rotationZYX(z * RADIANS, degrees.y * RADIANS, degrees.x * RADIANS);
    }

    private static float easeOut(float progress) {
        float t = 1f - Math.clamp(progress, 0f, 1f);
        return 1f - t * t * t;
    }

    private enum Layer { IDLE, AIM, WALK }

    private record Motion(Vector3f position, Quaternionf rotation, Quaternionf camera) {
        static Motion empty() {
            return new Motion(new Vector3f(), new Quaternionf(), new Quaternionf());
        }

        Motion lerp(Motion to, float blend) {
            return new Motion(new Vector3f(position).lerp(to.position, blend),
                    new Quaternionf(rotation).slerp(to.rotation, blend), new Quaternionf(camera).slerp(to.camera, blend));
        }

        Motion add(Motion other) {
            var angles = rotation.getEulerAnglesZYX(new Vector3f()).add(other.rotation.getEulerAnglesZYX(new Vector3f()));
            return new Motion(new Vector3f(position).add(other.position),
                    new Quaternionf().rotationZYX(angles.z, angles.y, angles.x),
                    new Quaternionf(camera).mul(other.camera).normalize());
        }
    }

    record RifleTracks(PackAnimation idle, PackAnimation aiming, PackAnimation forward) {
        static RifleTracks read(Path root) throws IOException {
            var animations = GunPackModel.json(GunPackModel.resource(root, "assets",
                    "tacz:rifle_default", "animations/", ".animation.json")).getAsJsonObject("animations");
            return new RifleTracks(PackAnimation.read(animations.getAsJsonObject("idle"), false),
                    PackAnimation.read(animations.getAsJsonObject("walk_aiming"), false),
                    PackAnimation.read(animations.getAsJsonObject("walk_forward"), false));
        }

        PackAnimation clip(Layer layer) {
            return switch (layer) {
                case IDLE -> idle;
                case AIM -> aiming;
                case WALK -> forward;
            };
        }
    }
}
