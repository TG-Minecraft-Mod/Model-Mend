package dev.guardians.modelmend.v1122;

import dev.guardians.modelmend.core.Bridge;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public final class Game implements Bridge {
    @Override
    public File gameDir() {
        return Minecraft.getMinecraft().gameDir;
    }

    @Override
    public Object settings(Object parent) {
        return new MenuScreen((GuiScreen) parent);
    }

    @Override
    public void reloadResources() {
        Minecraft.getMinecraft().refreshResources();
    }
}
