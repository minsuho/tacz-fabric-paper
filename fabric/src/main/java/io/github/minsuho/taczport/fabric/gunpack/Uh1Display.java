package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

import java.util.List;

record Uh1Display(Text ammo, Text range, int maxDistance, int refreshTicks, String suffix, boolean exactHitbox) {
    static Uh1Display read(JsonObject display, List<GunPackModel.Bone> bones) {
        return read(display, bones, false);
    }

    static Uh1Display readRangeOnly(JsonObject display, List<GunPackModel.Bone> bones) {
        return read(display, bones, true);
    }

    static Text readUnattachedRange(JsonObject display, List<GunPackModel.Bone> bones, String suffix) {
        String node = "rangefinder_text_show_pos";
        var text = display.getAsJsonObject("text_show");
        var range = text == null ? null : text.getAsJsonObject(node);
        if (range == null || !range.has("rangefinder") || GunPackModel.findBone(bones, node) < 0) {
            return null;
        }
        return Text.read(text, bones, node, "%rangefinder%" + suffix);
    }

    static Uh1Display readXm157(JsonObject display, List<GunPackModel.Bone> bones) {
        var text = display.getAsJsonObject("text_show");
        requireRangefinder(text, 512, true);
        return new Uh1Display(null, Text.read(text, bones, "rangefinder_text_show_pos", "%rangefinder% M"),
                512, 2, " M", false);
    }

    private static Uh1Display read(JsonObject display, List<GunPackModel.Bone> bones, boolean rangeOnly) {
        var text = display.getAsJsonObject("text_show");
        requireRangefinder(text, 256, false);
        String suffix = rangeOnly ? "m" : " m";
        return new Uh1Display(rangeOnly ? null : Text.read(text, bones, "ammo_count_text", "%ammo_count%"),
                Text.read(text, bones, "rangefinder_text_show_pos", "%rangefinder%" + suffix),
                256, 2, suffix, rangeOnly);
    }

    private static void requireRangefinder(JsonObject text, int distance, boolean predictionDefined) {
        if (text == null) {
            throw new IllegalArgumentException("Missing optic text display");
        }
        var rangeText = text.getAsJsonObject("rangefinder_text_show_pos");
        var rangefinder = rangeText == null ? null : rangeText.getAsJsonObject("rangefinder");
        if (rangefinder == null || GunPackModel.number(rangefinder.get("max_distance")) != distance
                || GunPackModel.number(rangefinder.get("refresh_tick")) != 2f
                || rangefinder.get("show_impact_prediction").getAsBoolean() != predictionDefined) {
            throw new IllegalArgumentException("Unsupported rangefinder settings");
        }

    }

    boolean rangeOnly() {
        return ammo == null;
    }

    record Text(Matrix4f anchor, float scale, int color, int packedLight) {
        private static Text read(JsonObject text, List<GunPackModel.Bone> bones, String name, String placeholder) {
            return read(text, bones, name, placeholder, "right");
        }

        static Text read(JsonObject text, List<GunPackModel.Bone> bones, String name, String placeholder, String align) {
            var config = text.getAsJsonObject(name);
            if (config == null || !placeholder.equals(config.get("text").getAsString())
                    || !align.equals(config.get("align").getAsString()) || config.get("shadow").getAsBoolean()) {
                throw new IllegalArgumentException("Unsupported optic text format for " + name);
            }
            int index = GunPackModel.boneIndex(bones, name);
            int color = Integer.parseInt(config.get("color").getAsString().substring(1), 16);
            float scale = GunPackModel.number(config.get("scale"));
            float light = GunPackModel.number(config.get("light"));
            if (scale <= 0f || scale > 1f || light < 0f || light > 15f || light != (int) light || color < 0 || color > 0xffffff) {
                throw new IllegalArgumentException("Invalid UH-1 text style for " + name);
            }
            // Forge uses 1/150 world units per font pixel; the hand pose already applies a 1/16 scale.
            return new Text(GunPackModel.bindTransform(bones, index).translate(bones.get(index).pivot()),
                    scale * (16f / 150f), 0xff000000 | color, ((int) light << 20) | ((int) light << 4));
        }

        void submit(PoseStack poses, SubmitNodeCollector collector, Label label, boolean mirrored) {
            submit(poses, collector, label, mirrored, -label.width(), .11f);
        }

        void submit(PoseStack poses, SubmitNodeCollector collector, Label label, boolean mirrored, float x, float depth) {
            poses.pushPose();
            poses.mulPose(anchor);
            // Keep the authored screen position and depth-test the text ahead of the ocular.
            if (depth != 1f) {
                poses.last().pose().scaleLocal(depth);
            }
            poses.scale(mirrored ? -scale : scale, -scale, scale);
            collector.submitText(poses, x, -label.lineHeight() * .5f, label.text(), false,
                    Font.DisplayMode.NORMAL, packedLight, color, 0, 0);
            poses.popPose();
        }
    }

    record Label(FormattedCharSequence text, int width, int lineHeight) {
        static Label of(Font font, String value) {
            return new Label(FormattedCharSequence.forward(value, Style.EMPTY), font.width(value), font.lineHeight);
        }
    }
}
