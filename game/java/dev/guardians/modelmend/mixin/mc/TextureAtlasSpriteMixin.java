//#if MC>=1.15 && MC<1.21.11
package dev.guardians.modelmend.mixin.mc;

import dev.guardians.modelmend.core.GapMath;
import dev.guardians.modelmend.core.ModelMend;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextureAtlasSprite.class)
public abstract class TextureAtlasSpriteMixin {
    @Inject(method = "uvShrinkRatio", at = @At("RETURN"), cancellable = true)
    private void modelMend$scaleUvShrink(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(GapMath.scaleUvShrink(cir.getReturnValueF(), ModelMend.config()));
    }
}
//#endif
