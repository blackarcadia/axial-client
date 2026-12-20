package io.github.kosmx.emotes.arch.network;

import io.github.kosmx.emotes.arch.mixin.ServerCommonPacketListenerAccessor;
import io.github.kosmx.emotes.common.network.EmotePacket;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.jetbrains.annotations.NotNull;

public final class ModdedServerPlayNetwork extends AbstractServerNetwork {
   @NotNull
   private final ServerPlayNetworkHandler serverGamePacketListener;

   public ModdedServerPlayNetwork(@NotNull ServerPlayNetworkHandler serverGamePacketListener) {
      this.serverGamePacketListener = serverGamePacketListener;
   }

   @NotNull
   @Override
   protected EmotesMixinConnection getServerConnection() {
      return (EmotesMixinConnection)((ServerCommonPacketListenerAccessor)this.serverGamePacketListener).getConnection();
   }

   @NotNull
   @Override
   protected PlayerEntity getAvatar() {
      return this.serverGamePacketListener.player;
   }

   @Override
   public boolean isActive() {
      return true;
   }

   @Override
   public void sendPlayMessage(EmotePacket packet) {
      this.serverGamePacketListener.sendPacket(NetworkPlatformTools.playPacket(packet));
   }
}
