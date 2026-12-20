package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.item.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/** All GeckoLib 4 armor modes share this immediate glint-consumer path. */
@Mixin(value=GeoArmorRenderer.class,remap=false)
public abstract class GeoArmorGlintMixin {
    @WrapOperation(method="render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V",remap=true,
            at=@At(value="INVOKE",target="Lnet/minecraft/client/render/item/ItemRenderer;getArmorGlintConsumer(Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/RenderLayer;Z)Lnet/minecraft/client/render/VertexConsumer;",remap=true))
    private VertexConsumer axial$geoGlint(VertexConsumerProvider vertices,RenderLayer layer,boolean enchanted,Operation<VertexConsumer> original) {
        var special=ShadowArmorGlint.type(((GeoArmorRenderer<?>)(Object)this).getCurrentStack());
        return original.call(ShadowArmorGlint.consumers(vertices,special),layer,enchanted||special!=null);
    }
}
