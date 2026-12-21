/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.Objects;
import static org.axial.axialutils.AxialProtocol.PRISON_SCORE_HANDSHAKE_VERSION;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

@Environment(value=EnvType.CLIENT)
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
        PayloadTypeRegistry.clientboundPlay().register(HandshakePayload.ID, HandshakePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(HandshakePayload.ID, HandshakePayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(HandshakePayload.ID, (payload, context) -> context.client().execute(() -> {
            activeNonce = payload.nonce();
            lastHandshakeAt = System.currentTimeMillis();
            lastHeartbeatSentAt = 0L;
            AxialModVerification.reportHandshakeStatus(context.client(), payload.version());
            AxialModVerification.sendHeartbeat();
        }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> AxialModVerification.clear());
    }

    public static void tick(Minecraft client) {
        if (client == null || client.player == null || client.level == null || activeNonce == Long.MIN_VALUE) {
            return;
        }
        long now = System.currentTimeMillis();
        // Keep retrying an initial reply until the play channel becomes ready.
        if (heartbeatDue(now)) AxialModVerification.sendHeartbeat();
    }

    static boolean heartbeatDue(long now) {
        return activeNonce != Long.MIN_VALUE
                && (lastHeartbeatSentAt == 0L || now - lastHeartbeatSentAt >= HEARTBEAT_INTERVAL_MS);
    }

    private static void sendHeartbeat() {
        // A received challenge establishes support for this reply. Do not wait
        // for Bukkit/proxy channel advertisements to catch up with the challenge.
        if (activeNonce == Long.MIN_VALUE || Minecraft.getInstance().getConnection() == null) {
            return;
        }
        ClientPlayNetworking.send((CustomPacketPayload)new HandshakePayload(PRISON_SCORE_HANDSHAKE_VERSION, activeNonce));
        lastHeartbeatSentAt = System.currentTimeMillis();
    }

    private static void reportHandshakeStatus(Minecraft client, String serverVersion) {
        if (client == null || client.player == null) {
            return;
        }
        boolean upToDate = PRISON_SCORE_HANDSHAKE_VERSION.equals(serverVersion);
        if (Objects.equals(serverVersion, lastReportedServerVersion) && Boolean.valueOf(upToDate).equals(lastReportedUpToDate)) {
            return;
        }
        lastReportedServerVersion = serverVersion;
        lastReportedUpToDate = upToDate;
        MutableComponent message = upToDate ? Component.literal((String)"PrisonScore handshake: version Version 1.2 is up to date.").withStyle(ChatFormatting.GREEN) : (serverVersion == null || serverVersion.isBlank() ? Component.literal((String)"PrisonScore handshake: server version was not provided.").withStyle(ChatFormatting.YELLOW) : Component.literal((String)("PrisonScore handshake: server is running " + serverVersion + ". Update required for Version 1.2.")).withStyle(ChatFormatting.RED));
        client.player.sendSystemMessage((Component)message);
    }

    private static void clear() {
        activeNonce = Long.MIN_VALUE;
        lastHeartbeatSentAt = 0L;
        lastHandshakeAt = 0L;
        lastReportedServerVersion = null;
        lastReportedUpToDate = null;
    }

    @Environment(value=EnvType.CLIENT)
    public record HandshakePayload(String version, long nonce) implements CustomPacketPayload
    {
        public static final CustomPacketPayload.Type<HandshakePayload> ID = new CustomPacketPayload.Type(Identifier.fromNamespaceAndPath((String)"axialutils", (String)"mod_verification"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HandshakePayload> CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.STRING_UTF8, HandshakePayload::version, (StreamCodec)ByteBufCodecs.LONG.cast(), HandshakePayload::nonce, HandshakePayload::new);

        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return ID;
        }
    }
}

