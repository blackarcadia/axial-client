package io.github.kosmx.emotes.arch.network.client.fabric;

import io.github.kosmx.emotes.arch.network.client.ClientNetwork;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class ClientNetworkImpl extends ClientNetwork {
   @Override
   public boolean isServerChannelOpen(Identifier id) {
      return ClientPlayNetworking.canSend(id);
   }

   @Override
   public void sendPlayPacket(CustomPayload payload) {
      ClientPlayNetworking.send(payload);
   }
}
