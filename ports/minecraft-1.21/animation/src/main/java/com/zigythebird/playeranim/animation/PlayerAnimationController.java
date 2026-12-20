package com.zigythebird.playeranim.animation;

import com.zigythebird.playeranim.PlayerAnimLibMod;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.animation.AnimationController;
import com.zigythebird.playeranimcore.animation.HumanoidAnimationController;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.math.Vec3f;
import com.zigythebird.playeranimcore.molang.MolangLoader;
import java.util.function.Function;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.mocha.MochaEngine;

public class PlayerAnimationController extends HumanoidAnimationController {
   protected final AbstractClientPlayerEntity avatar;

   public PlayerAnimationController(AbstractClientPlayerEntity avatar, AnimationController.AnimationStateHandler animationHandler) {
      this(avatar, animationHandler, MolangLoader::createNewEngine);
   }

   public PlayerAnimationController(
      AbstractClientPlayerEntity avatar,
      AnimationController.AnimationStateHandler animationHandler,
      Function<AnimationController, MochaEngine<AnimationController>> molangRuntime
   ) {
      super(animationHandler, molangRuntime);
      this.avatar = avatar;
   }

   public AbstractClientPlayerEntity getAvatar() {
      return this.avatar;
   }

   public boolean triggerAnimation(Identifier newAnimation, float startAnimFrom) {
      if (PlayerAnimResources.hasAnimation(newAnimation)) {
         this.triggerAnimation(PlayerAnimResources.getAnimation(newAnimation), startAnimFrom);
         return true;
      } else {
         PlayerAnimLibMod.LOGGER.error("Could not find animation with the name:" + newAnimation);
         return false;
      }
   }

   public boolean triggerAnimation(Identifier newAnimation) {
      return this.triggerAnimation(newAnimation, 0.0F);
   }

   public boolean replaceAnimationWithFade(@NotNull AbstractFadeModifier fadeModifier, @Nullable Identifier newAnimation, boolean fadeFromNothing) {
      if (PlayerAnimResources.hasAnimation(newAnimation)) {
         this.replaceAnimationWithFade(fadeModifier, PlayerAnimResources.getAnimation(newAnimation), fadeFromNothing);
         return true;
      } else {
         return false;
      }
   }

   public boolean replaceAnimationWithFade(@NotNull AbstractFadeModifier fadeModifier, @Nullable Identifier newAnimation) {
      return this.replaceAnimationWithFade(fadeModifier, newAnimation, true);
   }

   @Nullable
   public MatrixStack getBoneWorldPositionPoseStack(String name, float tickDelta, Vec3d cameraPos) {
      if (!this.activeBones.containsKey(name)) {
         return null;
      } else {
         MatrixStack poseStack = new MatrixStack();
         Vec3f pivot = this.getBonePosition(name);
         Vec3d position = this.avatar.getLerpedPos(tickDelta).subtract(cameraPos).add(pivot.x(), pivot.y(), pivot.z());
         poseStack.translate(position.getX(), position.getY(), position.getZ());
         poseStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - MathHelper.lerp(tickDelta, this.avatar.prevBodyYaw, this.avatar.bodyYaw)));
         RenderUtil.translateMatrixToBone(poseStack, this.activeBones.get(name));
         return poseStack;
      }
   }
}
