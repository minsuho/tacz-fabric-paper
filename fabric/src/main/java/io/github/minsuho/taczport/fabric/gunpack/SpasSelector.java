package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import org.joml.Quaternionf;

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
        targetBurst = displayedBurst = burst;
    }

    void approve(boolean burst) {
        targetBurst = burst;
    }

    void copyWorldCamera(float weight, Quaternionf target) {
        // Forge scales the angle of the last authored sample. The hand submitter owns its reset.
        double halfAngle = Math.acos(Math.clamp(priorCamera.w, -1f, 1f));
        double adjusted = (float) halfAngle * weight;
        float axisScale = (float) (Math.sin(adjusted) / Math.sin(halfAngle));
        target.set(priorCamera.x * axisScale, priorCamera.y * axisScale, priorCamera.z * axisScale,
                (float) Math.cos(adjusted));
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
