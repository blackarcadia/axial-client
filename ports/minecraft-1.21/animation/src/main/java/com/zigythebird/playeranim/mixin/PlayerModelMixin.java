package com.zigythebird.playeranim.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import com.zigythebird.playeranim.accessors.IBoneUpdater;
import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import java.util.function.Function;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerEntityModel.class, priority = 2001)
public class PlayerModelMixin extends BipedEntityModel<LivingEntity> implements IBoneUpdater {
   @Unique
   private final PlayerAnimBone pal$head = new PlayerAnimBone("head");
   @Unique
   private final PlayerAnimBone pal$torso = new PlayerAnimBone("torso");
   @Unique
   private final PlayerAnimBone pal$rightArm = new PlayerAnimBone("right_arm");
   @Unique
   private final PlayerAnimBone pal$leftArm = new PlayerAnimBone("left_arm");
   @Unique
   private final PlayerAnimBone pal$rightLeg = new PlayerAnimBone("right_leg");
   @Unique
   private final PlayerAnimBone pal$leftLeg = new PlayerAnimBone("left_leg");

   public PlayerModelMixin(ModelPart root, Function<Identifier, RenderLayer> renderType) {
      super(root);
   }

   @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
   private void setDefaultBeforeRender(LivingEntity entity,float limbAngle,float limbDistance,float age,float headYaw,float headPitch, CallbackInfo ci) {
      this.head.visible = true;
   }

   @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
   private void setupPlayerAnimation(LivingEntity entity,float limbAngle,float limbDistance,float age,float headYaw,float headPitch, CallbackInfo ci) {
      if (entity instanceof IAvatarAnimationState avatarRenderState && avatarRenderState.playerAnimLib$getAnimManager() != null) {
         AvatarAnimManager emote = avatarRenderState.playerAnimLib$getAnimManager();
         if (emote.isActive()) {
            this.pal$updatePart(emote, this.head, this.pal$head);
            this.pal$updatePart(emote, this.rightArm, this.pal$rightArm);
            this.pal$updatePart(emote, this.leftArm, this.pal$leftArm);
            this.pal$updatePart(emote, this.rightLeg, this.pal$rightLeg);
            this.pal$updatePart(emote, this.leftLeg, this.pal$leftLeg);
            this.pal$updatePart(emote, this.body, this.pal$torso);
         } else {
            this.pal$resetAll(emote);
         }

         if (avatarRenderState.playerAnimLib$isFirstPersonPass()) {
            this.head.visible = false;
            this.body.visible = false;
            this.leftLeg.visible = false;
            this.rightLeg.visible = false;
            FirstPersonConfiguration config = emote.getFirstPersonConfiguration();
            this.rightArm.visible = config.isShowRightArm();
            this.leftArm.visible = config.isShowLeftArm();
         }
      } else {
         this.pal$resetAll(null);
      }
   }

   @Override
   public void pal$updatePart(AvatarAnimManager emote, ModelPart part, PlayerAnimBone bone) {
      RenderUtil.copyVanillaPart(part, bone);
      emote.updatePart(part, bone);
   }

   @WrapWithCondition(
      method = "setArmAngle",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelPart;rotate(Lnet/minecraft/client/util/math/MatrixStack;)V")
   )
   private boolean translateToHand(ModelPart modelPart, MatrixStack poseStack) {
      var avatarRenderState=com.zigythebird.playeranim.compat.RenderContext.current();
      if (avatarRenderState != null
         && avatarRenderState.playerAnimLib$getAnimManager() != null
         && avatarRenderState.playerAnimLib$getAnimManager().isActive()) {
         poseStack.translate(modelPart.pivotX / 16.0F, modelPart.pivotY / 16.0F, modelPart.pivotZ / 16.0F);
         if (modelPart.pitch != 0.0F || modelPart.yaw != 0.0F || modelPart.roll != 0.0F) {
            RenderUtil.rotateZYX(poseStack.peek(), modelPart.roll, modelPart.yaw, modelPart.pitch);
         }

         poseStack.translate(0.0, (modelPart.yScale - 1.0F) * 0.609375, (modelPart.zScale - 1.0F) * 0.0625);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public void pal$resetAll(@Nullable AvatarAnimManager emote) {
   }
}
