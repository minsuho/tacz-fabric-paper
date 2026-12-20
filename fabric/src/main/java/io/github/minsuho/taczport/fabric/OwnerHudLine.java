package io.github.minsuho.taczport.fabric;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.function.Consumer;
import java.util.regex.Pattern;

final class OwnerHudLine {
    private static final int MARGIN = 8;
    private static final int BOTTOM_OFFSET = 56;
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

    void draw(GuiGraphicsExtractor graphics, Font font, String name, String details) {
        int available = graphics.guiWidth() - 2 * MARGIN - 1; // Include the text shadow.
        if (available <= 0) {
            return;
        }
        String label = name + "  " + details;
        if (font.width(label) > available) {
            int nameWidth = available - font.width("…  " + details);
            String prefix = nameWidth > 0 ? namePrefix(font, name, nameWidth) : "";
            if (font.width(prefix) == 0) {
                drawWrapped(graphics, font, name, details, available);
                return;
            }
            label = prefix + "…  " + details;
        }
        var line = Language.getInstance().getVisualOrder(FormattedText.of(label));
        var bounds = bounds(font, line, 0);
        graphics.text(font, line, MARGIN, findY(graphics, bounds, 0), 0xFFFFFFFF);
    }

    private void drawWrapped(GuiGraphicsExtractor graphics, Font font, String name, String details, int available) {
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
        int step = font.lineHeight + 1;
        ScreenRectangle block = bounds(font, lines.getFirst(), 0);
        for (int i = 1; i < lines.size(); i++) {
            var next = bounds(font, lines.get(i), i * step);
            int minX = Math.min(block.left(), next.left());
            int minY = Math.min(block.top(), next.top());
            block = new ScreenRectangle(minX, minY, Math.max(block.right(), next.right()) - minX,
                    Math.max(block.bottom(), next.bottom()) - minY);
        }
        int y = findY(graphics, block, (lines.size() - 1) * step);
        for (var line : lines) {
            graphics.text(font, line, MARGIN, y, 0xFFFFFFFF);
            y += step;
        }
    }

    private static String namePrefix(Font font, String name, int width) {
        return font.substrByWidth(FormattedText.of(name), width).getString(name.length()).stripTrailing();
    }

    private static ScreenRectangle bounds(Font font, FormattedCharSequence line, int y) {
        var bounds = font.prepareText(line, MARGIN, y, 0xFFFFFFFF, true, false, 0).bounds();
        return bounds != null ? bounds : new ScreenRectangle(MARGIN, y, 0, font.lineHeight + 1);
    }

    private int findY(GuiGraphicsExtractor graphics, ScreenRectangle bounds, int extraHeight) {
        preferredY = Math.max(0, graphics.guiHeight() - BOTTOM_OFFSET - extraHeight);
        top = bounds.top();
        bottom = bounds.bottom();
        left = bounds.left();
        right = bounds.right();
        occupiedRows.clear();
        var state = graphics.guiRenderState;
        state.forEachElement(markElement, GuiRenderState.TraverseRange.ALL);
        state.forEachText(markText);
        return Math.max(-Math.min(0, top), occupiedRows.previousClearBit(preferredY));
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
}
