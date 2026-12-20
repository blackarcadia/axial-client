package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemFeatureRenderer.class)
public abstract class ItemRendererShadowGlintMixin {
    @WrapOperation(method="getFoilBuffer",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/rendertype/RenderTypes;glint()Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType axial$specialGlint(Operation<RenderType> original,@Local(argsOnly=true) RenderType layer) {
        var type=ShadowArmorGlint.type(layer);var result=original.call();
        return type==null?result:ShadowArmorGlint.variant(result,type);
    }
    @WrapOperation(method="getFoilBuffer",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/rendertype/RenderTypes;glintTranslucent()Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType axial$specialTransparentGlint(Operation<RenderType> original,@Local(argsOnly=true) RenderType layer) {
        var type=ShadowArmorGlint.type(layer);var result=original.call();
        return type==null?result:ShadowArmorGlint.variant(result,type);
    }
}
