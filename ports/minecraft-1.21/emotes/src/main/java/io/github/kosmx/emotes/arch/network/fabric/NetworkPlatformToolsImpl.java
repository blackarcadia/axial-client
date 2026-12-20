package io.github.kosmx.emotes.arch.network.fabric;

import io.github.kosmx.emotes.arch.network.NetworkPlatformTools;
import io.github.kosmx.emotes.fabric.EmotecraftFabricMod;
import java.util.Collection;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerConfigurationNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class NetworkPlatformToolsImpl implements NetworkPlatformTools {
   @Override
   public boolean canSendPlay(ServerPlayerEntity player, Identifier channel) {
      return ServerPlayNetworking.canSend(player, channel);
   }

   @Override
   public boolean canSendConfig(ServerConfigurationNetworkHandler player, Identifier channel) {
      return ServerConfigurationNetworking.canSend(player, channel);
   }

   @Override
   public Collection<ServerPlayerEntity> getTrackedBy(Entity entity) {
      return PlayerLookup.tracking(entity);
   }

   @Override
   public MinecraftServer getServer() {
      return EmotecraftFabricMod.SERVER_INSTANCE;
   }
}
