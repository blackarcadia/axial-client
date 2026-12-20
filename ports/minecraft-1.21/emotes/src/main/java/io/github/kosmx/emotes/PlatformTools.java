package io.github.kosmx.emotes;

import com.zigythebird.playeranim.PlayerAnimLibService;
import io.github.kosmx.emotes.main.config.ClientConfig;
import io.github.kosmx.emotes.mc.McUtils;
import io.github.kosmx.emotes.server.config.Serializer;
import io.github.kosmx.emotes.server.services.InstanceService;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.SystemToast.Type;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

public final class PlatformTools {
   public static final boolean HAS_SEARCHABLES = PlayerAnimLibService.INSTANCE.isModLoaded("searchables");

   @Nullable
   public static AbstractClientPlayerEntity getAvatarFromUUID(UUID uuid) {
      ClientWorld level = MinecraftClient.getInstance().world;
      return level == null ? null : (AbstractClientPlayerEntity)level.getPlayerByUuid(uuid);
   }

   public static void openExternalEmotesDir() {
      Util.getOperatingSystem().open(InstanceService.INSTANCE.getExternalEmoteDir());
   }

   public static ClientConfig getConfig() {
      return (ClientConfig)Serializer.getConfig();
   }

   public static Perspective getCameraType() {
      return MinecraftClient.getInstance().options.getPerspective();
   }

   public static void setCameraType(Perspective p) {
      MinecraftClient.getInstance().options.setPerspective(p);
   }

   public static void addToast(Text title, Text message) {
      SystemToast toast = SystemToast.create(MinecraftClient.getInstance(), Type.WORLD_BACKUP, title, message);
      MinecraftClient.getInstance().getToastManager().add(toast);
   }

   public static void addToast(Text message) {
      addToast(McUtils.MOD_NAME, message);
   }
}
