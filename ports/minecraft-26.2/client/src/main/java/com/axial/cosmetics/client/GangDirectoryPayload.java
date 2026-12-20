package com.axial.cosmetics.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server gang directory transport. */
public record GangDirectoryPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<GangDirectoryPayload> ID = new Type<>(Identifier.fromNamespaceAndPath("axial_cosmetics", "gangs"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GangDirectoryPayload> CODEC = new StreamCodec<>() {
        @Override public GangDirectoryPayload decode(RegistryFriendlyByteBuf buffer) {
            if(buffer.readableBytes()>28017)throw new IllegalArgumentException("Gang directory packet exceeds limit");
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return new GangDirectoryPayload(data);
        }

        @Override public void encode(RegistryFriendlyByteBuf buffer, GangDirectoryPayload payload) {
            buffer.writeBytes(payload.data);
        }
    };

    @Override public Type<? extends CustomPacketPayload> type() { return ID; }
}
