package io.github.kosmx.emotes.arch.network;

import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.common.network.EmotePacket;
import io.github.kosmx.emotes.common.network.objects.NetData;
import java.util.function.Consumer;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerPlayerConfigurationTask;
import net.minecraft.server.network.ServerPlayerConfigurationTask.Key;
import org.jetbrains.annotations.NotNull;

public class ConfigTask implements ServerPlayerConfigurationTask {
   public static final Key TYPE = new Key("emotes:config");

   public void sendPacket(@NotNull Consumer<Packet<?>> consumer) {
      NetData configData = new EmotePacket.Builder().configureToConfigExchange().build().data;
      configData.versions.put((byte)-128, (byte)1);

      try {
         EmotePacket packet = new EmotePacket.Builder(configData).build();
         consumer.accept(NetworkPlatformTools.playPacket(packet));
      } catch (Throwable var4) {
         CommonData.LOGGER.warn("Failed to configure client!", var4);
      }
   }

   @NotNull
   public Key getKey() {
      return TYPE;
   }
}
