package io.github.kosmx.emotes.main;

import io.github.kosmx.emotes.arch.network.CommonServerNetworkHandler;
import io.github.kosmx.emotes.common.SerializableConfig;
import io.github.kosmx.emotes.main.config.ClientConfig;
import io.github.kosmx.emotes.main.config.ClientConfigSerializer;
import io.github.kosmx.emotes.server.config.ConfigSerializer;
import io.github.kosmx.emotes.server.config.Serializer;
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public abstract class EmotecraftMod {
   protected void onInitialize(boolean isClient) {
      if (isClient) {
         Serializer.INSTANCE = new Serializer<>(new ClientConfigSerializer(), ClientConfig.class);
      } else {
         Serializer.INSTANCE = new Serializer<>(new ConfigSerializer<>(SerializableConfig::new), SerializableConfig.class);
         UniversalEmoteSerializer.loadEmotes();
      }
   }

   protected void onStartTracking(Entity entity, PlayerEntity player) {
      if (entity instanceof ServerPlayerEntity tracked && player instanceof ServerPlayerEntity tracker) {
         CommonServerNetworkHandler.getInstance()
            .playerStartTracking(
               CommonServerNetworkHandler.getInstance().getPlayerNetworkInstance(tracked),
               CommonServerNetworkHandler.getInstance().getPlayerNetworkInstance(tracker)
            );
      }
   }
}
