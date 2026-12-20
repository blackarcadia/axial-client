package com.axial.cosmetics.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Hides drawn equipment during an emote without mutating player inventory. */
@Mixin(LivingEntityRenderer.class)
public abstract class PlayerEntityRendererEmoteEquipmentMixin {
    @WrapWithCondition(method="render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/feature/FeatureRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/Entity;FFFFFF)V"))
    private boolean axial$equipmentVisibility(FeatureRenderer<?,?> layer,MatrixStack matrices,VertexConsumerProvider vertices,int light,Entity player,float a,float b,float delta,float age,float yaw,float pitch) {
        return !(player instanceof IPlayerEntity emoting)||!emoting.isPlayingEmote()
                ||!(layer instanceof ArmorFeatureRenderer||layer instanceof HeldItemFeatureRenderer||layer instanceof HeadFeatureRenderer||layer instanceof CapeFeatureRenderer||layer instanceof ElytraFeatureRenderer);
    }
}
