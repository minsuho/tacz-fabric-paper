package io.github.minsuho.taczport.fabric;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;

import java.util.BitSet;
import java.util.function.Consumer;

final class OwnerHudLine {
    private static final int MARGIN = 8;
    private static final int BOTTOM_OFFSET = 56;
    // Ignore full-screen overlays. Vanilla status icons and tooltip rows are shorter than this.
    private static final int MAX_ROW_HEIGHT = 24;

    private final BitSet occupiedRows = new BitSet();
    private final Consumer<GuiElementRenderState> markElement = element -> markRows(element.bounds());
    private final Consumer<GuiTextRenderState> markText = text -> markRows(text.bounds());
    private int preferredY;
    private int lineHeight;
    private int right;

    void draw(GuiGraphicsExtractor graphics, Font font, String name, String details) {
        int available = graphics.guiWidth() - 2 * MARGIN - 1; // Include the text shadow.
        String label = name + "  " + details;
        int width = font.width(label);
        if (width > available) {
            int nameWidth = available - font.width("…  " + details);
            label = nameWidth > 0 ? font.plainSubstrByWidth(name, nameWidth).stripTrailing() + "…  " + details
                    : details;
            width = font.width(label);
        }

        preferredY = Math.max(0, graphics.guiHeight() - BOTTOM_OFFSET);
        lineHeight = font.lineHeight + 1;
        right = MARGIN + width + 1;
        occupiedRows.clear();
        var state = graphics.guiRenderState;
        state.forEachElement(markElement, GuiRenderState.TraverseRange.ALL);
        state.forEachText(markText);
        int y = Math.max(0, occupiedRows.previousClearBit(preferredY));
        graphics.text(font, label, MARGIN, y, 0xFFFFFFFF);
    }

    private void markRows(ScreenRectangle bounds) {
        if (bounds == null || bounds.height() > MAX_ROW_HEIGHT || bounds.right() <= MARGIN || bounds.left() >= right) {
            return;
        }
        // Block each baseline that would place any part of the text over this element.
        int first = Math.max(0, bounds.top() - lineHeight + 1);
        int end = Math.min(preferredY + 1, bounds.bottom());
        if (first < end) {
            occupiedRows.set(first, end);
        }
    }
}
