package com.zigythebird.playeranim.mixin.firstPerson;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=LivingEntityRenderer.class,priority=2000)
public class LivingEntityRendererMixin {
    @WrapWithCondition(method="render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/feature/FeatureRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/Entity;FFFFFF)V"))
    private boolean playerAnimLib$filterFirstPersonLayers(FeatureRenderer<?,?> layer,MatrixStack matrices,VertexConsumerProvider vertices,int light,Entity entity,float a,float b,float delta,float age,float yaw,float pitch) {
        return !(entity instanceof IAvatarAnimationState state)||!state.playerAnimLib$isFirstPersonPass()
                ||layer instanceof PlayerHeldItemFeatureRenderer||layer instanceof ArmorFeatureRenderer;
    }
}
