package dev.guardians.modelmend.mixin.mc;

import dev.guardians.modelmend.core.Config;
import dev.guardians.modelmend.core.GapMath;
import dev.guardians.modelmend.core.ModelMend;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
//#if MC<26.1
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif
//#if MC>=1.19.3 && MC<26.1
import org.joml.Vector3f;
//#endif
//#if MC>=26.1
import com.mojang.math.Quadrant;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//#endif

@Mixin(ItemModelGenerator.class)
public abstract class ItemModelGeneratorMixin {
    //#if MC<26.1
    @Inject(method = "createSideElements", at = @At("RETURN"))
    //#if MC<1.21.5
    private void modelMend$expandSides(CallbackInfoReturnable<List<BlockElement>> cir) {
    //#endif
    //#if MC>=1.21.5
    private static void modelMend$expandSides(CallbackInfoReturnable<List<BlockElement>> cir) {
    //#endif
        Config cfg = ModelMend.config();
        if (!cfg.activeForItems()) return;
        List<BlockElement> list = cir.getReturnValue();
        if (list == null || list.isEmpty()) return;
        float[] b = new float[6];
        for (int i = 0; i < list.size(); i++) {
            BlockElement el = list.get(i);
            //#if MC<1.21.5
            Map<Direction, BlockElementFace> faces = el.faces;
            //#endif
            //#if MC>=1.21.5
            Map<Direction, BlockElementFace> faces = el.faces();
            //#endif
            if (faces.size() != 1) continue;
            Direction dir = faces.keySet().iterator().next();
            //#if MC<1.19.3
            b[0] = el.from.x();
            b[1] = el.from.y();
            b[2] = el.from.z();
            b[3] = el.to.x();
            b[4] = el.to.y();
            b[5] = el.to.z();
            GapMath.expandSideElement(b, modelMend$dir(dir), cfg.itemExpansion, cfg.itemRecess);
            el.from.set(b[0], b[1], b[2]);
            el.to.set(b[3], b[4], b[5]);
            //#endif
            //#if MC>=1.19.3 && MC<1.21.5
            b[0] = el.from.x;
            b[1] = el.from.y;
            b[2] = el.from.z;
            b[3] = el.to.x;
            b[4] = el.to.y;
            b[5] = el.to.z;
            GapMath.expandSideElement(b, modelMend$dir(dir), cfg.itemExpansion, cfg.itemRecess);
            el.from.set(b[0], b[1], b[2]);
            el.to.set(b[3], b[4], b[5]);
            //#endif
            //#if MC>=1.21.5
            b[0] = el.from().x();
            b[1] = el.from().y();
            b[2] = el.from().z();
            b[3] = el.to().x();
            b[4] = el.to().y();
            b[5] = el.to().z();
            GapMath.expandSideElement(b, modelMend$dir(dir), cfg.itemExpansion, cfg.itemRecess);
            list.set(i, new BlockElement(new Vector3f(b[0], b[1], b[2]), new Vector3f(b[3], b[4], b[5]),
                el.faces(), el.rotation(), el.shade(), el.lightEmission()));
            //#endif
        }
    }
    //#endif

    //#if MC>=26.1
    @Redirect(
        method = "bakeSideFaces",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/cuboid/FaceBakery;bakeQuad(Lnet/minecraft/client/resources/model/ModelBaker$Interner;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Lnet/minecraft/client/resources/model/cuboid/CuboidFace$UVs;Lcom/mojang/math/Quadrant;Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;Lnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/cuboid/CuboidRotation;)Lnet/minecraft/client/resources/model/geometry/BakedQuad;"
        )
    )
    private static BakedQuad modelMend$expandSideQuad(
        ModelBaker.Interner interner,
        Vector3fc from,
        Vector3fc to,
        CuboidFace.UVs uvs,
        Quadrant quadrant,
        BakedQuad.MaterialInfo material,
        Direction direction,
        ModelState modelState,
        CuboidRotation rotation
    ) {
        Config cfg = ModelMend.config();
        if (cfg.activeForItems()) {
            float[] b = {from.x(), from.y(), from.z(), to.x(), to.y(), to.z()};
            GapMath.expandSideElement(b, modelMend$dir(direction), cfg.itemExpansion, cfg.itemRecess);
            from = new Vector3f(b[0], b[1], b[2]);
            to = new Vector3f(b[3], b[4], b[5]);
        }
        return FaceBakery.bakeQuad(interner, from, to, uvs, quadrant, material, direction, modelState, rotation);
    }
    //#endif

    private static int modelMend$dir(Direction d) {
        if (d == Direction.DOWN) return GapMath.DIR_DOWN;
        if (d == Direction.UP) return GapMath.DIR_UP;
        if (d == Direction.NORTH) return GapMath.DIR_NORTH;
        if (d == Direction.SOUTH) return GapMath.DIR_SOUTH;
        if (d == Direction.WEST) return GapMath.DIR_WEST;
        return GapMath.DIR_EAST;
    }
}
