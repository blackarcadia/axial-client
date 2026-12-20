package org.axial.axialutils.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public final class AxialConfigManager {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("axialutils.json");
   private static AxialConfig config = new AxialConfig();

   private AxialConfigManager() {
   }

   public static AxialConfig load() {
      if (!Files.exists(CONFIG_PATH)) {
         save();
         return config;
      } else {
         try (BufferedReader reader = Files.newBufferedReader(CONFIG_PATH)) {
            AxialConfig loaded = (AxialConfig)GSON.fromJson(reader, AxialConfig.class);
            config = loaded == null ? new AxialConfig() : loaded;
         } catch (IOException var5) {
            config = new AxialConfig();
         }

         if (config.warpWaypoints == null) {
            config.warpWaypoints = new ArrayList<>();
         }

         if (config.showMeteorLandingWaypoint == null) {
            config.showMeteorLandingWaypoint = Boolean.TRUE;
         }

         config.hudUnlocked = true;
         if (config.showSatchelsHud == null) {
            config.showSatchelsHud = Boolean.TRUE;
         }

         if (config.showFissureHighlights == null) {
            config.showFissureHighlights = Boolean.TRUE;
         }

         if (config.showContrabandHighlights == null) {
            config.showContrabandHighlights = Boolean.TRUE;
         }

         if (config.showScoreboard == null) {
            config.showScoreboard = Boolean.TRUE;
         }

         if (config.showCps == null) {
            config.showCps = Boolean.TRUE;
         }

         if (config.showInformationHudBox == null) {
            config.showInformationHudBox = Boolean.TRUE;
         }

         if (config.showSatchelsHudBox == null) {
            config.showSatchelsHudBox = Boolean.TRUE;
         }

         if (config.showCpsBox == null) {
            config.showCpsBox = Boolean.TRUE;
         }

         if (config.showArmorHudBox == null) {
            config.showArmorHudBox = Boolean.TRUE;
         }

         if (config.showScoreboardNumbers == null) {
            config.showScoreboardNumbers = Boolean.TRUE;
         }

         if (config.showEntityRendering == null) {
            config.showEntityRendering = Boolean.TRUE;
         }

         if (config.showPlayerShadows == null) {
            config.showPlayerShadows = Boolean.TRUE;
         }

         if (config.showWorldBorderOverlay == null) {
            config.showWorldBorderOverlay = Boolean.TRUE;
         }

         if (config.showArmorHud == null) {
            config.showArmorHud = Boolean.TRUE;
         }

         if (config.titleOverlayScale <= 0.0F) {
            config.titleOverlayScale = 1.0F;
         }

         config.informationHudTitleText = HudTitleDefaults.valueOrDefault(config.informationHudTitleText, "INFORMATION HUD");
         config.satchelHudTitleText = HudTitleDefaults.valueOrDefault(config.satchelHudTitleText, "SATCHEL HUD");
         config.cpsHudTitleText = HudTitleDefaults.valueOrDefault(config.cpsHudTitleText, "CPS HUD");
         config.armorHudTitleText = HudTitleDefaults.valueOrDefault(config.armorHudTitleText, "ARMOR HUD");
         if (config.armorHudShowHelmet == null) {
            config.armorHudShowHelmet = Boolean.TRUE;
         }

         if (config.armorHudShowChestplate == null) {
            config.armorHudShowChestplate = Boolean.TRUE;
         }

         if (config.armorHudShowLeggings == null) {
            config.armorHudShowLeggings = Boolean.TRUE;
         }

         if (config.armorHudShowBoots == null) {
            config.armorHudShowBoots = Boolean.TRUE;
         }

         if (config.armorHudShowItemNames == null) {
            config.armorHudShowItemNames = Boolean.TRUE;
         }

         if (config.armorHudShowDurability == null) {
            config.armorHudShowDurability = Boolean.TRUE;
         }

         if (config.armorHudDurabilityPercent == null) {
            config.armorHudDurabilityPercent = Boolean.TRUE;
         }

         if (config.armorHudShowHeldItem == null) {
            config.armorHudShowHeldItem = Boolean.TRUE;
         }

         if (config.cpsHudColor == 0) {
            config.cpsHudColor = -8595457;
         }

         if (config.cpsHudTitleColor == 0) {
            config.cpsHudTitleColor = -8595457;
         }

         if (config.armorHudColor == 0) {
            config.armorHudColor = -3086081;
         }

         if (config.armorHudDurabilityColor == 0) {
            config.armorHudDurabilityColor = -5786168;
         }

         if (config.fissureHighlightColor == 0) {
            config.fissureHighlightColor = -1996492726;
         }

         for (AxialConfig.WarpWaypointEntry entry : config.warpWaypoints) {
            if (entry != null && entry.enabled == null) {
               entry.enabled = Boolean.TRUE;
            }
         }

         normalizeWarpWaypointData();
         return config;
      }
   }

   public static AxialConfig get() {
      return config;
   }

   public static void save() {
      try {
         Files.createDirectories(CONFIG_PATH.getParent());

         try (BufferedWriter writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(config, writer);
         }
      } catch (IOException var5) {
      }
   }

   private static void normalizeWarpWaypointData() {
      if (config.warpWaypoints != null && !config.warpWaypoints.isEmpty()) {
         LinkedHashMap<String, AxialConfig.WarpWaypointEntry> deduped = new LinkedHashMap<>();

         for (AxialConfig.WarpWaypointEntry entry : config.warpWaypoints) {
            if (entry != null) {
               if (entry.warpName == null) {
                  entry.warpName = "";
               }

               if (entry.dimensionId == null) {
                  entry.dimensionId = "";
               }

               entry.dimensionId = WarpWaypointManager.normalizeDimensionId(entry.dimensionId);
               String key = entry.warpName.trim().toLowerCase() + "@" + entry.dimensionId.toLowerCase() + "@" + entry.x + "@" + entry.y + "@" + entry.z;
               deduped.putIfAbsent(key, entry);
            }
         }

         if (deduped.size() != config.warpWaypoints.size()) {
            config.warpWaypoints = new ArrayList<>(deduped.values());
            save();
         }
      }
   }
}
