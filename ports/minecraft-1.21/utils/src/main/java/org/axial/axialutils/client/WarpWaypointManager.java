package org.axial.axialutils.client;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;




@Environment(EnvType.CLIENT)
public final class WarpWaypointManager {
   private static final long PENDING_WARP_TIMEOUT_MS = 8000L;
   private static final double WARP_CAPTURE_DISTANCE_SQUARED = 16.0;
   private static final String PRISON_DIMENSION_ID = "minecraft:prisons";
   private static final Pattern XYZ_PATTERN = Pattern.compile("(?i)\\b([xyz])\\s*[:=]\\s*(-?\\d+)\\b");
   private static final Pattern TUPLE_PATTERN = Pattern.compile("(?<!\\d)(-?\\d+)\\s*[, ]\\s*(-?\\d+)\\s*[, ]\\s*(-?\\d+)(?!\\d)");
   private static WarpWaypointManager.PendingWarp pendingWarp;

   private static String lastAppliedDimensionId = "";
   private static boolean lastShouldShow;
   private static ClientPlayNetworkHandler lastNetworkHandler;

   private WarpWaypointManager() {
   }

   public static void rememberWarpCommand(String command, MinecraftClient client) {
      String trimmed = command == null ? "" : command.trim();
      if (!trimmed.isEmpty()) {
         if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1).trim();
         }

         String warpName;
         if (!(warpName = extractWarpName(trimmed, trimmed.toLowerCase(Locale.ROOT))).isEmpty()) {
            if (client.player != null && client.world != null) {
               pendingWarp = new WarpWaypointManager.PendingWarp(
                  warpName, System.currentTimeMillis(), client.world.getRegistryKey(), client.player.getBlockPos()
               );
            } else {
               pendingWarp = new WarpWaypointManager.PendingWarp(warpName, System.currentTimeMillis(), null, null);
            }
         }
      }
   }

   public static List<WarpWaypointManager.WaypointRenderTarget> getRenderTargets(MinecraftClient client) {
      LinkedHashMap<String, WarpWaypointManager.WaypointRenderTarget> targets = new LinkedHashMap<>();
      if (client != null && client.world != null && client.player != null) {
         if (!isPrisonWorld(client)) {
            return new ArrayList<>();
         } else {
            String dimensionId = normalizeDimensionId(client.world.getRegistryKey().getValue().toString());

            for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.get().warpWaypoints) {
               if (shouldRenderEntry(entry, dimensionId)) {
                  addTarget(
                     targets,
                     new WarpWaypointManager.WaypointRenderTarget(
                        entry.warpName, new BlockPos(entry.x, entry.y, entry.z), colorForWarp(entry.warpName), false, false
                     )
                  );
               }
            }

            MiningHudDataTracker.MeteorLandingWaypoint meteor = MiningHudDataTracker.getMeteorLandingWaypoint();
            if (Boolean.TRUE.equals(AxialConfigManager.get().showMeteorLandingWaypoint) && meteor != null) {
               addTarget(targets, new WarpWaypointManager.WaypointRenderTarget("Meteor landing", meteor.pos(), -23222, true, false));
            }

            return new ArrayList<>(targets.values());
         }
      } else {
         return new ArrayList<>();
      }
   }

   public static void tick(MinecraftClient client) {
      if (client != null) {
         if (client.world != null && !isPrisonWorld(client)) {
            clearAllWaypoints(client);
         } else {
            ensureBuiltInWaypoints();
            captureWarpDataFromCurrentScreen(client);
            resolvePendingWarp(client);

         }
      }
   }

   private static void resolvePendingWarp(MinecraftClient client) {
      if (pendingWarp != null) {
         long now = System.currentTimeMillis();
         if (now - pendingWarp.createdAtMillis > 8000L) {
            pendingWarp = null;
         } else if (client.player != null && client.world != null) {
            BlockPos currentPos = client.player.getBlockPos();
            RegistryKey currentDimension = client.world.getRegistryKey();
            boolean changedDimension = pendingWarp.startDimension != null && pendingWarp.startDimension != currentDimension;
            boolean changedPosition = pendingWarp.startPos == null || pendingWarp.startPos.getSquaredDistance(currentPos) >= 16.0;
            if (changedDimension || changedPosition) {
               upsertWarpEntry(pendingWarp.warpName, currentDimension, currentPos);
               pendingWarp = null;

            }
         }
      }
   }

   private static void captureWarpDataFromCurrentScreen(MinecraftClient client) {
      if (client.world != null) {
         Screen screen = client.currentScreen;
         if (screen instanceof HandledScreen handledScreen && isSavedWarpScreen(screen.getTitle().getString())) {
            boolean changed = false;

            for (Slot slot : handledScreen.getScreenHandler().slots) {
               ItemStack stack = slot.getStack();
               WarpWaypointManager.ParsedWarpData parsed;
               if (stack != null && !stack.isEmpty() && (parsed = parseWarpStack(stack, client.world.getRegistryKey())) != null) {
                  changed |= upsertWarpEntry(parsed.warpName(), parsed.dimension(), parsed.pos());
               }
            }

            if (changed) {
               AxialConfigManager.save();

            }
         }
      }
   }

   private static boolean upsertWarpEntry(String warpName, RegistryKey<World> dimension, BlockPos pos) {
      AxialConfig config = AxialConfigManager.get();
      String normalizedName = normalizeWarpName(warpName);
      String dimensionId = normalizeDimensionId(dimension.getValue().toString());

      for (AxialConfig.WarpWaypointEntry entry : config.warpWaypoints) {
         if (normalizeWarpName(entry.warpName).equals(normalizedName) && dimensionId.equals(normalizeDimensionId(entry.dimensionId))) {
            boolean changed = !Objects.equals(entry.warpName, warpName)
               || !Objects.equals(normalizeDimensionId(entry.dimensionId), dimensionId)
               || entry.x != pos.getX()
               || entry.y != pos.getY()
               || entry.z != pos.getZ();
            entry.warpName = warpName;
            entry.dimensionId = dimensionId;
            entry.x = pos.getX();
            entry.y = pos.getY();
            entry.z = pos.getZ();
            if (entry.enabled == null) {
               entry.enabled = Boolean.TRUE;
            }

            return changed;
         }
      }

      AxialConfig.WarpWaypointEntry entryx = new AxialConfig.WarpWaypointEntry();
      entryx.warpName = warpName;
      entryx.dimensionId = dimensionId;
      entryx.x = pos.getX();
      entryx.y = pos.getY();
      entryx.z = pos.getZ();
      entryx.enabled = Boolean.TRUE;
      config.warpWaypoints.add(entryx);
      return true;
   }

   public static boolean ensureBuiltInWaypoints() {
      return false;
   }

   public static boolean ensureBuiltInWaypoints(AxialConfig config) {
      return false;
   }

   public static List<AxialConfig.WarpWaypointEntry> getBuiltInMineWaypoints() {
      return new ArrayList<>();
   }

   public static boolean setAllBuiltInMineWaypointsEnabled(boolean enabled) {
      return false;
   }

   public static boolean setBuiltInMineWaypointEnabled(String warpName, String dimensionId, boolean enabled) {
      return false;
   }

   public static boolean isBuiltInMineWaypointEnabled(String warpName, String dimensionId) {
      return false;
   }

   private static boolean shouldRenderEntry(AxialConfig.WarpWaypointEntry entry, String dimensionId) {
      return entry != null
         && (entry.enabled == null || Boolean.TRUE.equals(entry.enabled))
         && entry.warpName != null
         && entry.dimensionId != null
         && dimensionId.equals(normalizeDimensionId(entry.dimensionId));
   }

   private static boolean isWaypointEnabled(AxialConfig.WarpWaypointEntry entry) {
      return entry != null && (entry.enabled == null || Boolean.TRUE.equals(entry.enabled));
   }

   private static void addTarget(Map<String, WarpWaypointManager.WaypointRenderTarget> targets, WarpWaypointManager.WaypointRenderTarget target) {
      if (target != null) {
         String key = target.pos().getX() + ":" + target.pos().getY() + ":" + target.pos().getZ() + ":" + target.meteor();
         targets.putIfAbsent(key, target);
      }
   }

   private static Map<String, AxialConfig.WarpWaypointEntry> getEntriesForDimension(String dimensionId) {
      LinkedHashMap<String, AxialConfig.WarpWaypointEntry> result = new LinkedHashMap<>();

      for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.get().warpWaypoints) {
         if (shouldRenderEntry(entry, dimensionId)) {
            result.put(entryKey(entry.warpName, entry.dimensionId), entry);
         }
      }

      return result;
   }

   private static boolean hasDuplicateWarpName(String warpName) {
      int matches = 0;
      String normalized = normalizeWarpName(warpName);

      for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.get().warpWaypoints) {
         if ((entry.enabled == null || Boolean.TRUE.equals(entry.enabled)) && normalizeWarpName(entry.warpName).equals(normalized)) {
            if (++matches > 1) {
               return true;
            }
         }
      }

      return false;
   }

   private static String entryKey(String warpName, String dimensionId) {
      return normalizeWarpName(warpName) + "@" + dimensionId;
   }

   private static String normalizeWarpName(String warpName) {
      return warpName == null ? "" : warpName.trim().toLowerCase(Locale.ROOT);
   }

   private static String targetKey(WarpWaypointManager.WaypointRenderTarget target) {
      return normalizeWarpName(target.label())
         + "@"
         + target.pos().getX()
         + "@"
         + target.pos().getY()
         + "@"
         + target.pos().getZ()
         + "@"
         + target.color()
         + "@"
         + target.meteor()
         + "@"
         + target.mineWaypoint();
   }

   private static int colorForWarp(String warpName) {
      String normalized = normalizeWarpName(warpName);
      if (normalized.contains("coal")) {
         return -10855846;
      } else if (normalized.contains("iron")) {
         return -3618616;
      } else if (normalized.contains("lapis")) {
         return -13674282;
      } else if (normalized.contains("gold")) {
         return -733121;
      } else if (normalized.contains("redstone")) {
         return -1754827;
      } else if (normalized.contains("emerald")) {
         return -10360756;
      } else if (normalized.contains("diamond")) {
         return -8398337;
      } else {
         int hash = Math.abs(normalized.hashCode());
         int red = 64 + (hash & 127);
         int green = 96 + (hash >> 7 & 95);
         int blue = 128 + (hash >> 13 & 63);
         return red << 16 | green << 8 | blue;
      }
   }

   public static String shortDimensionName(String dimensionId) {
      if (dimensionId != null && !dimensionId.isBlank()) {
         int slashIndex = dimensionId.lastIndexOf(47);
         int separatorIndex = Math.max(slashIndex, dimensionId.lastIndexOf(58));
         return separatorIndex >= 0 ? dimensionId.substring(separatorIndex + 1) : dimensionId;
      } else {
         return "unknown";
      }
   }

   private static String formatWaypointLabel(String warpName, String dimensionId, boolean includeDimensionSuffix, boolean mineWaypoint) {
      String label = warpName == null ? "" : warpName.trim();
      String simplified;
      if (mineWaypoint && !(simplified = label.replaceFirst("(?i)\\s+mine$", "").trim()).isEmpty()) {
         label = simplified.toLowerCase(Locale.ROOT);
      }

      if (includeDimensionSuffix && dimensionId != null && !dimensionId.isBlank()) {
         label = label + " [" + shortDimensionName(dimensionId) + "]";
      }

      return label;
   }

   public static boolean isPrisonWorld(World world) {
      if (world == null) {
         return false;
      } else {
         String dimensionId = world.getRegistryKey().getValue().toString();
         return isPrisonDimensionId(dimensionId);
      }
   }

   public static boolean isPrisonWorld(MinecraftClient client) {
      return client == null ? false : client.world != null && isPrisonWorld(client.world);
   }

   static String normalizeDimensionId(String dimensionId) {
      if (dimensionId == null) {
         return "";
      } else {
         String trimmed = dimensionId.trim();
         if (trimmed.isEmpty()) {
            return "";
         } else {
            String lower = trimmed.toLowerCase(Locale.ROOT);
            String normalized = shortDimensionName(trimmed).toLowerCase(Locale.ROOT);
            return !normalized.equals("prisons") && !lower.contains("prison") ? trimmed : "minecraft:prisons";
         }
      }
   }

   private static boolean isPrisonDimensionId(String dimensionId) {
      if (dimensionId != null && !dimensionId.isBlank()) {
         String lower = dimensionId.toLowerCase(Locale.ROOT);
         String normalized = shortDimensionName(dimensionId).toLowerCase(Locale.ROOT);
         return normalized.equals("prisons") || lower.contains("prison");
      } else {
         return false;
      }
   }

   private static void clearAllWaypoints(MinecraftClient client) {
      pendingWarp = null;
   }

   private static boolean isSavedWarpScreen(String title) {
      String lower = title == null ? "" : title.toLowerCase(Locale.ROOT);
      return lower.contains("saved warp") || lower.contains("your warps") || lower.equals("warps") || lower.equals("warp");
   }

   private static String extractWarpName(String trimmed, String normalized) {
      if (normalized.startsWith("warp ")) {
         return trimmed.substring(5).trim();
      } else if (normalized.startsWith("mines tp ")) {
         return trimmed.substring(9).trim();
      } else if (normalized.startsWith("mines warp ")) {
         return trimmed.substring(11).trim();
      } else {
         return normalized.startsWith("prison mines tp ") ? trimmed.substring(16).trim() : "";
      }
   }

   private static WarpWaypointManager.ParsedWarpData parseWarpStack(ItemStack stack, RegistryKey<World> fallbackDimension) {
      String warpName = stack.getName().getString().trim();
      if (warpName.isEmpty()) {
         return null;
      } else {
         ArrayList<String> lines = new ArrayList<>();
         lines.add(warpName);
         LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
         if (lore != null) {
            for (Text line : lore.lines()) {
               lines.add(line.getString());
            }
         }

         Integer x = null;
         Integer y = null;
         Integer z = null;

         for (String line : lines) {
            Matcher xyzMatcher = XYZ_PATTERN.matcher(line);

            while (xyzMatcher.find()) {
               int value = parseInt(xyzMatcher.group(2));
               String var12 = xyzMatcher.group(1).toLowerCase(Locale.ROOT);
               switch (var12) {
                  case "x":
                     x = value;
                     break;
                  case "y":
                     y = value;
                     break;
                  case "z":
                     z = value;
               }
            }

            if (x != null && y != null && z != null) {
               break;
            }
         }

         if (x == null || y == null || z == null) {
            for (String line : lines) {
               Matcher tupleMatcher = TUPLE_PATTERN.matcher(line);
               if (tupleMatcher.find()) {
                  x = parseInt(tupleMatcher.group(1));
                  y = parseInt(tupleMatcher.group(2));
                  z = parseInt(tupleMatcher.group(3));
                  break;
               }
            }
         }

         if (x != null && y != null && z != null) {
            RegistryKey<World> dimension = parseDimension(lines).orElse(fallbackDimension);
            return new WarpWaypointManager.ParsedWarpData(warpName, dimension, new BlockPos(x, y, z));
         } else {
            return null;
         }
      }
   }

   private static Optional<RegistryKey<World>> parseDimension(List<String> lines) {
      for (String line : lines) {
         String lower = line.toLowerCase(Locale.ROOT);
         if (!lower.contains("minecraft:the_nether") && !lower.contains(" nether")) {
            if (!lower.contains("minecraft:the_end") && !lower.contains(" the end") && !lower.endsWith(" end")) {
               if (!lower.contains("minecraft:overworld") && !lower.contains("overworld")) {
                  continue;
               }

               return Optional.of(World.OVERWORLD);
            }

            return Optional.of(World.END);
         }

         return Optional.of(World.NETHER);
      }

      return Optional.empty();
   }

   private static int parseInt(String raw) {
      try {
         return Integer.parseInt(raw.trim());
      } catch (NumberFormatException var2) {
         return 0;
      }
   }

   private static UUID waypointIdForEntry(AxialConfig.WarpWaypointEntry entry, boolean includeDimensionSuffix, boolean mineWaypoint) {
      String label = formatWaypointLabel(entry.warpName, entry.dimensionId, includeDimensionSuffix, mineWaypoint);
      return stableWaypointId("entry:" + label + "@" + entry.x + "," + entry.y + "," + entry.z);
   }

   private static UUID waypointIdForTarget(WarpWaypointManager.WaypointRenderTarget target) {
      return stableWaypointId(
         "target:"
            + target.label()
            + "@"
            + target.pos().getX()
            + ","
            + target.pos().getY()
            + ","
            + target.pos().getZ()
            + "@"
            + target.color()
            + "@"
            + target.meteor()
            + "@"
            + target.mineWaypoint()
      );
   }

   private static UUID stableWaypointId(String key) {
      return UUID.nameUUIDFromBytes(("axialutils:" + key).getBytes(StandardCharsets.UTF_8));
   }

   @Environment(EnvType.CLIENT)
   private record ParsedWarpData(String warpName, RegistryKey<World> dimension, BlockPos pos) {
   }

   @Environment(EnvType.CLIENT)
   private record PendingWarp(String warpName, long createdAtMillis, RegistryKey<World> startDimension, BlockPos startPos) {
   }

   @Environment(EnvType.CLIENT)
   public record WaypointRenderTarget(String label, BlockPos pos, int color, boolean meteor, boolean mineWaypoint) {
   }
}
