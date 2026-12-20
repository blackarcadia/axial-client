package io.github.kosmx.emotes.arch.network;

import io.github.kosmx.emotes.common.network.EmotePacket;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.NotNull;

public final class AvatarServerPlayNetwork extends AbstractServerNetwork {
   @NotNull
   private final AbstractClientPlayerEntity avatar;

   public AvatarServerPlayNetwork(@NotNull AbstractClientPlayerEntity avatar) {
      if (avatar instanceof PlayerEntity) {
         throw new UnsupportedOperationException("For players, use ModdedServerPlayNetwork!");
      } else {
         this.avatar = avatar;
      }
   }

   @NotNull
   @Override
   protected EmotesMixinConnection getServerConnection() {
      throw new UnsupportedOperationException("Only players can have a connection!");
   }

   @NotNull
   @Override
   protected AbstractClientPlayerEntity getAvatar() {
      return this.avatar;
   }

   @Override
   public boolean isActive() {
      return false;
   }

   @Override
   public void sendPlayMessage(EmotePacket bytes) {
      throw new UnsupportedOperationException("Only players can have a connection!");
   }
}
