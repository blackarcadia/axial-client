package com.zigythebird.playeranim.animation;

import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.AnimationStack;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.ApiStatus.Internal;

public class AvatarAnimManager extends AnimationStack {
   private final AbstractClientPlayerEntity avatar;
   private float lastUpdateTime;
   private boolean isFirstTick = true;
   private float tickDelta;
   private float firstPersonTransitionProgress = 0.0F;
   private boolean firstPersonTransitioningToPAL;

   public AvatarAnimManager(AbstractClientPlayerEntity avatar) {
      this.avatar = avatar;
   }

   public void tickAnimation(AnimationStack playerAnimManager, AnimationData state) {
      playerAnimManager.getLayers().removeIf(pairx -> pairx.right() == null || ((IAnimation)pairx.right()).canRemove());

      for (Pair<Integer, IAnimation> pair : playerAnimManager.getLayers()) {
         IAnimation animation = (IAnimation)pair.right();
         if (animation.isActive()) {
            animation.setupAnim(state.copy());
         }
      }

      this.finishFirstTick();
   }

   public float getLastUpdateTime() {
      return this.lastUpdateTime;
   }

   public void updatedAt(float updateTime) {
      this.lastUpdateTime = updateTime;
   }

   public boolean isFirstTick() {
      return this.isFirstTick;
   }

   protected void finishFirstTick() {
      this.isFirstTick = false;
   }

   public float getTickDelta() {
      return this.tickDelta;
   }

   public float getFirstPersonTransitionProgress() {
      return this.firstPersonTransitionProgress;
   }

   public boolean isFirstPersonTransitioningToPAL() {
      return this.firstPersonTransitioningToPAL;
   }

   @Internal
   public void setTickDelta(float tickDelta) {
      this.tickDelta = tickDelta;
   }

   public void updatePart(ModelPart part, PlayerAnimBone bone) {
      ModelTransform initialPose = part.getDefaultTransform();
      bone = this.get3DTransform(bone);
      RenderUtil.translatePartToBone(part, bone, initialPose);
   }

   public void handleAnimations(float partialTick, boolean fullTick, boolean isFirstPersonPass) {
      Vec3d velocity = this.avatar.getVelocity();
      AvatarAnimManager animatableManager = ((com.zigythebird.playeranim.accessors.IAnimatedAvatar)this.avatar).playerAnimLib$getAnimManager();
      int currentTick = this.avatar.age;
      float currentFrameTime = currentTick + partialTick;
      AnimationData animationData = new AnimationData((float)((Math.abs(velocity.x) + Math.abs(velocity.z)) / 2.0), partialTick, isFirstPersonPass);
      if (fullTick) {
         animatableManager.tick(animationData.copy());
      }

      if (animatableManager.isFirstTick() || currentFrameTime != animatableManager.getLastUpdateTime()) {
         if (!MinecraftClient.getInstance().isPaused()) {
            animatableManager.updatedAt(currentFrameTime);
         }

         this.tickAnimation(animatableManager, animationData);
      }
   }

   public AbstractClientPlayerEntity getAvatar() {
      return this.avatar;
   }

   @Override
   public void tick(AnimationData state) {
      super.tick(state);
      int firstPersonTransitionLength = this.getFirstPersonTransitionLength();
      float target = this.getFirstPersonMode() == FirstPersonMode.THIRD_PERSON_MODEL ? 1.0F : 0.0F;
      if (firstPersonTransitionLength <= 0) {
         this.firstPersonTransitionProgress = target;
      } else {
         float step = 1.0F / firstPersonTransitionLength;
         if (this.firstPersonTransitionProgress < target) {
            this.firstPersonTransitionProgress += step;
            this.firstPersonTransitioningToPAL = true;
            if (this.firstPersonTransitionProgress > target) {
               this.firstPersonTransitionProgress = target;
            }
         } else if (this.firstPersonTransitionProgress > target) {
            this.firstPersonTransitionProgress -= step;
            this.firstPersonTransitioningToPAL = false;
            if (this.firstPersonTransitionProgress < target) {
               this.firstPersonTransitionProgress = target;
            }
         }
      }
   }
}
