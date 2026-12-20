package com.zigythebird.playeranim.util;

import com.zigythebird.playeranim.accessors.IAnimatedAvatar;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class ClientUtil {
   public static ClientPlayerEntity getClientPlayer() {
      return MinecraftClient.getInstance().player;
   }

   public static World getLevel() {
      return MinecraftClient.getInstance().world;
   }

   @Internal
   public static boolean shouldBeFirstPersonPass() {
      return shouldBeFirstPersonPass(MinecraftClient.getInstance().gameRenderer.getCamera());
   }

   @Internal
   public static boolean shouldBeFirstPersonPass(Camera camera) {
      return !camera.isThirdPerson()
         && camera.getFocusedEntity() instanceof IAnimatedAvatar player
         && player.playerAnimLib$getAnimManager().isActive()
         && player.playerAnimLib$getAnimManager().getFirstPersonMode() == FirstPersonMode.THIRD_PERSON_MODEL
         && player.playerAnimLib$getAnimManager().getFirstPersonTransitionProgress() == 1.0F
         && (!(camera.getFocusedEntity() instanceof LivingEntity) || !((LivingEntity)camera.getFocusedEntity()).isSleeping());
   }
}
