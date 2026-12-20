package io.github.kosmx.emotes.arch.network;

import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.common.network.EmotePacket;
import io.github.kosmx.emotes.common.tools.ServiceLoaderUtil;
import io.github.kosmx.emotes.mc.McUtils;
import java.util.Collection;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.CustomPayload.Id;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerConfigurationNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public interface NetworkPlatformTools {
   NetworkPlatformTools INSTANCE = ServiceLoaderUtil.loadServices(NetworkPlatformTools.class).findAny().orElseThrow();
   Id<EmotePacketPayload> EMOTE_CHANNEL_ID = new Id(McUtils.newIdentifier("emote"));
   Id<EmotePacketPayload> STREAM_CHANNEL_ID = new Id(McUtils.newIdentifier("stream"));

   boolean canSendPlay(ServerPlayerEntity var1, Identifier var2);

   boolean canSendConfig(ServerConfigurationNetworkHandler var1, Identifier var2);

   Collection<ServerPlayerEntity> getTrackedBy(Entity var1);

   @NotNull
   static Packet<?> createClientboundPacket(@NotNull Id<?> id, @NotNull EmotePacket packet) {
      return new CustomPayloadS2CPacket(new EmotePacketPayload(id, packet));
   }

   MinecraftServer getServer();

   @NotNull
   static Packet<?> playPacket(@NotNull EmotePacket packet) {
      return createClientboundPacket(EMOTE_CHANNEL_ID, packet);
   }

   @NotNull
   static Packet<?> streamPacket(@NotNull EmotePacket packet) {
      return createClientboundPacket(STREAM_CHANNEL_ID, packet);
   }

   static void tryReceive(@NotNull NetworkPlatformTools.PacketReceiver receiver) {
      try {
         receiver.receive();
      } catch (Exception var2) {
         CommonData.LOGGER.error("Invalid Emotecraft packet!", var2);
      }
   }

   @FunctionalInterface
   public interface PacketReceiver {
      void receive() throws Exception;
   }
}
