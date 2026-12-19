package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ItemScalerConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererItemScalerMixin {
    private float axial_cosmetics$itemScalerScale = 1.0f;

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void axial_cosmetics$captureHeldItemScale(AbstractClientPlayer player, float tickProgress, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack matrices, SubmitNodeCollector commandQueue, int light, CallbackInfo ci) {
        axial_cosmetics$itemScalerScale = hand == InteractionHand.MAIN_HAND ? ItemScalerConfig.mainHandScale() : ItemScalerConfig.offHandScale();
    }

    @Redirect(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
            )
    )
    private void axial_cosmetics$renderScaledHeldItem(ItemInHandRenderer renderer, LivingEntity entity, ItemStack stack, ItemDisplayContext renderMode, PoseStack matrices, SubmitNodeCollector commandQueue, int light) {
        if (axial_cosmetics$itemScalerScale != 1.0f) {
            matrices.pushPose();
            matrices.scale(axial_cosmetics$itemScalerScale, axial_cosmetics$itemScalerScale, axial_cosmetics$itemScalerScale);
            axial_cosmetics$invokeRenderItem(entity, stack, renderMode, matrices, commandQueue, light);
            matrices.popPose();
            return;
        }

        axial_cosmetics$invokeRenderItem(entity, stack, renderMode, matrices, commandQueue, light);
    }

    @Invoker("renderItem")
    protected abstract void axial_cosmetics$invokeRenderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext renderMode, PoseStack matrices, SubmitNodeCollector commandQueue, int light);
}
