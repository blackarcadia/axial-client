package com.zigythebird.playeranim.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import com.zigythebird.playeranim.compat.RenderContext;
import com.zigythebird.playeranim.util.ClientUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value=PlayerEntityRenderer.class,priority=2000)
public abstract class AvatarRendererMixin {
    @WrapMethod(method="render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V")
    private void playerAnimLib$render(AbstractClientPlayerEntity player,float yaw,float tickDelta,MatrixStack matrices,VertexConsumerProvider vertices,int light,Operation<Void> original) {
        var state=(IAvatarAnimationState)player;var manager=state.playerAnimLib$getAnimManager();
        manager.setTickDelta(tickDelta);
        boolean previous=state.playerAnimLib$isFirstPersonPass();
        state.playerAnimLib$setFirstPersonPass(player==MinecraftClient.getInstance().getCameraEntity()&&ClientUtil.shouldBeFirstPersonPass());
        try {RenderContext.render(state,()->original.call(player,yaw,tickDelta,matrices,vertices,light));}
        finally {state.playerAnimLib$setFirstPersonPass(previous);}
    }
}
