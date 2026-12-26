package dev.guardians.modelmend.fabric;

import dev.guardians.modelmend.core.ModelMend;
import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;

/** Settings button for the first Mod Menu versions. They asked for it in two different ways. */
public final class OldModMenuEntry implements ModMenuApi {
    @Override
    public String getModId() {
        return ModelMend.ID;
    }

    @Override
    public Function<Screen, ? extends Screen> getConfigScreenFactory() {
        return parent -> (Screen) ModelMend.bridge().settings(parent);
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> (Screen) ModelMend.bridge().settings(parent);
    }
}