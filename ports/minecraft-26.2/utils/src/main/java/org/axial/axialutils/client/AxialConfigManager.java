/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import org.axial.axialutils.client.AxialConfig;
import org.axial.axialutils.client.HudTitleDefaults;
import org.axial.axialutils.client.WarpWaypointManager;

@Environment(value=EnvType.CLIENT)
public final class AxialConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("axialutils.json");
    private static AxialConfig config = new AxialConfig();

    private AxialConfigManager() {
    }

    public static AxialConfig load() {
        if (!Files.exists(CONFIG_PATH, new LinkOption[0])) {
            AxialConfigManager.save();
            return config;
        }
        try (BufferedReader reader = Files.newBufferedReader(CONFIG_PATH);){
            AxialConfig loaded = (AxialConfig)GSON.fromJson((Reader)reader, AxialConfig.class);
            config = loaded == null ? new AxialConfig() : loaded;
        }
        catch (IOException ignored) {
            config = new AxialConfig();
        }
        if (AxialConfigManager.config.warpWaypoints == null) {
            AxialConfigManager.config.warpWaypoints = new ArrayList<AxialConfig.WarpWaypointEntry>();
        }
        if (AxialConfigManager.config.showMeteorLandingWaypoint == null) {
            AxialConfigManager.config.showMeteorLandingWaypoint = Boolean.TRUE;
        }
        AxialConfigManager.config.hudUnlocked = true;
        if (AxialConfigManager.config.showSatchelsHud == null) {
            AxialConfigManager.config.showSatchelsHud = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showFissureHighlights == null) {
            AxialConfigManager.config.showFissureHighlights = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showContrabandHighlights == null) {
            AxialConfigManager.config.showContrabandHighlights = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showScoreboard == null) {
            AxialConfigManager.config.showScoreboard = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showCps == null) {
            AxialConfigManager.config.showCps = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showInformationHudBox == null) {
            AxialConfigManager.config.showInformationHudBox = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showSatchelsHudBox == null) {
            AxialConfigManager.config.showSatchelsHudBox = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showCpsBox == null) {
            AxialConfigManager.config.showCpsBox = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showArmorHudBox == null) {
            AxialConfigManager.config.showArmorHudBox = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showScoreboardNumbers == null) {
            AxialConfigManager.config.showScoreboardNumbers = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showEntityRendering == null) {
            AxialConfigManager.config.showEntityRendering = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showPlayerShadows == null) {
            AxialConfigManager.config.showPlayerShadows = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showLiquidRendering == null) {
            AxialConfigManager.config.showLiquidRendering = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showWorldBorderOverlay == null) {
            AxialConfigManager.config.showWorldBorderOverlay = Boolean.TRUE;
        }
        if (AxialConfigManager.config.showArmorHud == null) {
            AxialConfigManager.config.showArmorHud = Boolean.TRUE;
        }
        AxialConfigManager.config.informationHudTitleText = HudTitleDefaults.valueOrDefault(AxialConfigManager.config.informationHudTitleText, "INFORMATION HUD");
        AxialConfigManager.config.satchelHudTitleText = HudTitleDefaults.valueOrDefault(AxialConfigManager.config.satchelHudTitleText, "SATCHEL HUD");
        AxialConfigManager.config.cpsHudTitleText = HudTitleDefaults.valueOrDefault(AxialConfigManager.config.cpsHudTitleText, "CPS HUD");
        AxialConfigManager.config.armorHudTitleText = HudTitleDefaults.valueOrDefault(AxialConfigManager.config.armorHudTitleText, "ARMOR HUD");
        if (AxialConfigManager.config.armorHudShowHelmet == null) {
            AxialConfigManager.config.armorHudShowHelmet = Boolean.TRUE;
        }
        if (AxialConfigManager.config.armorHudShowChestplate == null) {
            AxialConfigManager.config.armorHudShowChestplate = Boolean.TRUE;
        }
        if (AxialConfigManager.config.armorHudShowLeggings == null) {
            AxialConfigManager.config.armorHudShowLeggings = Boolean.TRUE;
        }
        if (AxialConfigManager.config.armorHudShowBoots == null) {
            AxialConfigManager.config.armorHudShowBoots = Boolean.TRUE;
        }
        if (AxialConfigManager.config.armorHudShowItemNames == null) {
            AxialConfigManager.config.armorHudShowItemNames = Boolean.TRUE;
        }
        if (AxialConfigManager.config.armorHudShowDurability == null) {
            AxialConfigManager.config.armorHudShowDurability = Boolean.TRUE;
        }
        if (AxialConfigManager.config.armorHudDurabilityPercent == null) {
            AxialConfigManager.config.armorHudDurabilityPercent = Boolean.TRUE;
        }
        if (AxialConfigManager.config.armorHudShowHeldItem == null) {
            AxialConfigManager.config.armorHudShowHeldItem = Boolean.TRUE;
        }
        if (AxialConfigManager.config.cpsHudColor == 0) {
            AxialConfigManager.config.cpsHudColor = -8595457;
        }
        if (AxialConfigManager.config.cpsHudTitleColor == 0) {
            AxialConfigManager.config.cpsHudTitleColor = -8595457;
        }
        if (AxialConfigManager.config.armorHudColor == 0) {
            AxialConfigManager.config.armorHudColor = -3086081;
        }
        if (AxialConfigManager.config.armorHudDurabilityColor == 0) {
            AxialConfigManager.config.armorHudDurabilityColor = -5786168;
        }
        if (AxialConfigManager.config.fissureHighlightColor == 0) {
            AxialConfigManager.config.fissureHighlightColor = -1996492726;
        }
        for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.config.warpWaypoints) {
            if (entry == null || entry.enabled != null) continue;
            entry.enabled = Boolean.TRUE;
        }
        AxialConfigManager.normalizeWarpWaypointData();
        WarpWaypointManager.ensureBuiltInWaypoints(config);
        return config;
    }

    public static AxialConfig get() {
        return config;
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent(), new FileAttribute[0]);
            try (BufferedWriter writer = Files.newBufferedWriter(CONFIG_PATH, new OpenOption[0]);){
                GSON.toJson(config, (Appendable)writer);
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static void normalizeWarpWaypointData() {
        if (AxialConfigManager.config.warpWaypoints == null || AxialConfigManager.config.warpWaypoints.isEmpty()) {
            return;
        }
        LinkedHashMap<String, AxialConfig.WarpWaypointEntry> deduped = new LinkedHashMap<String, AxialConfig.WarpWaypointEntry>();
        for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.config.warpWaypoints) {
            if (entry == null) continue;
            if (entry.warpName == null) {
                entry.warpName = "";
            }
            if (entry.dimensionId == null) {
                entry.dimensionId = "";
            }
            entry.dimensionId = WarpWaypointManager.shortDimensionName(entry.dimensionId).equalsIgnoreCase("prison") ? "minecraft:prison" : entry.dimensionId.trim();
            String key = entry.warpName.trim().toLowerCase() + "@" + entry.dimensionId.toLowerCase() + "@" + entry.x + "@" + entry.y + "@" + entry.z;
            deduped.putIfAbsent(key, entry);
        }
        if (deduped.size() != AxialConfigManager.config.warpWaypoints.size()) {
            AxialConfigManager.config.warpWaypoints = new ArrayList(deduped.values());
            AxialConfigManager.save();
        }
    }
}
