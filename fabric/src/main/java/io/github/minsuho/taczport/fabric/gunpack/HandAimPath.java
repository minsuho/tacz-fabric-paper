package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

record HandAimPath(CameraFovProfile.Curve x, CameraFovProfile.Curve y,
                   CameraFovProfile.Curve z, CameraFovProfile.Curve rotation) {
    static HandAimPath read(JsonObject display, JsonObject preset) {
        var source = display.get("ads_path");
        if (source == null || source.isJsonNull()) {
            source = preset == null ? null : preset.get("ads_path");
        }
        if (!(source instanceof JsonObject path)) {
            return null;
        }
        var x = axis(path, "x");
        var y = axis(path, "y");
        var z = axis(path, "z");
        var rotation = axis(path, "rotation");
        return x == null || y == null || z == null || rotation == null ? null : new HandAimPath(x, y, z, rotation);
    }

    private static CameraFovProfile.Curve axis(JsonObject path, String name) {
        return path.has(name) ? CameraFovProfile.handChannel(path.get(name)) : CameraFovProfile.LINEAR;
    }

    Matrix4f interpolate(Matrix4f hip, Matrix4f ads, float progress) {
        var orientation = hip.getNormalizedRotation(new Quaternionf())
                .slerp(ads.getNormalizedRotation(new Quaternionf()), rotation.progress(progress));
        float tx = lerp(hip.m30(), ads.m30(), x.progress(progress));
        float ty = lerp(hip.m31(), ads.m31(), y.progress(progress));
        float tz = lerp(hip.m32(), ads.m32(), z.progress(progress));
        return hip.rotation(orientation).setTranslation(tx, ty, tz);
    }

    private static float lerp(float from, float to, float progress) {
        return from + progress * (to - from);
    }
}
