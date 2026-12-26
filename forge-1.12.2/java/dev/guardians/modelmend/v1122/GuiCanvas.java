package dev.guardians.modelmend.v1122;

import dev.guardians.modelmend.core.Canvas;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

final class GuiCanvas implements Canvas {
    private final FontRenderer font;

    GuiCanvas(FontRenderer font) {
        this.font = font;
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        if (argb >>> 24 == 0) return;
        Gui.drawRect(x1, y1, x2, y2, argb);
    }

    @Override
    public void text(String text, int x, int y, int argb, boolean shadow) {
        if (shadow) font.drawStringWithShadow(text, x, y, argb);
        else font.drawString(text, x, y, argb);
    }

    @Override
    public int textWidth(String text) {
        return font.getStringWidth(text);
    }
}
