package dev.guardians.modelmend.mc;

import dev.guardians.modelmend.core.Bridge;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Minecraft bridge for 1.14.4 through 26.4.1. */
public final class Game implements Bridge {
    @Override
    public File gameDir() {
        return Minecraft.getInstance().gameDirectory;
    }

    @Override
    public Object settings(Object parent) {
        return new MenuScreen((Screen) parent);
    }

    @Override
    public void reloadResources() {
        Minecraft.getInstance().reloadResourcePacks();
    }
}
