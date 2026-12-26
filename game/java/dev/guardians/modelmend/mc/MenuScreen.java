package dev.guardians.modelmend.mc;

import dev.guardians.modelmend.core.Menu;
import dev.guardians.modelmend.core.ModelMend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
//#if MC<1.19
import net.minecraft.network.chat.TextComponent;
//#endif
//#if MC>=1.19
import net.minecraft.network.chat.Component;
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
//#if MC>=1.21.9
import net.minecraft.client.input.MouseButtonEvent;
//#endif

/** Minecraft Screen adapter for the shared Model Mend settings UI. */
public final class MenuScreen extends Screen implements Menu.Host {
    private final Screen parent;
    private final Menu menu;

    MenuScreen(Screen parent) {
        //#if MC<1.19
        super(new TextComponent("Model Mend"));
        //#endif
        //#if MC>=1.19
        super(Component.literal("Model Mend"));
        //#endif
        this.parent = parent;
        this.menu = new Menu(ModelMend.config(), this);
    }

    //#if MC<1.16
    @Override
    public void render(int mouseX, int mouseY, float partial) {
        renderBackground();
        super.render(mouseX, mouseY, partial);
        menu.render(new GuiCanvas(font), width, height, mouseX, mouseY);
    }
    //#endif
    //#if MC>=1.16 && MC<1.20
    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partial) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partial);
        menu.render(new GuiCanvas(font, pose), width, height, mouseX, mouseY);
    }
    //#endif
    //#if MC>=1.20 && MC<26.1
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        //#if MC<1.20.2
        renderBackground(g);
        //#endif
        super.render(g, mouseX, mouseY, partial);
        //#if MC<1.21.2
        g.drawManaged(() -> menu.render(new GuiCanvas(font, g), width, height, mouseX, mouseY));
        //#endif
        //#if MC>=1.21.2
        menu.render(new GuiCanvas(font, g), width, height, mouseX, mouseY);
        //#endif
    }
    //#endif
    //#if MC>=26.1 && MC<26.4
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        menu.render(new GuiCanvas(font, g), width, height, mouseX, mouseY);
    }
    //#endif
    //#if MC>=26.4
    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        menu.render(new GuiCanvas(font, g), width, height, g.mouseX(), g.mouseY());
    }
    //#endif

    //#if MC<1.21.9
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return menu.mouseDown(x, y, button) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return menu.mouseDrag(x) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        menu.mouseUp();
        return super.mouseReleased(x, y, button);
    }
    //#endif
    //#if MC>=1.21.9
    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        int button = e.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT ? 0 : 1;
        return menu.mouseDown(e.x(), e.y(), button) || super.mouseClicked(e, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        return menu.mouseDrag(e.x()) || super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (e.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) menu.mouseUp();
        return super.mouseReleased(e);
    }
    //#endif

    @Override
    public void onClose() {
        close();
    }

    @Override
    public void close() {
        //#if MC<26.2
        Minecraft.getInstance().setScreen(parent);
        //#endif
        //#if MC>=26.2
        Minecraft.getInstance().gui.setScreen(parent);
        //#endif
    }

    @Override
    public void reloadAndClose() {
        close();
        Minecraft.getInstance().reloadResourcePacks();
    }

    @Override
    public void clickSound() {
        //#if MC<26.4
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        //#endif
        //#if MC>=26.4
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
        //#endif
    }
}
