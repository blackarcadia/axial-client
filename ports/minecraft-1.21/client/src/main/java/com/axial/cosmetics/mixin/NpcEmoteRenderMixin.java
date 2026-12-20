package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.NpcEmoteDirector;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=PlayerEntityRenderer.class,priority=1100)
public abstract class NpcEmoteRenderMixin {
    @Inject(method="render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",at=@At("HEAD"))
    private void axial$updateActor(AbstractClientPlayerEntity player,float yaw,float partial,MatrixStack matrices,VertexConsumerProvider vertices,int light,CallbackInfo ci){NpcEmoteDirector.beforeRender(player);}
}
