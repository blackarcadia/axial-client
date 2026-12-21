package org.axial.axialutils.client;

import java.util.Objects;
import static org.axial.axialutils.AxialProtocol.PRISON_SCORE_HANDSHAKE_VERSION;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class AxialModVerification {
   private static final String MOD_ID = "axialutils";
   private static final long HEARTBEAT_INTERVAL_MS = 30000L;
   private static final long HEARTBEAT_GRACE_MS = 5000L;
   private static long activeNonce = Long.MIN_VALUE;
   private static long lastHeartbeatSentAt;
   private static long lastHandshakeAt;
   private static String lastReportedServerVersion;
   private static Boolean lastReportedUpToDate;

   private AxialModVerification() {
   }

   public static void register() {
      PayloadTypeRegistry.playS2C().register(AxialModVerification.HandshakePayload.ID, AxialModVerification.HandshakePayload.CODEC);
      PayloadTypeRegistry.playC2S().register(AxialModVerification.HandshakePayload.ID, AxialModVerification.HandshakePayload.CODEC);
      ClientPlayNetworking.registerGlobalReceiver(AxialModVerification.HandshakePayload.ID, (payload, context) -> context.client().execute(() -> {
         activeNonce = payload.nonce();
         lastHandshakeAt = System.currentTimeMillis();
         lastHeartbeatSentAt = 0L;
         reportHandshakeStatus(context.client(), payload.version());
         sendHeartbeat();
      }));
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> clear());
   }

   public static void tick(MinecraftClient client) {
      if (client != null && client.player != null && client.world != null && activeNonce != Long.MIN_VALUE) {
         long now = System.currentTimeMillis();
         // Retry a pending reply as soon as the play channel is ready. Join-time
         // challenges must not restart a grace period and postpone the first reply.
         if (heartbeatDue(now)) sendHeartbeat();
      }
   }

    static boolean heartbeatDue(long now) {
        return activeNonce != Long.MIN_VALUE
                && (lastHeartbeatSentAt == 0L || now - lastHeartbeatSentAt >= HEARTBEAT_INTERVAL_MS);
    }

   private static void sendHeartbeat() {
      // Reply only to a received challenge on a live connection. Bukkit/proxy
      // channel advertisements can arrive later than the challenge itself.
      if (activeNonce != Long.MIN_VALUE && MinecraftClient.getInstance().getNetworkHandler() != null) {
         ClientPlayNetworking.send(new AxialModVerification.HandshakePayload(PRISON_SCORE_HANDSHAKE_VERSION, activeNonce));
         lastHeartbeatSentAt = System.currentTimeMillis();
      }
   }

   private static void reportHandshakeStatus(MinecraftClient client, String serverVersion) {
      if (client != null && client.player != null) {
         boolean upToDate = PRISON_SCORE_HANDSHAKE_VERSION.equals(serverVersion);
         if (!Objects.equals(serverVersion, lastReportedServerVersion) || !Boolean.valueOf(upToDate).equals(lastReportedUpToDate)) {
            lastReportedServerVersion = serverVersion;
            lastReportedUpToDate = upToDate;
            MutableText message = upToDate
               ? Text.literal("PrisonScore handshake: version Version 1.2 is up to date.").formatted(Formatting.GREEN)
               : (
                  serverVersion != null && !serverVersion.isBlank()
                     ? Text.literal("PrisonScore handshake: server is running " + serverVersion + ". Update required for Version 1.2.")
                        .formatted(Formatting.RED)
                     : Text.literal("PrisonScore handshake: server version was not provided.").formatted(Formatting.YELLOW)
               );
            client.player.sendMessage(message, false);
         }
      }
   }

   private static void clear() {
      activeNonce = Long.MIN_VALUE;
      lastHeartbeatSentAt = 0L;
      lastHandshakeAt = 0L;
      lastReportedServerVersion = null;
      lastReportedUpToDate = null;
   }

   @Environment(EnvType.CLIENT)
   public record HandshakePayload(String version, long nonce) implements CustomPayload {
      public static final Id<AxialModVerification.HandshakePayload> ID = new Id(Identifier.of("axialutils", "mod_verification"));
      public static final PacketCodec<RegistryByteBuf, AxialModVerification.HandshakePayload> CODEC = PacketCodec.tuple(
         PacketCodecs.STRING,
         AxialModVerification.HandshakePayload::version,
         net.minecraft.network.codec.PacketCodec.<io.netty.buffer.ByteBuf,Long>ofStatic((buf,value) -> buf.writeLong(value),io.netty.buffer.ByteBuf::readLong).cast(),
         AxialModVerification.HandshakePayload::nonce,
         AxialModVerification.HandshakePayload::new
      );

      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }
}
