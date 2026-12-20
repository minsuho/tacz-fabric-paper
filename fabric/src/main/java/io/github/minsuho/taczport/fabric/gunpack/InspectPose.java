package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class InspectPose {
    static final float ENTER_SECONDS = .2f;
    static final long ENTER_NANOS = (long) (ENTER_SECONDS * 1e9);
    private static final float RADIANS = (float) (Math.PI / 180);

    private InspectPose() {
    }

    static float trackEnd(PackAnimation clip, JsonObject animation) {
        float end = 0f;
        for (var channels : clip.bones().values()) {
            end = Math.max(end, Math.max(lastKey(channels.position()),
                    Math.max(lastKey(channels.rotation()), lastKey(channels.scale()))));
        }
        end = Math.max(end, lastEvent(animation, "sound_effects"));
        end = Math.max(end, lastEvent(animation, "particle_effects"));
        return end > 0f ? end : clip.duration();
    }

    private static float lastKey(PackAnimation.Track track) {
        return track == null ? 0f : track.keys().getLast().time();
    }

    private static float lastEvent(JsonObject animation, String field) {
        float end = 0f;
        if (animation.get(field) instanceof JsonObject events) {
            for (String key : events.keySet()) {
                try {
                    float seconds = Float.parseFloat(key);
                    if (Float.isFinite(seconds) && seconds > end) {
                        end = seconds;
                    }
                } catch (NumberFormatException ignored) {
                    // An invalid event time does not extend the track.
                }
            }
        }
        return end;
    }

    static float transition(float seconds) {
        // The default inspect Lua requests 0.2 seconds on the main track. Forge's runner uses fourth-power easing.
        return transitionWeight(seconds / ENTER_SECONDS);
    }

    static float transitionNanos(long nanos) {
        return transitionWeight((float) nanos / ENTER_NANOS);
    }

    private static float transitionWeight(float progress) {
        float remaining = 1f - Math.min(progress, 1f);
        return 1f - remaining * remaining * remaining * remaining;
    }

    static void rotate(Matrix4f matrix, Vector3f from, Vector3f to, float weight) {
        matrix.rotate(modelRotation(from).slerp(modelRotation(to), weight));
    }

    private static Quaternionf modelRotation(Vector3f rotation) {
        return new Quaternionf().rotationZYX(-rotation.z * RADIANS, rotation.y * RADIANS, -rotation.x * RADIANS);
    }

    record Mix(PackAnimation from, float fromTime, float toTime, float weight) {
    }

    static boolean camera(PackAnimation clip, float seconds, Mix mix, Quaternionf target) {
        var channels = clip.bones().get("camera");
        if (channels == null || channels.rotation() == null) {
            return false;
        }
        var old = mix == null ? null : mix.from().bones().get("camera");
        boolean overlap = old != null && old.rotation() != null;
        var rotation = channels.rotation().sample(overlap ? mix.toTime() : seconds);
        if (overlap) {
            // Mix authored rotations first. The Forge camera listener negates roll after converting back to Euler angles.
            var first = old.rotation().sample(mix.fromTime());
            var next = new Quaternionf().rotationZYX(rotation.z * RADIANS, rotation.y * RADIANS, rotation.x * RADIANS);
            rotation = target.rotationZYX(first.z * RADIANS, first.y * RADIANS, first.x * RADIANS)
                    .slerp(next, mix.weight()).getEulerAnglesZYX(new Vector3f()).div(RADIANS);
        }
        target.rotationZYX(-rotation.z * RADIANS, rotation.y * RADIANS, rotation.x * RADIANS);
        return target.x != 0f || target.y != 0f || target.z != 0f;
    }

    static Quaternionf worldRotation(Quaternionf camera, float pitch, float yaw, Quaternionf target) {
        // Forge adds the cached camera's Euler angles to the current view angles.
        float x = (float) Math.atan2(2 * (camera.w * camera.x + camera.y * camera.z),
                1 - 2 * (camera.x * camera.x + camera.y * camera.y));
        float y = (float) Math.asin(Math.max(-1f, Math.min(1f, 2 * (camera.w * camera.y - camera.x * camera.z))));
        float z = (float) Math.atan2(2 * (camera.w * camera.z + camera.x * camera.y),
                1 - 2 * (camera.y * camera.y + camera.z * camera.z));
        return target.rotationYXZ((float) Math.PI - yaw * RADIANS - y, -pitch * RADIANS - x, -z);
    }
}
