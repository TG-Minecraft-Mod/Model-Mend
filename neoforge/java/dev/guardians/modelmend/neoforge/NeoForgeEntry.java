package dev.guardians.modelmend.neoforge;

import dev.guardians.modelmend.core.ModelMend;
import dev.guardians.modelmend.loader.SettingsButton;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = ModelMend.ID, dist = Dist.CLIENT)
public final class NeoForgeEntry {
    public NeoForgeEntry() {
        SettingsButton.add(null);
    }
}
