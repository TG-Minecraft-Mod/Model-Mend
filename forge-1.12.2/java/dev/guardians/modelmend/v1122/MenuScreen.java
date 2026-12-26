package dev.guardians.modelmend.v1122;

import dev.guardians.modelmend.core.Menu;
import dev.guardians.modelmend.core.ModelMend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.init.SoundEvents;

public final class MenuScreen extends GuiScreen implements Menu.Host {
    private final GuiScreen parent;
    private final Menu menu;

    MenuScreen(GuiScreen parent) {
        this.parent = parent;
        this.menu = new Menu(ModelMend.config(), this);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        menu.render(new GuiCanvas(fontRenderer), width, height, mouseX, mouseY);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (!menu.mouseDown(mouseX, mouseY, mouseButton)) {
            try { super.mouseClicked(mouseX, mouseY, mouseButton); } catch (Exception ignored) {}
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        menu.mouseDrag(mouseX);
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        menu.mouseUp();
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void close() {
        Minecraft.getMinecraft().displayGuiScreen(parent);
    }

    @Override
    public void reloadAndClose() {
        Minecraft mc = Minecraft.getMinecraft();
        mc.displayGuiScreen(parent);
        mc.refreshResources();
    }

    @Override
    public void clickSound() {
        Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
