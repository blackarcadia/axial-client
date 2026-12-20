package org.axial.axialutils.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public final class InvasionZoneTracker {
   private static final int DIAMOND_COLOR = 9362431;
   private static final int GOLD_COLOR = 15913562;
   private static final int IRON_COLOR = 16777215;
   private static final int DIAMOND_ALPHA = 102;
   private static final int GOLD_ALPHA = 102;
   private static final int IRON_ALPHA = 102;
   private static final List<InvasionZoneTracker.InvasionZone> ZONES = List.of(
      new InvasionZoneTracker.InvasionZone("diamond", 9362431, 102, new Box(34.0, 109.0, 222.0, 324.0, 269.0, 575.0)),
      new InvasionZoneTracker.InvasionZone("gold", 15913562, 102, new Box(-1583.0, 113.0, -1165.0, -1223.0, 254.0, -915.0)),
      new InvasionZoneTracker.InvasionZone("iron", 16777215, 102, new Box(-1376.0, 93.0, -441.0, -1095.0, 237.0, -35.0))
   );

   private InvasionZoneTracker() {
   }

   public static void tick(MinecraftClient client) {
   }

   public static void onChatMessage(String message) {
   }

   public static void onOverlayMessage(String message) {
   }

   public static List<InvasionZoneTracker.InvasionZone> getZones() {
      return ZONES;
   }

   public static InvasionZoneTracker.InvasionZone getZoneAt(Vec3d position) {
      if (position == null) {
         return null;
      } else {
         for (InvasionZoneTracker.InvasionZone zone : ZONES) {
            if (zone.bounds().contains(position.x, position.y, position.z)) {
               return zone;
            }
         }

         return null;
      }
   }

   public static int getFogTintColor(Vec3d position) {
      InvasionZoneTracker.InvasionZone zone = getZoneAt(position);
      return zone == null ? 0 : zone.color();
   }

   @Environment(EnvType.CLIENT)
   public static final class InvasionZone {
      private final String tier;
      private final int color;
      private final int alpha;
      private final Box bounds;

      private InvasionZone(String tier, int color, int alpha, Box bounds) {
         this.tier = tier;
         this.color = color;
         this.alpha = alpha;
         this.bounds = bounds;
      }

      public String tier() {
         return this.tier;
      }

      public int color() {
         return this.color;
      }

      public int alpha() {
         return this.alpha;
      }

      public Box bounds() {
         return this.bounds;
      }
   }
}
