package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

record PackAnimation(float duration, Map<String, Channels> bones) {
    private static final Vector3f ZERO = new Vector3f();
    private static final Vector3f ONE = new Vector3f(1);

    static PackAnimation read(JsonObject object, boolean staticPose) {
        Map<String, Channels> bones = new HashMap<>();
        for (var entry : object.getAsJsonObject("bones").entrySet()) {
            JsonObject bone = entry.getValue().getAsJsonObject();
            bones.put(entry.getKey(), new Channels(
                    Track.read(bone.get("position")), Track.read(bone.get("rotation")), Track.read(bone.get("scale"))));
        }
        // Some official static poses omit a duration. The idle pose is sampled at frame zero.
        float length = staticPose && !object.has("animation_length") ? 1f
                : GunPackModel.number(object.get("animation_length"));
        if (length <= 0 || length > 60) {
            throw new IllegalArgumentException("Invalid animation length");
        }
        return new PackAnimation(length, Map.copyOf(bones));
    }

    Transform sample(String name, float time, PackAnimation idle) {
        Channels base = idle.bones.get(name);
        Channels animated = bones.get(name);
        return new Transform(
                sample(animated == null ? null : animated.position, base == null ? null : base.position, time, ZERO),
                sample(animated == null ? null : animated.rotation, base == null ? null : base.rotation, time, ZERO),
                sample(animated == null ? null : animated.scale, base == null ? null : base.scale, time, ONE));
    }

    Transform sampleOver(String name, float time, Transform base) {
        var animated = bones.get(name);
        return animated == null ? base : new Transform(
                animated.position == null ? base.position : animated.position.sample(time),
                animated.rotation == null ? base.rotation : animated.rotation.sample(time),
                animated.scale == null ? base.scale : animated.scale.sample(time));
    }

    PackAnimation withStaticOverlay(PackAnimation overlay) {
        var combined = new HashMap<>(bones);
        overlay.bones.forEach((name, tracks) -> combined.merge(name, tracks, (base, top) -> new Channels(
                top.position != null ? top.position : base.position,
                top.rotation != null ? top.rotation : base.rotation,
                top.scale != null ? top.scale : base.scale)));
        return new PackAnimation(duration, Map.copyOf(combined));
    }

    PackAnimation freeze(float time) {
        var frozen = new HashMap<String, Channels>();
        bones.forEach((name, channels) -> frozen.put(name,
                new Channels(freeze(channels.position, time), freeze(channels.rotation, time), freeze(channels.scale, time))));
        return new PackAnimation(duration, Map.copyOf(frozen));
    }

    private static Track freeze(Track track, float time) {
        if (track == null) {
            return null;
        }
        var value = track.sample(time);
        return new Track(List.of(new Key(0, value, value, false)));
    }

    private static Vector3f sample(Track action, Track idle, float time, Vector3f fallback) {
        if (action != null) {
            return action.sample(time);
        }
        return idle == null ? fallback : idle.sample(0);
    }

    private static Vector3f components(JsonElement value) {
        return value.isJsonPrimitive() ? new Vector3f(GunPackModel.number(value)) : GunPackModel.vector(value);
    }

    record Transform(Vector3f position, Vector3f rotation, Vector3f scale) {
    }

    record Channels(Track position, Track rotation, Track scale) {
    }

    record Key(float time, Vector3f pre, Vector3f post, boolean spline) {
        static Key read(float time, JsonElement value) {
            if (value.isJsonArray() || value.isJsonPrimitive()) {
                Vector3f vector = components(value);
                return new Key(time, vector, vector, false);
            }
            JsonObject object = value.getAsJsonObject();
            Vector3f pre = components(object.has("pre") ? object.get("pre") : object.get("post"));
            Vector3f post = object.has("post") ? components(object.get("post")) : pre;
            return new Key(time, pre, post,
                    object.has("lerp_mode") && object.get("lerp_mode").getAsString().equals("catmullrom"));
        }
    }

    record Track(List<Key> keys) {
        static Track read(JsonElement value) {
            if (value == null) {
                return null;
            }
            if (value.isJsonArray() || value.isJsonPrimitive()) {
                return new Track(List.of(Key.read(0, value)));
            }
            var keys = value.getAsJsonObject().entrySet().stream()
                    .map(entry -> Key.read(Float.parseFloat(entry.getKey()), entry.getValue()))
                    .sorted(Comparator.comparingDouble(Key::time)).toList();
            if (keys.isEmpty() || keys.size() > 8192) {
                throw new IllegalArgumentException("Invalid keyframe count");
            }
            for (int i = 0; i < keys.size(); i++) {
                float time = keys.get(i).time;
                if (!Float.isFinite(time) || time < 0 || (i > 0 && time <= keys.get(i - 1).time)) {
                    throw new IllegalArgumentException("Invalid keyframe time");
                }
            }
            return new Track(keys);
        }

        Vector3f sample(float time) {
            int lo = 0;
            int hi = keys.size();
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (keys.get(mid).time <= time) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            if (lo == 0) {
                return keys.getFirst().pre;
            }
            if (lo == keys.size()) {
                return keys.getLast().post;
            }
            Key a = keys.get(lo - 1);
            Key b = keys.get(lo);
            float alpha = (time - a.time) / (b.time - a.time);
            if (!b.spline) {
                return new Vector3f(a.post).lerp(b.pre, alpha);
            }
            Vector3f previous = lo > 1 ? keys.get(lo - 2).post : a.post;
            Vector3f next = lo + 1 < keys.size() ? keys.get(lo + 1).pre : b.pre;
            return new Vector3f(
                    spline(previous.x, a.post.x, b.pre.x, next.x, alpha),
                    spline(previous.y, a.post.y, b.pre.y, next.y, alpha),
                    spline(previous.z, a.post.z, b.pre.z, next.z, alpha));
        }

        private static float spline(float p, float a, float b, float n, float t) {
            return .5f * ((2 * a) + t * ((-p + b) + t * ((2 * p - 5 * a + 4 * b - n)
                    + t * (-p + 3 * a - 3 * b + n))));
        }
    }
}
