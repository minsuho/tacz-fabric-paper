package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.fabric.gunpack.GunPackIcons.HudIcons;
import io.github.minsuho.taczport.gun.MinigunHeat;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

final class OwnerHudLine {
    private static final int MARGIN = 8;
    private static final int BOTTOM_OFFSET = 56;
    private static final int FORGE_TEXT_BOTTOM = 43;
    private static final long KILL_AMOUNT_MILLIS = 3_000L;
    private static final long KILL_FADE_START_MILLIS = 2_000L;
    private static final int FORGE_ICON_RIGHT = 117;
    private static final String SEPARATOR = "  |  ";
    private static final Pattern FIELDS = Pattern.compile(Pattern.quote(SEPARATOR));
    // Ignore full-screen overlays. Vanilla status icons and tooltip rows are shorter than this.
    private static final int MAX_ROW_HEIGHT = 24;

    private final BitSet occupiedRows = new BitSet();
    private final Consumer<GuiElementRenderState> markElement = element -> markRows(element.bounds());
    private final Consumer<GuiTextRenderState> markText = text -> markRows(text.bounds());
    private int preferredY;
    private int top;
    private int bottom;
    private int left;
    private int right;
    private float heatScale = 0.25f;
    private long lastKill;
    private int killAmount;
    private int killColor;
    private FormattedCharSequence killText;

    void draw(GuiGraphicsExtractor graphics, Font font, String name, String details, HudIcons icons) {
        int available = graphics.guiWidth() - 2 * MARGIN - 1; // Include the text shadow.
        if (available <= 0) {
            return;
        }
        String label = name + "  " + details;
        int labelWidth = font.width(label);
        boolean rightAligned = labelWidth <= available && graphics.guiWidth() >= 320;
        if (labelWidth > available) {
            int nameWidth = available - font.width("…  " + details);
            String prefix = nameWidth > 0 ? namePrefix(font, name, nameWidth) : "";
            if (font.width(prefix) == 0) {
                int textTop = drawWrapped(graphics, font, name, details, available);
                drawIcons(graphics, icons, textTop, MARGIN);
                return;
            }
            label = prefix + "…  " + details;
        }
        var line = Language.getInstance().getVisualOrder(FormattedText.of(label));
        int x = rightAligned ? graphics.guiWidth() - MARGIN - labelWidth - 1 : MARGIN;
        var bounds = bounds(font, line, x);
        int y = findY(graphics, bounds, graphics.guiHeight() - (rightAligned ? FORGE_TEXT_BOTTOM : BOTTOM_OFFSET));
        if (rightAligned && y < 0) {
            rightAligned = false;
            x = MARGIN;
            bounds = bounds(font, line, x);
            y = findY(graphics, bounds, graphics.guiHeight() - BOTTOM_OFFSET);
        }
        y = Math.max(-Math.min(0, bounds.top()), y);
        graphics.text(font, line, x, y, 0xFFFFFFFF);
        drawIcons(graphics, icons, y + bounds.top(), rightAligned ? graphics.guiWidth() - FORGE_ICON_RIGHT : MARGIN);
    }

    private int drawWrapped(GuiGraphicsExtractor graphics, Font font, String name, String details, int available) {
        float scale = 1;
        var wrapped = wrap(font, name, details, available, scale);
        var bounds = wrapped.screenBounds(scale);
        int y = findY(graphics, bounds, graphics.guiHeight() - BOTTOM_OFFSET - wrapped.lastBaseline());
        int standardStep = font.lineHeight + 1;
        if (y < 0 && wrapped.tallest() > standardStep) {
            // Fit unusually tall glyphs into the usual HUD line height if the full block has no free space.
            scale = (float) standardStep / wrapped.tallest();
            wrapped = wrap(font, name, details, (int) (available / scale), scale);
            bounds = wrapped.screenBounds(scale);
            y = findY(graphics, bounds, graphics.guiHeight() - BOTTOM_OFFSET
                    - (int) Math.ceil(wrapped.lastBaseline() * scale));
        }
        y = Math.max(-Math.min(0, bounds.top()), y);
        var pose = graphics.pose();
        pose.pushMatrix();
        try {
            pose.translate(MARGIN, y).scale(scale);
            for (int i = 0; i < wrapped.lines().size(); i++) {
                graphics.text(font, wrapped.lines().get(i), 0, wrapped.baselines()[i], 0xFFFFFFFF);
            }
        } finally {
            pose.popMatrix();
        }
        return y + bounds.top();
    }

    private void drawIcons(GuiGraphicsExtractor graphics, HudIcons icons, int textTop, int x) {
        if (icons == null || textTop < 16) {
            return;
        }
        int width = icons.mode() != null ? 69 : icons.ammo() != null ? 55 : 39;
        if (graphics.guiWidth() < x + width + MARGIN) {
            return;
        }
        int y = findY(graphics, new ScreenRectangle(x, 0, width, 13), textTop - 16);
        if (y < 0) {
            return;
        }
        if (icons.gun() != null) {
            graphics.blit(GuiPipeline.TEXTURED, icons.gun(), x, y, 0, 0, 39, 13, 39, 13,
                    icons.redGun() ? 0xFFFF4D4D : 0xFFFFFFFF);
            if (icons.ammo() != null || icons.mode() != null) {
                graphics.fill(x + 40, y, x + 41, y + 13, 0xFFFFFFFF);
            }
        }
        if (icons.ammo() != null) {
            graphics.blit(icons.ammo(), x + 43, y, x + 55, y + 12, 0, 1, 0, 1);
        }
        if (icons.mode() != null) {
            graphics.blit(icons.mode(), x + 59, y + 1, x + 69, y + 11, 0, 1, 0, 1);
        }
    }

    void markKill(long now) {
        if (!killAmountVisible(now)) {
            killAmount = 0;
        }
        killAmount++;
        lastKill = now;
        killText = FormattedCharSequence.forward("\u2620 x " + (killAmount < 10 ? "0" : "") + killAmount, Style.EMPTY);
        killColor = Mth.hsvToRgb((1 - Math.min(killAmount / 30f, 1)) * .15f, .75f, 1);
    }

    void clearKillAmount() {
        killText = null;
        killAmount = 0;
    }

    private boolean killAmountVisible(long now) {
        long age = now - lastKill;
        return killText != null && age >= 0 && age < KILL_AMOUNT_MILLIS;
    }

    private int killAmountAlpha(long now) {
        long fadeAge = now - lastKill - KILL_FADE_START_MILLIS;
        return fadeAge <= 0 ? 255 : 255 - (int) (fadeAge * 240 / (KILL_AMOUNT_MILLIS - KILL_FADE_START_MILLIS));
    }

    void drawKillAmount(GuiGraphicsExtractor graphics, Font font, long now) {
        if (!killAmountVisible(now)) {
            return;
        }
        int x = (int) (graphics.guiWidth() - font.width(killText) / 2f);
        var glyphs = bounds(font, killText, x)
                .transformMaxBounds(new Matrix3x2f().translation(0, -.5f).scale(.5f));
        if (glyphs.left() < 0 || glyphs.right() > graphics.guiWidth()) {
            return;
        }
        int y = findY(graphics, glyphs, graphics.guiHeight() - 45);
        if (y < 0) {
            return;
        }
        int alpha = killAmountAlpha(now);
        var pose = graphics.pose();
        pose.pushMatrix();
        try {
            pose.translate(0, y - .5f).scale(.5f);
            graphics.text(font, killText, x, 0, alpha << 24 | killColor);
        } finally {
            pose.popMatrix();
        }
    }

    void drawHeat(GuiGraphicsExtractor graphics, Font font, Identifier base, MinigunHeat heat, int guiTicks) {
        float fraction = (float) heat.amount() / MinigunHeat.MAX;
        float target = fraction / 8f + 0.75f;
        if (heatScale < target) {
            heatScale += 0.05f;
        }
        if (heatScale > target) {
            heatScale -= 0.025f;
        }
        if (heatScale > target - 0.03 && heatScale < target + 0.055) {
            heatScale = target;
        }
        int x = (int) (graphics.guiWidth() / heatScale) / 2 - 32;
        int y = (int) (graphics.guiHeight() / heatScale) / 2 + 29;
        // Round both transformed edges outward so fractional pixels cannot overlap another HUD row.
        int left = Mth.floor(x * heatScale);
        int top = Mth.floor(y * heatScale);
        int right = Mth.ceil((x + 64) * heatScale);
        int bottom = Mth.ceil((y + 7) * heatScale);
        int fit = findY(graphics, new ScreenRectangle(left, 0, right - left, bottom - top), top);
        if (fit < 0) {
            return;
        }
        boolean redPhase = guiTicks % 20 < 10;
        int shift = fit - top;
        var pose = graphics.pose();
        pose.pushMatrix();
        try {
            pose.translate(0, shift).scale(heatScale);
            int filled = (int) (fraction * 60);
            if (filled > 0) {
                graphics.fill(x + 2, y + 1, x + 2 + filled, y + 5, heatColor(fraction, heat.locked(), redPhase));
            }
            int tint = heat.locked() ? redPhase ? 0xFFFF1A1A : 0xFFFFFF1A : 0xFFFFFFFF;
            if (base != null) {
                graphics.blit(GuiPipeline.TEXTURED, base, x, y, 32, 73, 64, 7, 128, 128, tint);
            } else {
                graphics.fill(x, y, x + 64, y + 1, tint);
                graphics.fill(x, y + 6, x + 64, y + 7, tint);
                graphics.fill(x, y + 1, x + 1, y + 6, tint);
                graphics.fill(x + 63, y + 1, x + 64, y + 6, tint);
            }
            if (heat.locked()) {
                drawHeatWarning(graphics, font, x + 32, y + 9, shift, bottom, redPhase);
            }
        } finally {
            pose.popMatrix();
        }
    }

    private void drawHeatWarning(GuiGraphicsExtractor graphics, Font font, int center, int y, int shift,
                                 int barBottom, boolean redPhase) {
        var message = Component.translatable("hud.taczport.overheat_warning").getVisualOrderText();
        int x = center - font.width(message) / 2;
        var glyphs = bounds(font, message, x);
        // Tall resource-pack glyphs may start above the normal text origin.
        y = Math.max(y, Mth.ceil((barBottom + 1) / heatScale) - glyphs.top());
        int left = Mth.floor(glyphs.left() * heatScale);
        int right = Mth.ceil(glyphs.right() * heatScale);
        int top = Mth.floor((y + glyphs.top()) * heatScale + shift);
        int bottom = Mth.ceil((y + glyphs.bottom()) * heatScale + shift);
        if (left < 0 || right > graphics.guiWidth() || top < 0 || bottom > graphics.guiHeight()) {
            return;
        }
        var area = new ScreenRectangle(left, 0, right - left, bottom - top);
        if (findY(graphics, area, top) == top) {
            graphics.text(font, message, x, y, redPhase ? 0xFFFF0000 : 0xFFFFFF00);
        }
    }

    private static int heatColor(float fraction, boolean locked, boolean redPhase) {
        if (locked) {
            return redPhase ? 0x9FFF0000 : 0x9FFFFF00;
        }
        if (fraction < 0.4f) {
            return 0x9FFFFFFF;
        }
        return fraction <= 0.65f ? ARGB.srgbLerp(fraction * 4 - 1.6f, 0x9FFFFFFF, 0x9FFFFF00)
                : ARGB.srgbLerp((fraction - 0.65f) / 0.35f, 0x9FFFFF00, 0x9FFF0000);
    }

    private static Wrapped wrap(Font font, String name, String details, int available, float scale) {
        var lines = new ArrayList<FormattedCharSequence>();
        if (font.width(name) > available) {
            name = namePrefix(font, name, available - font.width("…")) + "…";
        }
        lines.add(Language.getInstance().getVisualOrder(FormattedText.of(name)));
        String row = "";
        for (String field : FIELDS.split(details)) {
            String joined = row.isEmpty() ? field : row + SEPARATOR + field;
            if (font.width(joined) <= available) {
                row = joined;
                continue;
            }
            if (!row.isEmpty()) {
                lines.add(Language.getInstance().getVisualOrder(FormattedText.of(row)));
            }
            if (font.width(field) <= available) {
                row = field;
            } else {
                lines.addAll(font.split(FormattedText.of(field), available));
                row = "";
            }
        }
        if (!row.isEmpty()) {
            lines.add(Language.getInstance().getVisualOrder(FormattedText.of(row)));
        }
        int gap = (int) Math.ceil(1 / scale);
        int step = font.lineHeight + 1;
        int[] baselines = new int[lines.size()];
        ScreenRectangle block = bounds(font, lines.getFirst(), 0);
        ScreenRectangle previous = block;
        int tallest = block.height();
        for (int i = 1; i < lines.size(); i++) {
            var next = bounds(font, lines.get(i), 0);
            int baseline = baselines[i - 1] + Math.max(step, previous.bottom() - next.top() + gap);
            baselines[i] = baseline;
            tallest = Math.max(tallest, next.height());
            int left = Math.min(block.left(), next.left());
            int top = Math.min(block.top(), baseline + next.top());
            block = new ScreenRectangle(left, top, Math.max(block.right(), next.right()) - left,
                    Math.max(block.bottom(), baseline + next.bottom()) - top);
            previous = next;
        }
        return new Wrapped(lines, baselines, block, tallest);
    }

    private static String namePrefix(Font font, String name, int width) {
        return font.substrByWidth(FormattedText.of(name), width).getString(name.length()).stripTrailing();
    }

    private static ScreenRectangle bounds(Font font, FormattedCharSequence line, int x) {
        var bounds = font.prepareText(line, x, 0, 0xFFFFFFFF, true, false, 0).bounds();
        return bounds != null ? bounds : new ScreenRectangle(x, 0, 0, font.lineHeight + 1);
    }

    private int findY(GuiGraphicsExtractor graphics, ScreenRectangle bounds, int anchorY) {
        int minimumY = -Math.min(0, bounds.top());
        int maximumY = graphics.guiHeight() - bounds.bottom();
        preferredY = Math.min(maximumY, Math.max(minimumY, anchorY));
        if (preferredY < minimumY) {
            return -1;
        }
        top = bounds.top();
        bottom = bounds.bottom();
        left = bounds.left();
        right = bounds.right();
        occupiedRows.clear();
        var state = graphics.guiRenderState;
        state.forEachElement(markElement, GuiRenderState.TraverseRange.ALL);
        state.forEachText(markText);
        int y = occupiedRows.previousClearBit(preferredY);
        return y >= minimumY ? y : -1;
    }

    private void markRows(ScreenRectangle bounds) {
        if (bounds == null || bounds.height() > MAX_ROW_HEIGHT || bounds.right() <= left || bounds.left() >= right) {
            return;
        }
        // Block each baseline that would place any part of the text over this element.
        int first = Math.max(0, bounds.top() - bottom + 1);
        int end = Math.min(preferredY + 1, bounds.bottom() - top);
        if (first < end) {
            occupiedRows.set(first, end);
        }
    }

    private record Wrapped(List<FormattedCharSequence> lines, int[] baselines, ScreenRectangle bounds, int tallest) {
        int lastBaseline() {
            return baselines[baselines.length - 1];
        }

        ScreenRectangle screenBounds(float scale) {
            return bounds.transformMaxBounds(new Matrix3x2f().translation(MARGIN, 0).scale(scale));
        }
    }
}
