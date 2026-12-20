package io.github.kosmx.emotes.arch.mixin;

import io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerMixin extends LivingEntity {
   @Shadow
   public abstract boolean isMainPlayer();

   protected PlayerMixin(EntityType<? extends LivingEntity> entityType, World level) {
      super(entityType, level);
   }

   @Inject(method = "updatePose", at = @At("TAIL"))
   private void updatePlayerPoseEvent(CallbackInfo ci) {
      if (this.isMainPlayer()
         && this instanceof IPlayerEntity
         && (
            this.getPose() == EntityPose.CROUCHING
               || this.getPose() == EntityPose.DYING
               || this.getPose() == EntityPose.SWIMMING
               || this.getPose() == EntityPose.FALL_FLYING
               || this.getPose() == EntityPose.SLEEPING
         )) {
         ((IPlayerEntity)(Object)this).emotecraft$playerEntersInvalidPose();
      }
   }
}
