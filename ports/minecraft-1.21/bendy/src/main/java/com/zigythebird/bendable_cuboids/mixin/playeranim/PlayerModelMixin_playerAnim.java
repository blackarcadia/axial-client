package com.zigythebird.bendable_cuboids.mixin.playeranim;

import com.zigythebird.bendable_cuboids.api.IMutableModel;
import com.zigythebird.bendable_cuboids.impl.compatibility.PlayerBendHelper;
import com.zigythebird.playeranim.accessors.IBoneUpdater;
import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerEntityModel.class, priority = 2002)
public abstract class PlayerModelMixin_playerAnim extends BipedEntityModel<LivingEntity> implements IBoneUpdater, IMutableModel {
   @Shadow
   @Final
   public ModelPart jacket;
   @Shadow
   @Final
   public ModelPart rightSleeve;
   @Shadow
   @Final
   public ModelPart leftSleeve;
   @Shadow
   @Final
   public ModelPart rightPants;
   @Shadow
   @Final
   public ModelPart leftPants;
   @Unique
   private AvatarAnimManager bc$animation = null;

   public PlayerModelMixin_playerAnim(ModelPart root) {
      super(root);
   }

   @Inject(
      method = {
            "pal$updatePart"
      },
      at = @At("RETURN"), remap = false
   )
   public void bc$updatePart(AvatarAnimManager emote, ModelPart part, PlayerAnimBone bone, CallbackInfo ci) {
      this.bc$animation = emote;
      if (this.head != part) {
         PlayerBendHelper.bend(part, bone.getBend());
         if (this.body == part) {
            PlayerBendHelper.bend(this.jacket, bone.getBend());
         } else if (this.rightArm == part) {
            PlayerBendHelper.bend(this.rightSleeve, bone.getBend());
         } else if (this.leftArm == part) {
            PlayerBendHelper.bend(this.leftSleeve, bone.getBend());
         } else if (this.rightLeg == part) {
            PlayerBendHelper.bend(this.rightPants, bone.getBend());
         } else if (this.leftLeg == part) {
            PlayerBendHelper.bend(this.leftPants, bone.getBend());
         }
      }
   }

   @Inject(method = "pal$resetAll", at = @At("RETURN"), remap = false)
   public void bc$resetAll(@Nullable AvatarAnimManager emote, CallbackInfo ci) {
      PlayerBendHelper.resetBend(this.body);
      PlayerBendHelper.resetBend(this.leftArm);
      PlayerBendHelper.resetBend(this.rightArm);
      PlayerBendHelper.resetBend(this.leftLeg);
      PlayerBendHelper.resetBend(this.rightLeg);
      PlayerBendHelper.resetBend(this.jacket);
      PlayerBendHelper.resetBend(this.leftSleeve);
      PlayerBendHelper.resetBend(this.rightSleeve);
      PlayerBendHelper.resetBend(this.leftPants);
      PlayerBendHelper.resetBend(this.rightPants);
      this.bc$animation = null;
   }

   @Nullable
   @Override
   public AvatarAnimManager bc$getAnimation() {
      return this.bc$animation;
   }
}
