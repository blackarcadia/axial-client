package io.github.kosmx.emotes.arch;

import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.screen.ingame.FastMenuScreen;
import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.main.network.ClientEmotePlay;
import io.github.kosmx.emotes.main.network.ClientPacketManager;
import io.github.kosmx.emotes.mc.McUtils;
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.util.Util;

public class EmotecraftClientMod {
   protected static final String KEYBIND_CATEGORY = "key.categories.emotecraft";
   public static final KeyBinding OPEN_MENU_KEY = new KeyBinding("key.emotecraft.fastchoose", Type.KEYSYM, 66, KEYBIND_CATEGORY);
   public static final KeyBinding STOP_EMOTE_KEY = new KeyBinding("key.emotecraft.stop", Type.KEYSYM, -1, KEYBIND_CATEGORY);
   private static int tick = 0;

   protected void onInitializeClient() {
      loadEmotes();
      ClientPacketManager.init();
   }

   protected void onClientTick(MinecraftClient minecraft) {
      if (tick++ % 21 == 20) {
         ClientEmotePlay.checkQueue();
      }

      if (OPEN_MENU_KEY.wasPressed() && (PlatformTools.getConfig().alwaysOpenEmoteScreen.get() || minecraft.player == minecraft.getCameraEntity())) {
         minecraft.setScreen(new FastMenuScreen(null));
      }

      if (STOP_EMOTE_KEY.wasPressed()) {
         ClientEmotePlay.clientStopLocalEmote();
      }
   }

   public static CompletableFuture<Void> loadEmotes() {
      return CompletableFuture.supplyAsync(UniversalEmoteSerializer::loadEmotes, Util.getIoWorkerExecutor()).thenAccept(emotes -> {
         EmoteHolder.clearEmotes();
         EmoteHolder.addEmoteToList(UniversalEmoteSerializer.getLoadedEmotes(), null);
      }).exceptionally(th -> {
         CommonData.LOGGER.error("Failed to reload emotes!", th);
         return null;
      });
   }

   public static int getTick() {
      return tick;
   }
}
