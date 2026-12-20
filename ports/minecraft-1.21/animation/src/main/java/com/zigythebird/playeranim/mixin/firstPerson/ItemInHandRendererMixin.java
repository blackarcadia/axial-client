package com.zigythebird.playeranim.mixin.firstPerson;

import com.zigythebird.playeranim.accessors.IAnimatedAvatar;
import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class ItemInHandRendererMixin {
   @Shadow
   private float equipProgressMainHand;
   @Shadow
   private float equipProgressOffHand;
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(
      method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void disableDefaultItemIfNeeded(
      float f, MatrixStack poseStack, VertexConsumerProvider.Immediate submitNodeCollector, ClientPlayerEntity localPlayer, int i, CallbackInfo ci
   ) {
      if (localPlayer instanceof IAnimatedAvatar
         && ((com.zigythebird.playeranim.accessors.IAnimatedAvatar)localPlayer).playerAnimLib$getAnimManager().isActive()
         && ((com.zigythebird.playeranim.accessors.IAnimatedAvatar)localPlayer).playerAnimLib$getAnimManager().getFirstPersonTransitionProgress() == 1.0F) {
         ci.cancel();
      }
   }

   @Inject(method = "updateHeldItems", at = @At("TAIL"))
   private void firstPersonTransitionLogic(CallbackInfo ci) {
      ClientPlayerEntity localPlayer = this.client.player;
      if (localPlayer instanceof IAnimatedAvatar) {
         AvatarAnimManager manager = ((com.zigythebird.playeranim.accessors.IAnimatedAvatar)localPlayer).playerAnimLib$getAnimManager();
         if (manager.getFirstPersonMode() == FirstPersonMode.THIRD_PERSON_MODEL) {
            float progress = 1.0F - manager.getFirstPersonTransitionProgress();
            progress = 0.4F + 0.6F * progress;
            this.equipProgressMainHand *= progress;
            this.equipProgressOffHand *= progress;
         }
      }
   }

   @Inject(
      method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void cancelItemRender(
      LivingEntity entity,
      ItemStack itemStack,
      ModelTransformationMode transformType,
      boolean leftHanded,
      MatrixStack poseStack,
      VertexConsumerProvider submitNodeCollector,
      int i,
      CallbackInfo ci
   ) {
      if (entity instanceof IAnimatedAvatar player
         && player.playerAnimLib$getAnimManager().isActive()
         && entity == MinecraftClient.getInstance().getCameraEntity()
         && !MinecraftClient.getInstance().gameRenderer.getCamera().isThirdPerson()
         && player.playerAnimLib$getAnimManager().getFirstPersonMode() == FirstPersonMode.THIRD_PERSON_MODEL) {
         FirstPersonConfiguration config = player.playerAnimLib$getAnimManager().getFirstPersonConfiguration();
         if (transformType != ModelTransformationMode.FIRST_PERSON_RIGHT_HAND && transformType != ModelTransformationMode.THIRD_PERSON_RIGHT_HAND) {
            if (!config.isShowLeftItem()) {
               ci.cancel();
            }
         } else if (!config.isShowRightItem()) {
            ci.cancel();
         }
      }
   }
}
