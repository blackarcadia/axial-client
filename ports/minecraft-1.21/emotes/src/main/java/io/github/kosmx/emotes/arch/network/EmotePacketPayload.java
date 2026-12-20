package io.github.kosmx.emotes.arch.network;

import io.github.kosmx.emotes.common.network.EmotePacket;
import io.github.kosmx.emotes.common.network.PacketBound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;
import org.jetbrains.annotations.NotNull;

public record EmotePacketPayload(@NotNull Id<?> id, @NotNull EmotePacket packet) implements CustomPayload {
   public static final PacketCodec<PacketByteBuf, EmotePacketPayload> EMOTE_CHANNEL_READER_S2C = reader(
      NetworkPlatformTools.EMOTE_CHANNEL_ID, PacketBound.CLIENT
   );
   public static final PacketCodec<PacketByteBuf, EmotePacketPayload> EMOTE_CHANNEL_READER_C2S = reader(
      NetworkPlatformTools.EMOTE_CHANNEL_ID, PacketBound.SERVER
   );
   public static final PacketCodec<PacketByteBuf, EmotePacketPayload> STREAM_CHANNEL_READER_S2C = reader(
      NetworkPlatformTools.STREAM_CHANNEL_ID, PacketBound.CLIENT
   );
   public static final PacketCodec<PacketByteBuf, EmotePacketPayload> STREAM_CHANNEL_READER_C2S = reader(
      NetworkPlatformTools.STREAM_CHANNEL_ID, PacketBound.SERVER
   );

   @NotNull
   public Id<? extends CustomPayload> getId() {
      return (Id<? extends CustomPayload>)this.id;
   }

   @NotNull
   public static CustomPayload playPacket(@NotNull EmotePacket packet) {
      return new EmotePacketPayload(NetworkPlatformTools.EMOTE_CHANNEL_ID, packet);
   }

   @NotNull
   public static CustomPayload streamPacket(@NotNull EmotePacket packet) {
      return new EmotePacketPayload(NetworkPlatformTools.STREAM_CHANNEL_ID, packet);
   }

   @NotNull
   public static PacketCodec<PacketByteBuf, EmotePacketPayload> reader(@NotNull Id<?> channel, PacketBound bound) {
      return CustomPayload.codecOf((payload, buf) -> payload.packet().write(buf, bound), buf -> new EmotePacketPayload(channel, new EmotePacket(buf, bound)));
   }
}
