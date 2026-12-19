package com.axial.cosmetics.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server enchantment catalogue transport. */
public record EnchantmentPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<EnchantmentPayload> ID = new Type<>(Identifier.fromNamespaceAndPath("axial_cosmetics", "enchantments"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentPayload> CODEC = new StreamCodec<>() {
        @Override public EnchantmentPayload decode(RegistryFriendlyByteBuf buffer) {
            if(buffer.readableBytes()>28017)throw new IllegalArgumentException("Enchantment packet exceeds limit");
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return new EnchantmentPayload(data);
        }

        @Override public void encode(RegistryFriendlyByteBuf buffer, EnchantmentPayload payload) {
            buffer.writeBytes(payload.data);
        }
    };

    @Override public Type<? extends CustomPacketPayload> type() { return ID; }
}
