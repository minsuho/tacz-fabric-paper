package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

final class M4A1WalkPose {
    private static final float UNIT = 1f / 16f;
    private static final float RAD = (float) Math.PI / 180f;
    private static final PackAnimation EMPTY = new PackAnimation(1, Map.of());

    private final GunPackModel model;
    private final long equipment;
    private final long idleAt;
    private final Vector3f rootPivot;
    private final Matrix4f jointRest;
    private Move movement = Move.STILL;
    private long started, previousFrame = Long.MIN_VALUE;
    private float anchor;
    private boolean hasWalked;
    private boolean sprintBlend;
    private boolean sprintJump;
    private long clipStarted;
    private final Quaternionf cameraBefore = new Quaternionf();
    private final Quaternionf cameraSample = new Quaternionf();
    private final Quaternionf cameraFrom = new Quaternionf();
    private Motion from = Motion.rest(), sampled = Motion.rest(), standing = Motion.rest();

    record Tracks(PackAnimation idle, PackAnimation aiming, PackAnimation forward,
                  PackAnimation backward, PackAnimation sideways,
                  PackAnimation runStart, PackAnimation run, PackAnimation runEnd,
                  PackAnimation runHold, int shotMillis) {
        static Tracks read(Path root, JsonObject definition) throws IOException {
            int rpm = definition.get("rpm").getAsInt();
            if (rpm <= 0 || rpm > 60_000) {
                throw new IllegalArgumentException("Invalid M4A1 firing interval");
            }
            var animations = GunPackModel.json(GunPackModel.resource(root, "assets", "tacz:rifle_default",
                    "animations/", ".animation.json")).getAsJsonObject("animations");
            return new Tracks(readTrack(animations, "idle"), readTrack(animations, "walk_aiming"),
                    readTrack(animations, "walk_forward"), optionalTrack(animations, "walk_backward"),
                    optionalTrack(animations, "walk_sideway"), optionalTrack(animations, "run_start"),
                    optionalTrack(animations, "run"), optionalTrack(animations, "run_end"),
                    optionalTrack(animations, "run_hold"), 60_000 / rpm);
        }

        private static PackAnimation readTrack(JsonObject animations, String id) {
            var clip = PackAnimation.read(animations.getAsJsonObject(id), false);
            var camera = clip.bones().get("camera");
            boolean knownChannels = clip.bones().keySet().equals(Set.of("root"))
                    || id.equals("run_end") && clip.bones().keySet().equals(Set.of("root", "camera"))
                    && camera.position() == null && camera.rotation() != null && camera.scale() == null;
            if (!knownChannels || clip.bones().get("root").scale() != null) {
                throw new IllegalArgumentException("Unsupported M4A1 movement channels: " + id);
            }
            return clip;
        }

        private static PackAnimation optionalTrack(JsonObject animations, String id) {
            if (!animations.has(id)) return null;
            try {
                return readTrack(animations, id);
            } catch (RuntimeException unavailable) {
                com.mojang.logging.LogUtils.getLogger().debug("M4A1 movement track unavailable: {}", id, unavailable);
                return null;
            }
        }

        boolean supportsSprint() {
            return runStart != null && run != null && runEnd != null;
        }

        boolean supports(Move direction) {
            return switch (direction) {
                case BACKWARD -> backward != null;
                case SIDEWAYS -> sideways != null;
                default -> true;
            };
        }
    }

    M4A1WalkPose(GunPackModel model, long equipment, long now) {
        this.model = model;
        this.equipment = equipment;
        idleAt = now;
        started = now - Move.STILL.blend;
        int root = GunPackModel.boneIndex(model.bones(), "root");
        rootPivot = toBedrock(model.bones().get(root).pivot());
        jointRest = jointBind(GunPackModel.boneIndex(model.bones(), "constraint"));
    }

    boolean matches(GunPackModel model, long equipment) {
        return this.model == model && this.equipment == equipment;
    }

    boolean hasWalked() {
        return hasWalked;
    }

    boolean continuesSprintJump() {
        return model.m4a1Walk().runHold() != null && (sprintJump || movement == Move.RUN_START
                || movement == Move.RUN || movement == Move.RUN_HOLD);
    }

    boolean sprintBlend() {
        return movement.sprint || sprintBlend;
    }

    void applyHandCamera(PoseStack poses, float aim, float zoom) {
        if (cameraBefore.x != 0f || cameraBefore.y != 0f || cameraBefore.z != 0f) {
            poses.mulPose(new Matrix4f().rotation(new Quaternionf().slerp(cameraBefore,
                    1f - aim + aim / (float) Math.sqrt(zoom))));
        }
    }

    boolean tick(long now, float distance, float rawAim, Move direction, long shotAt, boolean sprinting, boolean grounded) {
        if (now != previousFrame) {
            sprintJump = !grounded;
            hasWalked |= direction != Move.STILL;
            long delta = previousFrame == Long.MIN_VALUE ? 0 : Math.max(0, now - previousFrame);
            var tracks = model.m4a1Walk();
            standing = sample(tracks.idle(), (now - idleAt) / 1e9f);
            boolean cooling = shotAt != Long.MIN_VALUE
                    && Math.floorDiv(now, 1_000_000L) - Math.floorDiv(shotAt, 1_000_000L) < tracks.shotMillis();
            var next = direction == Move.STILL ? Move.STILL : cooling ? Move.COOLING : rawAim > .5f ? Move.AIMING : direction;
            if (sprinting) {
                if (movement == Move.RUN || movement == Move.RUN_HOLD || movement == Move.RUN_START
                        && pastClipEnd(previousFrame, tracks.runStart())) {
                    next = grounded ? Move.RUN : Move.RUN_HOLD;
                } else {
                    next = Move.RUN_START;
                }
            } else if (next == Move.STILL && (movement == Move.RUN || movement == Move.RUN_START
                    || movement == Move.RUN_HOLD || movement == Move.RUN_END && !pastClipEnd(previousFrame, tracks.runEnd()))) {
                next = Move.RUN_END;
            } else if (!grounded && next != Move.STILL) {
                // The Forge walk state shares its idle mode between shooting cooldown and airborne movement.
                next = movement == Move.COOLING || (cooling && movement != Move.AIR_IDLE)
                        ? Move.COOLING : Move.AIR_IDLE;
            }
            cameraBefore.set(cameraSample);
            if (next != movement) {
                from = previousFrame == Long.MIN_VALUE ? standing : sampled;
                sprintBlend = movement.sprint || next.sprint;
                // A landing changes the track, but Forge keeps the anchor from the start of this run.
                boolean anchorRun = next == Move.RUN && movement != Move.RUN_HOLD
                        || next == Move.RUN_HOLD && movement == Move.RUN_START;
                movement = next;
                clipStarted = now;
                cameraFrom.set(cameraSample);
                // Forge's runner advances the new blend on the frame that selects it.
                started = now - delta;
                if (next == Move.FORWARD || next == Move.BACKWARD || next == Move.SIDEWAYS || anchorRun) {
                    anchor = distance;
                }
            }
            float phase = ((distance - anchor) % 2f + 2f) % 2f * .5f;
            long blendAge = now - started;
            // Forge samples the incoming distance phase before advancing its runner during a blend.
            if (movement == Move.RUN) {
                phase *= tracks.run().duration();
            }
            if (blendAge >= movement.blend) {
                phase += delta / 1e9f;
                sprintBlend = false;
            }
            float clipSeconds = (now - clipStarted) / 1e9f;
            var target = switch (movement) {
                case STILL -> standing;
                case FORWARD -> sample(tracks.forward(), phase);
                case BACKWARD -> sample(tracks.backward(), phase);
                case SIDEWAYS -> sample(tracks.sideways(), phase);
                case AIMING -> sample(tracks.aiming(), phase);
                case COOLING, AIR_IDLE -> sample(tracks.idle(), (now - started) / 1e9f);
                case RUN_START -> sampleOnce(tracks.runStart(), clipSeconds);
                case RUN -> sample(tracks.run(), phase);
                case RUN_HOLD -> sample(tracks.runHold(), clipSeconds);
                case RUN_END -> sampleOnce(tracks.runEnd(), clipSeconds);
            };
            float remain = 1f - Math.clamp((float)blendAge / movement.blend, 0f, 1f);
            // Forge's runner uses a fourth power even though it names the easing method easeOutCubic.
            float weight = 1f - remain * remain * remain * remain;
            sampled = from.blend(target, weight);
            cameraSample.identity();
            if (movement == Move.RUN_END) {
                InspectPose.camera(tracks.runEnd(), clipSeconds, null, cameraSample);
            }
            cameraSample.slerp(cameraFrom, 1f - weight);
            previousFrame = now;
        }
        return movement != Move.STILL || now - started < Move.STILL.blend;
    }

    private boolean pastClipEnd(long lastFrame, PackAnimation clip) {
        return (lastFrame - clipStarted) / 1e9d > clip.duration();
    }

    Matrix4f offset(GlockPackRender.Pose frame, Matrix4f placement, float aim) {
        var action = motion(frame.clip().sample("root", frame.seconds(), frame.idle()));
        var weights = frame.idle().sample("constraint", 0f, EMPTY);
        var posWeight = new Vector3f(weights.position()).absolute();
        var angleWeight = new Vector3f(weights.rotation()).absolute();
        if (frame.clip() != frame.idle()) {
            var shot = frame.clip().sample("constraint", frame.seconds(), EMPTY);
            posWeight.max(new Vector3f(shot.position()).absolute());
            angleWeight.max(new Vector3f(shot.rotation()).absolute());
        }
        // Work in the pack's joint basis, then return to the existing Fabric sight placement.
        var basis = new Matrix4f(placement).scale(16f, -16f, 16f).translate(0, -1.5f, 0);
        var rest = constrained(new Matrix4f(basis), action.add(standing), posWeight, angleWeight, aim);
        var walk = constrained(basis, action.add(sampled), posWeight, angleWeight, aim);
        return walk.mul(rest.invert());
    }

    private Matrix4f constrained(Matrix4f basis, Motion motion, Vector3f position, Vector3f rotation, float aim) {
        var center = new Matrix4f().translation(motion.position).translate(rootPivot).rotate(motion.rotation)
                .translate(new Vector3f(rootPivot).negate()).mul(jointRest);
        var pivot = center.getTranslation(new Vector3f());
        var correction = jointRest.getTranslation(new Vector3f()).sub(pivot);
        basis.transformDirection(correction);
        correction.mul(position.x - 1, position.y - 1, 1 - position.z).mul(aim);
        var angles = center.getEulerAnglesZYX(new Vector3f()).sub(jointRest.getEulerAnglesZYX(new Vector3f()));
        angles.mul(rotation.x - 1, rotation.y - 1, rotation.z - 1).mul(aim);
        pivot.y += 1.5f;
        basis.translate(pivot).rotateXYZ(angles.x, angles.y, angles.z).translate(pivot.negate());
        basis.m30(basis.m30() - correction.x).m31(basis.m31() - correction.y).m32(basis.m32() + correction.z);
        pivot.set(rootPivot).add(0, 1.5f, 0);
        return basis.translate(motion.position).translate(pivot).rotate(motion.rotation).translate(pivot.negate());
    }

    private Matrix4f jointBind(int index) {
        var bone = model.bones().get(index);
        var pivot = new Vector3f(bone.pivot());
        int parent = bone.parent();
        var matrix = parent < 0 ? new Matrix4f() : jointBind(parent);
        if (parent >= 0) {
            pivot.sub(model.bones().get(parent).pivot());
        }
        return matrix.translate(toBedrock(pivot)).rotate(euler(bone.rotation()));
    }

    private static Vector3f toBedrock(Vector3f value) {
        return new Vector3f(value).mul(UNIT, -UNIT, UNIT);
    }

    private static Quaternionf euler(Vector3f value) {
        return new Quaternionf().rotationZYX(value.z * RAD, value.y * RAD, value.x * RAD);
    }

    private static Motion sample(PackAnimation clip, float phase) {
        return motion(clip.sample("root", phase % clip.duration(), EMPTY));
    }

    private static Motion sampleOnce(PackAnimation clip, float seconds) {
        return motion(clip.sample("root", Math.min(seconds, clip.duration()), EMPTY));
    }

    private static Motion motion(PackAnimation.Transform sample) {
        return new Motion(toBedrock(sample.position()), euler(sample.rotation()));
    }

    enum Move {
        STILL(.4f), FORWARD(.4f), BACKWARD(.4f), SIDEWAYS(.4f),
        AIMING(.3f), COOLING(.3f), AIR_IDLE(.6f),
        RUN_START(.2f, true), RUN(.2f, true), RUN_HOLD(.6f, true), RUN_END(.3f, true);

        final boolean sprint;
        final long blend;
        Move(float seconds) {
            this(seconds, false);
        }
        Move(float seconds, boolean sprint) {
            this.sprint = sprint;
            // The Forge controller widens the duration from Lua's float before converting to nanos.
            blend = (long) ((double) seconds * 1_000_000_000d);
        }
    }

    private record Motion(Vector3f position, Quaternionf rotation) {
        static Motion rest() { return new Motion(new Vector3f(), new Quaternionf()); }
        Motion blend(Motion other, float blend) {
            return new Motion(new Vector3f(position).lerp(other.position, blend),
                    new Quaternionf(rotation).slerp(other.rotation, blend));
        }
        Motion add(Motion other) {
            var angles = rotation.getEulerAnglesZYX(new Vector3f()).add(other.rotation.getEulerAnglesZYX(new Vector3f()));
            return new Motion(new Vector3f(position).add(other.position), new Quaternionf().rotationZYX(angles.z, angles.y, angles.x));
        }
    }
}
