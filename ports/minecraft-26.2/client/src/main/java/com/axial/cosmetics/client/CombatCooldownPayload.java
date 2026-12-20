package com.axial.cosmetics.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server-authoritative combat countdown transport. */
public record CombatCooldownPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<CombatCooldownPayload> ID = new Type<>(Identifier.fromNamespaceAndPath("axial_cosmetics", "combat"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatCooldownPayload> CODEC = new StreamCodec<>() {
        @Override public CombatCooldownPayload decode(RegistryFriendlyByteBuf buffer) {
            if(buffer.readableBytes()!=9)throw new IllegalArgumentException("Invalid combat cooldown packet");
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return new CombatCooldownPayload(data);
        }

        @Override public void encode(RegistryFriendlyByteBuf buffer, CombatCooldownPayload payload) {
            buffer.writeBytes(payload.data);
        }
    };

    @Override public Type<? extends CustomPacketPayload> type() { return ID; }
}
