package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;

import java.util.Arrays;
import java.util.Comparator;
import java.util.function.DoubleSupplier;

/** One confirmed shot. Replacing the curves keeps rotation already applied to the player. */
public final class ViewRecoilTrack {
    private final long started;
    private final Spline pitch;
    private final Spline yaw;
    private double previousPitch;
    private double previousYaw;
    private float pitchDelta;
    private float yawDelta;

    private ViewRecoilTrack(long started, Spline pitch, Spline yaw) {
        this.started = started;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    public boolean advance(long millis) {
        long age = millis - started;
        boolean pitchActive = pitch != null && pitch.contains(age);
        boolean yawActive = yaw != null && yaw.contains(age);
        pitchDelta = 0f;
        yawDelta = 0f;
        if (pitchActive) {
            double value = pitch.value(age);
            pitchDelta = (float) (previousPitch - value);
            previousPitch = value;
        }
        if (yawActive) {
            double value = yaw.value(age);
            yawDelta = (float) (previousYaw - value);
            previousYaw = value;
        }
        if (!Float.isFinite(pitchDelta)) {
            pitchDelta = 0f;
        }
        if (!Float.isFinite(yawDelta)) {
            yawDelta = 0f;
        }
        return pitchActive || yawActive;
    }

    public float pitchDelta() {
        return pitchDelta;
    }

    public float yawDelta() {
        return yawDelta;
    }

    record Profile(Axis pitch, Axis yaw, float crawlMultiplier, float ironZoom) {
        static Profile read(JsonObject data, JsonObject display) {
            JsonObject recoil = data.getAsJsonObject("recoil");
            if (recoil == null) {
                return null;
            }
            Axis pitch = Axis.read(recoil, "pitch");
            Axis yaw = Axis.read(recoil, "yaw");
            if (pitch == null && yaw == null) {
                return null;
            }
            float zoom = nonnegative(display, "iron_zoom", 1f);
            return new Profile(pitch, yaw, nonnegative(data, "crawl_recoil_multiplier", .5f), zoom == 0f ? 1f : zoom);
        }

        private static float nonnegative(JsonObject json, String key, float fallback) {
            float value = json != null && json.has(key) ? json.get(key).getAsFloat() : fallback;
            if (!Float.isFinite(value) || value < 0f) {
                throw new IllegalArgumentException("Invalid TaCZ recoil property " + key);
            }
            return value;
        }

        ViewRecoilTrack start(long millis, float aim, float zoom, boolean crawling, DoubleSupplier random) {
            return start(millis, aim, zoom, crawling, RecoilAttachments.Scale.NEUTRAL, random);
        }

        ViewRecoilTrack start(long millis, float aim, float zoom, boolean crawling, RecoilAttachments.Scale parts,
                              DoubleSupplier random) {
            float multiplier = 1f - aim + aim / (float) Math.min(Math.sqrt(zoom), 1.5);
            if (crawling) {
                multiplier *= crawlMultiplier;
            }
            return new ViewRecoilTrack(millis, pitch == null ? null : pitch.sample(parts.pitch().apply(multiplier), random),
                    yaw == null ? null : yaw.sample(parts.yaw().apply(multiplier), random));
        }
    }

    private record Key(double millis, float min, float max) {}

    private record Axis(double[] times, Key[] keys) {
        static Axis read(JsonObject recoil, String axis) {
            var array = recoil.getAsJsonArray(axis);
            if (array == null || array.isEmpty()) {
                return null;
            }
            if (array.size() < 2) {
                throw new IllegalArgumentException("TaCZ recoil spline needs two authored frames");
            }
            var keys = new Key[array.size()];
            for (int i = 0; i < keys.length; i++) {
                var frame = array.get(i).getAsJsonObject();
                var values = frame.getAsJsonArray("value");
                if (values != null && values.size() != 2) {
                    throw new IllegalArgumentException("Invalid TaCZ recoil keyframe range");
                }
                float time = frame.has("time") ? frame.get("time").getAsFloat() : 0f;
                float min = values == null ? 0f : values.get(0).getAsFloat();
                float max = values == null ? 0f : values.get(1).getAsFloat();
                float millis = time * 1000f + 30f;
                if (!Float.isFinite(millis) || time < 0f || !Float.isFinite(min) || !Float.isFinite(max) || min > max) {
                    throw new IllegalArgumentException("Invalid TaCZ recoil keyframe");
                }
                keys[i] = new Key(millis, min, max);
            }
            Arrays.sort(keys, Comparator.comparingDouble(Key::millis));
            var times = new double[keys.length + 1];
            for (int i = 0; i < keys.length; i++) {
                times[i + 1] = keys[i].millis;
                if (times[i + 1] <= times[i]) {
                    throw new IllegalArgumentException("Duplicate TaCZ recoil keyframe time");
                }
            }
            return new Axis(times, keys);
        }

        Spline sample(float scale, DoubleSupplier random) {
            var values = new double[times.length];
            for (int i = 0; i < keys.length; i++) {
                Key key = keys[i];
                values[i + 1] = (key.min + random.getAsDouble() * (key.max - key.min)) * scale;
            }
            return new Spline(times, values);
        }
    }

    /** Natural cubic with zero second derivatives at the endpoints, as used by Forge. */
    private static final class Spline {
        private final double[] times;
        private final double[] values;
        private final double[] linear;
        private final double[] quadratic;
        private final double[] cubic;

        Spline(double[] times, double[] values) {
            this.times = times;
            this.values = values;
            int segments = times.length - 1;
            linear = new double[segments];
            quadratic = new double[times.length];
            cubic = new double[segments];
            var steps = new double[segments];
            var ratio = new double[segments];
            for (int i = 0; i < segments; i++) {
                steps[i] = times[i + 1] - times[i];
            }
            // Solve the tridiagonal system for the quadratic coefficients by forward elimination.
            for (int i = 1; i < segments; i++) {
                double diagonal = 2d * (times[i + 1] - times[i - 1]) - steps[i - 1] * ratio[i - 1];
                ratio[i] = steps[i] / diagonal;
                double slopeChange = (values[i + 1] - values[i]) / steps[i]
                        - (values[i] - values[i - 1]) / steps[i - 1];
                quadratic[i] = (3d * slopeChange - steps[i - 1] * quadratic[i - 1]) / diagonal;
            }
            for (int i = segments - 1; i >= 0; i--) {
                quadratic[i] -= ratio[i] * quadratic[i + 1];
                linear[i] = (values[i + 1] - values[i]) / steps[i]
                        - steps[i] * (quadratic[i + 1] + 2d * quadratic[i]) / 3d;
                cubic[i] = (quadratic[i + 1] - quadratic[i]) / (3d * steps[i]);
            }
        }

        boolean contains(long age) {
            return age >= 0 && age <= times[times.length - 1];
        }

        double value(long age) {
            int knot = Arrays.binarySearch(times, (double) age);
            int segment = knot < 0 ? -knot - 2 : Math.min(knot, linear.length - 1);
            double x = age - times[segment];
            return ((cubic[segment] * x + quadratic[segment]) * x + linear[segment]) * x + values[segment];
        }
    }
}
