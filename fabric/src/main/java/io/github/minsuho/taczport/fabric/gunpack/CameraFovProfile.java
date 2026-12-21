package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

record CameraFovProfile(Curve world, Curve model) {
    private static final Logger LOGGER = LoggerFactory.getLogger(CameraFovProfile.class);
    private static final String LEGACY = "tacz:legacy";
    private static final Curve DEFAULT_CURVE = new Curve(0f, 1f, Ease.EXPO, true, true);
    static final Curve LINEAR = new Curve(0f, 1f, Ease.LINEAR, true, true);
    private static final CameraFovProfile DEFAULT = new CameraFovProfile(DEFAULT_CURVE, DEFAULT_CURVE);

    static JsonObject preset(Path root, JsonObject display) {
        String id = string(display.get("ads_preset"), LEGACY);
        JsonObject preset = preset(root, id);
        if (preset == null && !LEGACY.equals(id)) {
            preset = preset(root, LEGACY);
        }
        return preset;
    }

    static CameraFovProfile read(JsonObject display, JsonObject preset) {
        if (display.get("ads_fov") instanceof JsonObject direct) {
            return from(direct);
        }
        return preset != null && preset.get("ads_fov") instanceof JsonObject fov ? from(fov) : DEFAULT;
    }

    private static JsonObject preset(Path root, String id) {
        if (GunPackCatalog.validId(id)) {
            try {
                return GunPackModel.json(GunPackModel.resource(root, "assets", id, "ads_presets/", ".json"));
            } catch (IOException | RuntimeException failure) {
                LOGGER.debug("Could not read local TaCZ ADS preset {}: {}", id, failure.toString());
            }
        }
        return null;
    }

    private static CameraFovProfile from(JsonObject fov) {
        return new CameraFovProfile(channel(fov.get("world"), DEFAULT_CURVE, false),
                channel(fov.get("model"), DEFAULT_CURVE, false));
    }

    static Curve handChannel(JsonElement value) {
        return channel(value, null, true);
    }

    private static Curve channel(JsonElement value, Curve fallback, boolean hand) {
        if (!(value instanceof JsonObject channel)) {
            return fallback;
        }
        float start = number(channel, "start", 0f);
        float end = number(channel, "end", 1f);
        var ease = switch (string(channel.get("ease"), "linear")) {
            case "linear" -> Ease.LINEAR;
            case "smoothstep" -> Ease.SMOOTHSTEP;
            case "ease_in_out_cubic", "easeInOutCubic" -> Ease.CUBIC;
            case "ease_out_cubic", "easeOutCubic" -> hand ? Ease.OUT_CUBIC : null;
            case "ease_out_sine", "easeOutSine" -> hand ? Ease.OUT_SINE : null;
            case "ease_in_expo", "easeInExpo" -> Ease.EXPO;
            default -> null;
        };
        return start >= 0f && end <= 1f && start < end && ease != null
                ? new Curve(start, end, ease, enabled(channel.get("clamp")), enabled(channel.get("smooth")))
                : fallback;
    }

    private static String string(JsonElement value, String fallback) {
        return value instanceof JsonPrimitive text && text.isString() ? text.getAsString() : fallback;
    }

    private static float number(JsonObject channel, String key, float fallback) {
        var value = channel.get(key);
        if (value == null) {
            return fallback;
        }
        return value instanceof JsonPrimitive number && number.isNumber() ? number.getAsFloat() : Float.NaN;
    }

    private static boolean enabled(JsonElement value) {
        return !(value instanceof JsonPrimitive property) || !property.isBoolean() || property.getAsBoolean();
    }

    private enum Ease {
        LINEAR, SMOOTHSTEP, CUBIC, OUT_CUBIC, OUT_SINE, EXPO
    }

    record Curve(float start, float end, Ease ease, boolean clamp, boolean smooth) {
        float progress(float aim) {
            float t = (aim - start) / (end - start);
            if (clamp) {
                t = Math.clamp(t, 0f, 1f);
            }
            return switch (ease) {
                case LINEAR -> t;
                case SMOOTHSTEP -> t * t * (3f - 2f * t);
                case CUBIC -> t < .5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
                case OUT_CUBIC -> 1f - (1f - t) * (1f - t) * (1f - t);
                case OUT_SINE -> (float) Math.sin(t * Math.PI / 2);
                case EXPO -> t <= 0f || t >= 1f ? Math.clamp(t, 0f, 1f) : (float) Math.pow(2, 10d * t - 10d);
            };
        }
    }
}
