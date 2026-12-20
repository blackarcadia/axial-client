package io.github.kosmx.emotes.fabric.network;

import io.github.kosmx.emotes.arch.network.EmotePacketPayload;
import io.github.kosmx.emotes.arch.network.NetworkPlatformTools;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload.Id;

public class PayloadTypeRegistator {
   public static void init() {
      register(NetworkPlatformTools.EMOTE_CHANNEL_ID, EmotePacketPayload.EMOTE_CHANNEL_READER_S2C, EmotePacketPayload.EMOTE_CHANNEL_READER_C2S);
      register(NetworkPlatformTools.STREAM_CHANNEL_ID, EmotePacketPayload.STREAM_CHANNEL_READER_S2C, EmotePacketPayload.STREAM_CHANNEL_READER_C2S);
   }

   private static void register(
      Id<EmotePacketPayload> type, PacketCodec<PacketByteBuf, EmotePacketPayload> s2c, PacketCodec<PacketByteBuf, EmotePacketPayload> c2s
   ) {
      PayloadTypeRegistry.configurationS2C().register(type, s2c);
      PayloadTypeRegistry.configurationC2S().register(type, c2s);
      PayloadTypeRegistry.playS2C().register(type, s2c);
      PayloadTypeRegistry.playC2S().register(type, c2s);
   }
}
