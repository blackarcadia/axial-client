package org.axial.axialutils.client;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class CpsTracker {
   private static final long SAMPLE_WINDOW_MS = 1000L;
   private static final Deque<Long> CLICK_TIMESTAMPS = new ArrayDeque<>();

   private CpsTracker() {
   }

   public static void recordClick() {
      CLICK_TIMESTAMPS.addLast(System.currentTimeMillis());
      prune(System.currentTimeMillis());
   }

   public static void tick(MinecraftClient client) {
      prune(System.currentTimeMillis());
   }

   public static String getClicksPerSecondText(MinecraftClient client) {
      prune(System.currentTimeMillis());
      return "CPS: " + formatDecimal(CLICK_TIMESTAMPS.size());
   }

   private static void prune(long now) {
      while (!CLICK_TIMESTAMPS.isEmpty() && now - CLICK_TIMESTAMPS.peekFirst() > 1000L) {
         CLICK_TIMESTAMPS.removeFirst();
      }
   }

   private static String formatDecimal(double value) {
      if (value >= 100.0) {
         return String.format(Locale.ROOT, "%.0f", value);
      } else {
         return value >= 10.0 ? String.format(Locale.ROOT, "%.1f", value) : String.format(Locale.ROOT, "%.2f", value);
      }
   }
}
