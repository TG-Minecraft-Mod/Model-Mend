package dev.guardians.modelmend.legacy;

import dev.guardians.modelmend.core.Config;
import dev.guardians.modelmend.core.ModelMend;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Forge 1.12.2 client-only entrypoint. Seals 2D item seams via ModelBakeEvent. */
@Mod(modid = ModelMend.ID, name = "Model Mend", version = "@VERSION@", clientSideOnly = true,
    acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*",
    guiFactory = "dev.guardians.modelmend.legacy.GuiFactory")
public final class LegacyForge {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModelMend.bridge();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onModelBake(ModelBakeEvent event) {
        Config cfg = ModelMend.config();
        if (!cfg.activeForItems()) return;
        float expand = cfg.itemExpansion / 16.0f;
        float recess = cfg.itemRecess / 16.0f;
        Map<BakedQuad, Boolean> seen = new IdentityHashMap<BakedQuad, Boolean>();
        for (ModelResourceLocation loc : event.getModelRegistry().getKeys()) {
            IBakedModel model = event.getModelRegistry().getObject(loc);
            if (model == null || model.isGui3d()) continue;
            List<BakedQuad> quads = model.getQuads(null, null, 0L);
            if (quads == null) continue;
            for (BakedQuad quad : quads) {
                if (quad == null || seen.put(quad, Boolean.TRUE) != null) continue;
                EnumFacing face = quad.getFace();
                if (face == null || face == EnumFacing.NORTH || face == EnumFacing.SOUTH) continue;
                adjustQuad(quad.getVertexData(), face, expand, recess);
            }
        }
    }

    private static void adjustQuad(int[] data, EnumFacing face, float expand, float recess) {
        if (data == null || data.length < 28) return;
        int stride = data.length / 4;
        float cx = 0.0f, cy = 0.0f, cz = 0.0f;
        for (int v = 0; v < 4; v++) {
            int o = v * stride;
            cx += Float.intBitsToFloat(data[o]);
            cy += Float.intBitsToFloat(data[o + 1]);
            cz += Float.intBitsToFloat(data[o + 2]);
        }
        cx *= 0.25f;
        cy *= 0.25f;
        cz *= 0.25f;

        for (int v = 0; v < 4; v++) {
            int o = v * stride;
            float x = Float.intBitsToFloat(data[o]);
            float y = Float.intBitsToFloat(data[o + 1]);
            float z = Float.intBitsToFloat(data[o + 2]);
            if (face == EnumFacing.UP || face == EnumFacing.DOWN) {
                x += x < cx ? -expand : expand;
                z += z < cz ? -expand : expand;
                y += face == EnumFacing.UP ? -recess : recess;
            } else {
                y += y < cy ? -expand : expand;
                z += z < cz ? -expand : expand;
                x += face == EnumFacing.EAST ? -recess : recess;
            }
            data[o] = Float.floatToRawIntBits(x);
            data[o + 1] = Float.floatToRawIntBits(y);
            data[o + 2] = Float.floatToRawIntBits(z);
        }
    }
}
