package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import org.axial.axialutils.client.FissureHighlightTracker;
import org.axial.axialutils.client.InvasionZoneTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPlayNetworkHandler.class)
abstract class ClientPlayNetworkHandlerMixin {
   @Inject(method = "onBlockBreakingProgress", at = @At("TAIL"))
   private void axialutils$trackFissureBreaking(BlockBreakingProgressS2CPacket packet, CallbackInfo ci) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.world == null) {
         FissureHighlightTracker.clear();
      } else {
         FissureHighlightTracker.onBlockBreakingProgress(client.world, packet.getPos(), packet.getProgress());
      }
   }

   @Inject(method = "onChatMessage", at = @At("TAIL"))
   private void axialutils$captureChatMessage(ChatMessageS2CPacket packet, CallbackInfo ci) {
      if (packet != null) {
         InvasionZoneTracker.onChatMessage(packet.body().content());
      }
   }

   @Inject(method = "onGameMessage", at = @At("TAIL"))
   private void axialutils$captureGameMessage(GameMessageS2CPacket packet, CallbackInfo ci) {
      if (packet != null) {
         InvasionZoneTracker.onOverlayMessage(packet.content().getString());
      }
   }
}
