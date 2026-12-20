package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.axial.axialutils.client.WarpWaypointManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPlayNetworkHandler.class)
abstract class ClientPlayNetworkHandlerCommandMixin {
   @Inject(method = "sendChatCommand", at = @At("HEAD"))
   private void axialutils$rememberWarpCommand(String command, CallbackInfo ci) {
      WarpWaypointManager.rememberWarpCommand(command, MinecraftClient.getInstance());
   }
}
