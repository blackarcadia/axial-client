package com.axial.cosmetics.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Raw plugin-message payload shared with PrisonsCore's minimap overview service. */
public record MinimapMapPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<MinimapMapPayload> ID = new Type<>(Identifier.fromNamespaceAndPath("axial_cosmetics", "minimap_map"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MinimapMapPayload> CODEC = new StreamCodec<>() {
        @Override public MinimapMapPayload decode(RegistryFriendlyByteBuf buffer) {
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return new MinimapMapPayload(data);
        }

        @Override public void encode(RegistryFriendlyByteBuf buffer, MinimapMapPayload payload) {
            buffer.writeBytes(payload.data);
        }
    };

    @Override public Type<? extends CustomPacketPayload> type() { return ID; }
}
