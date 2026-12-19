/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class AxialConfig {
    public boolean titleOverlayEnabled = true;
    public boolean titleOverlayCentered = true;
    public float titleOverlayScale = 1.0F;
    public boolean hudEnabled = true;
    public boolean hudUnlocked = true;
    public boolean showPickaxeChargePerMinute = true;
    public boolean showMiningXpPerMinute = true;
    public Boolean showCps = Boolean.TRUE;
    public Boolean showInformationHudBox = Boolean.TRUE;
    public Boolean showSatchelsHudBox = Boolean.TRUE;
    public Boolean showCpsBox = Boolean.TRUE;
    public Boolean showArmorHudBox = Boolean.TRUE;
    public Boolean showScoreboardNumbers = Boolean.TRUE;
    public Boolean showEntityRendering = Boolean.TRUE;
    public Boolean showPlayerShadows = Boolean.TRUE;
    public Boolean showLiquidRendering = Boolean.TRUE;
    public Boolean showWorldBorderOverlay = Boolean.TRUE;
    public Boolean showArmorHud = Boolean.TRUE;
    public Boolean armorHudShowHelmet = Boolean.TRUE;
    public Boolean armorHudShowChestplate = Boolean.TRUE;
    public Boolean armorHudShowLeggings = Boolean.TRUE;
    public Boolean armorHudShowBoots = Boolean.TRUE;
    public Boolean armorHudShowItemNames = Boolean.TRUE;
    public Boolean armorHudShowDurability = Boolean.TRUE;
    public Boolean armorHudDurabilityPercent = Boolean.TRUE;
    public Boolean armorHudShowHeldItem = Boolean.TRUE;
    public boolean fullBrightEnabled = false;
    public boolean smartMiningEnabled = false;
    public Boolean showSatchelsHud = Boolean.TRUE;
    public Boolean showFissureHighlights = Boolean.TRUE;
    public Boolean showContrabandHighlights = Boolean.TRUE;
    public Boolean showScoreboard = Boolean.TRUE;
    public Boolean showMeteorLandingWaypoint = Boolean.TRUE;
    public int informationHudTitleColor = -8761951;
    public String informationHudTitleText = "INFORMATION HUD";
    public int informationHudChargeColor = -2579713;
    public int informationHudXpColor = -7078;
    public int satchelHudTitleColor = -2037708;
    public String satchelHudTitleText = "SATCHEL HUD";
    public int satchelHudCountColor = -14490786;
    public int satchelHudEmptyColor = -5786168;
    public String cpsHudTitleText = "CPS HUD";
    public int cpsHudTitleColor = -8595457;
    public int cpsHudColor = -8595457;
    public String armorHudTitleText = "ARMOR HUD";
    public int armorHudColor = -3086081;
    public int armorHudDurabilityColor = -5786168;
    public int fissureHighlightColor = -1996492726;
    public int hudX = 10;
    public int hudY = 10;
    public int satchelsHudX = 10;
    public int satchelsHudY = 80;
    public int cpsHudX = 10;
    public int cpsHudY = 150;
    public int armorHudX = 10;
    public int armorHudY = 190;
    public List<WarpWaypointEntry> warpWaypoints = new ArrayList<WarpWaypointEntry>();

    @Environment(value=EnvType.CLIENT)
    public static final class WarpWaypointEntry {
        public String warpName = "";
        public String dimensionId = "";
        public int x;
        public int y;
        public int z;
        public Boolean enabled = Boolean.TRUE;
    }
}

