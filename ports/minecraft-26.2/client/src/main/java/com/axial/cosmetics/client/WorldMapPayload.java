package com.axial.cosmetics.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** World-border overview transport supplied by the standalone AxialWorldMap plugin. */
public record WorldMapPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<WorldMapPayload> ID = new Type<>(Identifier.fromNamespaceAndPath("axial_cosmetics", "world_map"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WorldMapPayload> CODEC = new StreamCodec<>() {
        @Override public WorldMapPayload decode(RegistryFriendlyByteBuf buffer) {
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return new WorldMapPayload(data);
        }

        @Override public void encode(RegistryFriendlyByteBuf buffer, WorldMapPayload payload) {
            buffer.writeBytes(payload.data);
        }
    };

    @Override public Type<? extends CustomPacketPayload> type() { return ID; }
}
