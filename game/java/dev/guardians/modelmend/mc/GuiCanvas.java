package dev.guardians.modelmend.mc;

import dev.guardians.modelmend.core.Canvas;
import net.minecraft.client.gui.Font;
//#if MC<1.15
import com.mojang.blaze3d.platform.GlStateManager;
//#endif
//#if MC>=1.15 && MC<1.16
import com.mojang.blaze3d.systems.RenderSystem;
//#endif
//#if MC<1.20
import net.minecraft.client.gui.GuiComponent;
//#endif
//#if MC>=1.16 && MC<1.20
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
//#if MC>=1.20 && MC<26.1
import net.minecraft.client.gui.GuiGraphics;
//#endif
//#if MC>=26.1
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

final class GuiCanvas implements Canvas {
    private final Font font;
    //#if MC>=1.16 && MC<1.20
    private final PoseStack pose;
    //#endif
    //#if MC>=1.20 && MC<26.1
    private final GuiGraphics g;
    //#endif
    //#if MC>=26.1
    private final GuiGraphicsExtractor g;
    //#endif

    //#if MC<1.16
    GuiCanvas(Font font) {
        this.font = font;
    }
    //#endif
    //#if MC>=1.16 && MC<1.20
    GuiCanvas(Font font, PoseStack pose) {
        this.font = font;
        this.pose = pose;
    }
    //#endif
    //#if MC>=1.20 && MC<26.1
    GuiCanvas(Font font, GuiGraphics g) {
        this.font = font;
        this.g = g;
    }
    //#endif
    //#if MC>=26.1
    GuiCanvas(Font font, GuiGraphicsExtractor g) {
        this.font = font;
        this.g = g;
    }
    //#endif

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        if (argb >>> 24 == 0) return;
        //#if MC<1.16
        GuiComponent.fill(x1, y1, x2, y2, argb);
        //#endif
        //#if MC>=1.16 && MC<1.20
        GuiComponent.fill(pose, x1, y1, x2, y2, argb);
        //#endif
        //#if MC>=1.20
        g.fill(x1, y1, x2, y2, argb);
        //#endif
    }

    @Override
    public void text(String text, int x, int y, int argb, boolean shadow) {
        //#if MC<1.15
        GlStateManager.enableBlend();
        //#endif
        //#if MC>=1.15 && MC<1.16
        RenderSystem.enableBlend();
        //#endif
        //#if MC<1.16
        if (shadow) font.drawShadow(text, x, y, argb);
        else font.draw(text, x, y, argb);
        //#endif
        //#if MC>=1.16 && MC<1.20
        if (shadow) font.drawShadow(pose, text, x, y, argb);
        else font.draw(pose, text, x, y, argb);
        //#endif
        //#if MC>=1.20 && MC<26.1
        g.drawString(font, text, x, y, argb, shadow);
        //#endif
        //#if MC>=26.1
        g.text(font, text, x, y, argb, shadow);
        //#endif
    }

    @Override
    public int textWidth(String text) {
        return font.width(text);
    }
}
