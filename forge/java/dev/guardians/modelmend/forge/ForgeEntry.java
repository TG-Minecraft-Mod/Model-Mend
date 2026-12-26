package dev.guardians.modelmend.forge;

import dev.guardians.modelmend.core.ModelMend;
import dev.guardians.modelmend.loader.SettingsButton;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ModelMend.ID)
public final class ForgeEntry {
    public ForgeEntry(FMLJavaModLoadingContext context) {
        SettingsButton.add(context);
    }

    public ForgeEntry() {
        SettingsButton.add(null);
    }
}
