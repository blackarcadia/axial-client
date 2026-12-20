package io.github.kosmx.emotes.arch.network;

import io.github.kosmx.emotes.common.network.EmotePacket;
import io.github.kosmx.emotes.common.network.objects.NetData;
import io.github.kosmx.emotes.server.network.AbstractServerEmotePlay;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public final class CommonServerNetworkHandler extends AbstractServerEmotePlay<AbstractServerNetwork> {
   private final Map<UUID, AvatarServerPlayNetwork> nonPlayers = new WeakHashMap<>();

   public void receiveMessage(EmotePacket packet, PlayerEntity player) {
      if (player instanceof ServerPlayerEntity serverPlayer) {
         try {
            this.receiveMessage(packet, getHandler(serverPlayer.networkHandler));
         } catch (IOException var5) {
            throw new RuntimeException(var5);
         }
      }
   }

   public static ModdedServerPlayNetwork getHandler(ServerPlayNetworkHandler handler) {
      return ((EmotesMixinNetwork)handler).emotecraft$getServerNetworkInstance();
   }

   public void receiveStreamMessage(EmotePacket packet, PlayerEntity player) {
      if (player instanceof ServerPlayerEntity serverPlayer) {
         this.receiveStreamMessage(serverPlayer, getHandler(serverPlayer.networkHandler), packet);
      }
   }

   public void receiveStreamMessage(ServerPlayerEntity player, ModdedServerPlayNetwork handler, EmotePacket packet) {
      player.networkHandler.disconnect(Text.literal("This server does not support streaming!"));
   }

   protected UUID getUUIDFromPlayer(AbstractServerNetwork player) {
      return player.getAvatar().getUuid();
   }

   protected AbstractServerNetwork getPlayerFromUUID(UUID player) {
      ServerPlayerEntity serverPlayer = NetworkPlatformTools.INSTANCE.getServer().getPlayerManager().getPlayer(player);
      if (serverPlayer != null) {
         return this.getPlayerNetworkInstance(serverPlayer);
      } else {
         if (!this.nonPlayers.containsKey(player)) {
            for (ServerWorld level : NetworkPlatformTools.INSTANCE.getServer().getWorlds()) {
               if (level.getEntity(player) instanceof AbstractClientPlayerEntity avatar) {
                  this.nonPlayers.put(player, new AvatarServerPlayNetwork(avatar));
                  break;
               }
            }
         }

         return this.nonPlayers.get(player);
      }
   }

   public AbstractServerNetwork getPlayerNetworkInstance(ServerPlayerEntity player) {
      return ((EmotesMixinNetwork)player.networkHandler).emotecraft$getServerNetworkInstance();
   }

   protected void sendForEveryoneElse(NetData data, AbstractServerNetwork player) {
      for (ServerPlayerEntity target : NetworkPlatformTools.INSTANCE.getTrackedBy(player.getAvatar())) {
         AbstractServerNetwork targetInstance = this.getPlayerNetworkInstance(target);
         if (targetInstance != player && NetworkPlatformTools.INSTANCE.canSendPlay(target, NetworkPlatformTools.EMOTE_CHANNEL_ID.id())) {
            this.sendForPlayer(data, player, targetInstance);
         }
      }
   }

   public static CommonServerNetworkHandler getInstance() {
      return (CommonServerNetworkHandler)AbstractServerEmotePlay.getInstance();
   }
}
