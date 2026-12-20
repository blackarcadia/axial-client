package org.axial.axialutils.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialVisualEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.21 renders entities immediately, so transparency is derived from the entity. */
@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
    @ModifyArg(method="render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"), index=4)
    private int axialutils$fadeLivingEntity(int color,@Local(argsOnly=true) LivingEntity entity) {
        return AxialVisualEffects.shouldFadeLivingEntity(entity) ? (color&0xFFFFFF)|(Math.round((color>>>24)*.1f)<<24) : color;
    }
    @Inject(method="getShadowRadius(Lnet/minecraft/entity/LivingEntity;)F",at=@At("HEAD"),cancellable=true)
    private void axialutils$hideShadows(LivingEntity entity,CallbackInfoReturnable<Float> cir) {
        if(!Boolean.TRUE.equals(AxialConfigManager.get().showPlayerShadows)) cir.setReturnValue(0f);
    }
    @Inject(method="getRenderLayer",at=@At("HEAD"),cancellable=true)
    private void axialutils$translucentLayer(LivingEntity entity,boolean visible,boolean translucent,boolean outline,CallbackInfoReturnable<RenderLayer> cir) {
        if(visible&&AxialVisualEffects.shouldFadeLivingEntity(entity)) {
            cir.setReturnValue(RenderLayer.getEntityTranslucent(((LivingEntityRenderer)(Object)this).getTexture(entity)));
        }
    }
}
