package com.zigythebird.bendable_cuboids.mixin.playeranim;

import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.entity.LivingEntity;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemFeatureRenderer.class)
public class ItemInHandLayerMixin_playerAnim<S extends LivingEntity> {
   @Unique
   private final PlayerAnimBone bendableCuboids$rightArm = new PlayerAnimBone("right_arm");
   @Unique
   private final PlayerAnimBone bendableCuboids$leftArm = new PlayerAnimBone("left_arm");

   @Inject(
      method = "renderItem",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V", ordinal = 0)
   )
   private void renderMixin(
      S armedEntityRenderState,
      ItemStack itemStack,
      net.minecraft.client.render.model.json.ModelTransformationMode mode,
      Arm humanoidArm,
      MatrixStack poseStack,
      VertexConsumerProvider submitNodeCollector,
      int i,
      CallbackInfo ci
   ) {
      if (armedEntityRenderState instanceof IAvatarAnimationState state && state.playerAnimLib$getAnimManager().isActive()) {
         PlayerAnimBone bone = humanoidArm == Arm.LEFT ? this.bendableCuboids$leftArm : this.bendableCuboids$rightArm;
         bone.bend = 0.0F;
         state.playerAnimLib$getAnimManager().get3DTransform(bone);
         float offset = 0.25F;
         poseStack.translate(0.0F, offset, 0.0F);
         poseStack.multiply(RotationAxis.POSITIVE_X.rotation(bone.getBend()));
         poseStack.translate(0.0F, -offset, 0.0F);
      }
   }
}
