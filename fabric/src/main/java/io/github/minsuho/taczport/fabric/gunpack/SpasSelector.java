package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Set;
import java.util.UUID;

final class SpasSelector {
    static final Set<String> CLIPS = Set.of("switch_semi", "switch_semi_empty", "switch_pump", "switch_pump_empty");

    private final UUID session;
    private final long equipment;
    private final int slot;
    private final UUID item;
    private final PackDisplayAssets.Loaded model;
    private long frame = Long.MIN_VALUE;
    private long started;
    private boolean targetBurst;
    private boolean displayedBurst;
    private boolean holding;
    private PackAnimation clip;
    private InspectAudio.Track audio;
    final Quaternionf priorCamera = new Quaternionf();
    private final Quaternionf actionCamera = new Quaternionf();

    static PackAnimation read(JsonObject source) {
        var animation = PackAnimation.read(source, false);
        // The Forge runner ends at its last channel or effect key, before any declared padding.
        float end = 0f;
        for (var bone : animation.bones().values()) {
            end = Math.max(end, lastKey(bone.position()));
            end = Math.max(end, lastKey(bone.rotation()));
            end = Math.max(end, lastKey(bone.scale()));
        }
        if (source.get("sound_effects") instanceof JsonObject sounds) {
            for (String key : sounds.keySet()) {
                end = Math.max(end, Float.parseFloat(key));
            }
        }
        if (!Float.isFinite(end) || end <= 0f || end > 60f) {
            throw new IllegalArgumentException("Invalid SPAS-12 selector end");
        }
        return new PackAnimation(end, animation.bones());
    }

    private static float lastKey(PackAnimation.Track track) {
        return track == null ? 0f : track.keys().getLast().time();
    }

    SpasSelector(UUID session, long equipment, int slot, UUID item, PackDisplayAssets.Loaded model, boolean burst) {
        this.session = session;
        this.equipment = equipment;
        this.slot = slot;
        this.item = item;
        this.model = model;
        targetBurst = displayedBurst = burst;
    }

    boolean matches(UUID session, long equipment, int slot, UUID item, PackDisplayAssets.Loaded model) {
        return this.session.equals(session) && this.equipment == equipment && this.slot == slot
                && this.item.equals(item) && this.model == model;
    }

    void synchronize(boolean burst) {
        clip = null;
        audio = null;
        priorCamera.identity();
        actionCamera.identity();
        targetBurst = displayedBurst = burst;
    }

    void approve(boolean burst) {
        targetBurst = burst;
    }

    void copyWorldCamera(float weight, Quaternionf target) {
        // Forge scales the angle of the last authored sample. The hand submitter owns its reset.
        var sample = worldCameraSample();
        double halfAngle = Math.acos(Math.clamp(sample.w, -1f, 1f));
        double adjusted = (float) halfAngle * weight;
        float axisScale = (float) (Math.sin(adjusted) / Math.sin(halfAngle));
        target.set(sample.x * axisScale, sample.y * axisScale, sample.z * axisScale,
                (float) Math.cos(adjusted));
    }

    boolean hasWorldCamera() {
        return worldCameraSample().w < 1f;
    }

    private Quaternionf worldCameraSample() {
        return actionCamera.equals(0f, 0f, 0f, 1f) ? priorCamera : actionCamera;
    }

    void sampleActionCamera(String action, PackAnimation clip, PackAnimation idle, float seconds, Layer base, boolean inspecting) {
        actionCamera.identity();
        if (inspecting || clip == idle) {
            return;
        }
        if ("shoot".equals(action)) {
            if (!InspectPose.camera(clip, seconds, null, actionCamera)) {
                return;
            }
            var rotation = rotationLog(actionCamera);
            actionCamera.identity();
            if (base != null && InspectPose.camera(base.clip, base.seconds, null, actionCamera)) {
                rotation.add(rotationLog(actionCamera));
            }
            // The Forge gun-kick track adds quaternion logarithms to the base sample.
            float angle = rotation.length();
            float factor = angle == 0f ? 0f : (float) Math.sin(angle) / angle;
            actionCamera.set(rotation.x * factor, rotation.y * factor, rotation.z * factor, (float) Math.cos(angle));
            float norm = (float) Mth.fastInvSqrt(actionCamera.lengthSquared());
            actionCamera.set(actionCamera.x * norm, actionCamera.y * norm, actionCamera.z * norm, actionCamera.w * norm);
        } else if ("reload_intro".equals(action) || "reload_intro_empty".equals(action)
                || "reload_tactical".equals(action) || "reload_empty".equals(action)
                || "reload_loop".equals(action) || "reload_end".equals(action)) {
            InspectPose.camera(clip, seconds, null, actionCamera);
        }
    }

    private static Vector3f rotationLog(Quaternionf q) {
        float invNorm = (float) Mth.fastInvSqrt(q.lengthSquared());
        float x = q.x * invNorm;
        float y = q.y * invNorm;
        float z = q.z * invNorm;
        float w = q.w * invNorm;
        float axisSquared = x * x + y * y + z * z;
        double norm = Math.sqrt(axisSquared + w * w);
        double scale = axisSquared == 0f ? 0d : Math.acos(Math.clamp(w / norm, -1d, 1d)) / Math.sqrt(axisSquared);
        return new Vector3f((float) (x * scale), (float) (y * scale), (float) (z * scale));
    }

    void frame(long now, boolean empty, SoundManager manager, LocalPlayer player) {
        if (frame == now) {
            return;
        }
        if (holding) {
            holding = false;
            clip = null;
            audio = null;
            started = now;
            if (displayedBurst != targetBurst) {
                displayedBurst = targetBurst;
                String name = (displayedBurst ? "switch_semi" : "switch_pump") + (empty ? "_empty" : "");
                clip = model.model().clips().get(name);
                if (clip != null) {
                    audio = model.model().inspectAudio().track(name, now, clip.duration());
                }
            }
        } else if (frame != Long.MIN_VALUE && now > started) {
            // Forge's static base has no advancing keys. Its holding flag is set on the next update.
            holding = clip == null || (now - started) / 1e9d > clip.duration();
        } else {
            started = now;
        }
        frame = now;
        if (audio != null) {
            audio.advance(manager, player, now);
        }
    }

    Layer layer(boolean empty) {
        if (clip != null) {
            return new Layer(clip, Math.min((frame - started) / 1e9f, clip.duration()));
        }
        if (displayedBurst == targetBurst) {
            return null;
        }
        String idle = displayedBurst ? empty ? "static_idle_semi_caught" : "static_idle_semi" : "static_idle";
        var pose = model.model().clips().get(idle);
        return pose == null ? null : new Layer(pose, 0f);
    }

    record Layer(PackAnimation clip, float seconds) {}
}
