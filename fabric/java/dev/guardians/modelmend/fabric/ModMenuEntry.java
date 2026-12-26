package dev.guardians.modelmend.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.guardians.modelmend.core.ModelMend;
import net.minecraft.client.gui.screens.Screen;

public final class ModMenuEntry implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> (Screen) ModelMend.bridge().settings(parent);
    }
}
