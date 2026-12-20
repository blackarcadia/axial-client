package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CapeObstruction;
import com.axial.compat.PlayerEntityRenderState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeFeatureRenderer.class)
public abstract class CapeFeatureObstructionMixin {
    @Inject(method="render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/network/AbstractClientPlayerEntity;FFFFFF)V",at=@At("HEAD"),cancellable=true)
    private void axial$hideObstructedCape(MatrixStack matrices,VertexConsumerProvider vertices,int light,AbstractClientPlayerEntity player,float a,float b,float delta,float age,float yaw,float pitch,CallbackInfo ci) {
        if(CapeObstruction.hidesCape(PlayerEntityRenderState.capture(player,delta)))ci.cancel();
    }
}
