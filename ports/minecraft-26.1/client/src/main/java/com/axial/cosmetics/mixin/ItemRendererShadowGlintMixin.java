package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemFeatureRenderer.class)
public abstract class ItemRendererShadowGlintMixin {
    @WrapMethod(method="getFoilRenderType")
    private static RenderType axial$specialGlint(RenderType layer,boolean solid,Operation<RenderType> original) {
        var special=ShadowArmorGlint.type(layer);
        var result=original.call(ShadowArmorGlint.original(layer),solid);
        return special==null?result:ShadowArmorGlint.variant(result,special);
    }
}
