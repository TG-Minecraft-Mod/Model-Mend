//#if MC>=26.1
package dev.guardians.modelmend.mixin.mc;

import dev.guardians.modelmend.core.Config;
import dev.guardians.modelmend.core.GapMath;
import dev.guardians.modelmend.core.ModelMend;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Subtle block cuboid expansion on 26.x where TextureAtlasSprite.uvShrinkRatio() was removed. */
@Mixin(FaceBakery.class)
public abstract class FaceBakeryMixin {
    // Compute default UVs from vanilla bounds before expanding geometry.
    // Otherwise transparency sampling can read pixels outside the sprite.
    private static final String TRANSPARENCY = "Lnet/minecraft/client/resources/model/cuboid/FaceBakery;computeMaterialTransparency(Lnet/minecraft/client/resources/model/sprite/Material$Baked;Lnet/minecraft/client/resources/model/cuboid/CuboidFace$UVs;)Lcom/mojang/blaze3d/platform/Transparency;";

    @ModifyVariable(
        method = "bakeQuad(Lnet/minecraft/client/resources/model/ModelBaker;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Lnet/minecraft/client/resources/model/cuboid/CuboidFace;Lnet/minecraft/client/resources/model/sprite/Material$Baked;Lnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/cuboid/CuboidRotation;Lnet/minecraft/core/Direction;I)Lnet/minecraft/client/resources/model/geometry/BakedQuad;",
        at = @At(value = "INVOKE", target = TRANSPARENCY),
        argsOnly = true,
        ordinal = 0
    )
    private static Vector3fc modelMend$expandFrom(Vector3fc from) {
        Config cfg = ModelMend.config();
        if (!cfg.activeForBlocks() || cfg.blockExpansion <= 0.0f) return from;
        float[] b = {from.x(), from.y(), from.z(), from.x(), from.y(), from.z()};
        GapMath.expandBlockBounds(b, cfg.blockExpansion);
        return new Vector3f(b[0], b[1], b[2]);
    }

    @ModifyVariable(
        method = "bakeQuad(Lnet/minecraft/client/resources/model/ModelBaker;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Lnet/minecraft/client/resources/model/cuboid/CuboidFace;Lnet/minecraft/client/resources/model/sprite/Material$Baked;Lnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/cuboid/CuboidRotation;Lnet/minecraft/core/Direction;I)Lnet/minecraft/client/resources/model/geometry/BakedQuad;",
        at = @At(value = "INVOKE", target = TRANSPARENCY),
        argsOnly = true,
        ordinal = 1
    )
    private static Vector3fc modelMend$expandTo(Vector3fc to) {
        Config cfg = ModelMend.config();
        if (!cfg.activeForBlocks() || cfg.blockExpansion <= 0.0f) return to;
        float[] b = {to.x(), to.y(), to.z(), to.x(), to.y(), to.z()};
        GapMath.expandBlockBounds(b, cfg.blockExpansion);
        return new Vector3f(b[3], b[4], b[5]);
    }
}
//#endif
