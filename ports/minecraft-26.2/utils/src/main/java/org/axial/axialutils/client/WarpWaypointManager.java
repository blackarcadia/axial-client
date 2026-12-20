/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import com.mojang.datafixers.util.Either;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.waypoints.ClientWaypointManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointStyleAssets;
import org.axial.axialutils.client.AxialConfig;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.MiningHudDataTracker;

@Environment(value=EnvType.CLIENT)
public final class WarpWaypointManager {
    private static final long PENDING_WARP_TIMEOUT_MS = 8000L;
    private static final double WARP_CAPTURE_DISTANCE_SQUARED = 16.0;
    private static final String PRISON_DIMENSION_ID = "minecraft:prison";
    private static final Constructor<?> STRING_POSITIONAL_WAYPOINT_CTOR = WarpWaypointManager.resolveConstructor();
    private static final Pattern XYZ_PATTERN = Pattern.compile("(?i)\\elementCodec([xyz])\\s*[:=]\\s*(-?\\d+)\\elementCodec");
    private static final Pattern TUPLE_PATTERN = Pattern.compile("(?<!\\d)(-?\\d+)\\s*[, ]\\s*(-?\\d+)\\s*[, ]\\s*(-?\\d+)(?!\\d)");
    private static final List<DefaultWarpWaypoint> DEFAULT_WARP_WAYPOINTS = List.of(new DefaultWarpWaypoint("Coal Mine", "minecraft:prison", 183, 227, 27), new DefaultWarpWaypoint("Iron Mine", "minecraft:prison", 671, 219, -177), new DefaultWarpWaypoint("Lapis Mine", "minecraft:prison", 300, 215, -306), new DefaultWarpWaypoint("Gold Mine", "minecraft:prison", -782, 213, -93), new DefaultWarpWaypoint("Redstone Mine", "minecraft:prison", 345, 219, 447), new DefaultWarpWaypoint("Emerald Mine", "minecraft:prison", -748, 223, 778), new DefaultWarpWaypoint("Diamond Mine", "minecraft:prison", -36, 220, -833));
    private static PendingWarp pendingWarp;
    private static final Map<String, TrackedWaypoint> trackedWaypoints;
    private static String lastAppliedDimensionId;
    private static boolean lastShouldShow;
    private static ClientPacketListener lastNetworkHandler;

    private WarpWaypointManager() {
    }

    public static void rememberWarpCommand(String command, Minecraft client) {
        String normalized;
        String warpName;
        String trimmed;
        String string = trimmed = command == null ? "" : command.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1).trim();
        }
        if ((warpName = WarpWaypointManager.extractWarpName(trimmed, normalized = trimmed.toLowerCase(Locale.ROOT))).isEmpty()) {
            return;
        }
        if (client.player == null || client.level == null) {
            pendingWarp = new PendingWarp(warpName, System.currentTimeMillis(), null, null);
            return;
        }
        pendingWarp = new PendingWarp(warpName, System.currentTimeMillis(), (ResourceKey<Level>)client.level.dimension(), client.player.blockPosition());
    }

    public static List<WaypointRenderTarget> getRenderTargets(Minecraft client) {
        LinkedHashMap<String, WaypointRenderTarget> targets = new LinkedHashMap<String, WaypointRenderTarget>();
        if (client == null || client.level == null || client.player == null) {
            return new ArrayList<WaypointRenderTarget>();
        }
        if (!WarpWaypointManager.isPrisonWorld((Level)client.level)) {
            return new ArrayList<WaypointRenderTarget>();
        }
        String dimensionId = WarpWaypointManager.normalizeDimensionId(client.level.dimension().identifier().toString());
        for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.get().warpWaypoints) {
            if (!WarpWaypointManager.isBuiltInMineWaypoint(entry) || !WarpWaypointManager.isWaypointEnabled(entry)) continue;
            WarpWaypointManager.addTarget(targets, new WaypointRenderTarget(entry.warpName, new BlockPos(entry.x, entry.y, entry.z), WarpWaypointManager.colorForWarp(entry.warpName), false, true));
        }
        for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.get().warpWaypoints) {
            if (!WarpWaypointManager.shouldRenderEntry(entry, dimensionId) || WarpWaypointManager.isBuiltInMineWaypoint(entry)) continue;
            WarpWaypointManager.addTarget(targets, new WaypointRenderTarget(entry.warpName, new BlockPos(entry.x, entry.y, entry.z), WarpWaypointManager.colorForWarp(entry.warpName), false, false));
        }
        MiningHudDataTracker.MeteorLandingWaypoint meteor = MiningHudDataTracker.getMeteorLandingWaypoint();
        if (Boolean.TRUE.equals(AxialConfigManager.get().showMeteorLandingWaypoint) && meteor != null) {
            WarpWaypointManager.addTarget(targets, new WaypointRenderTarget("Meteor landing", meteor.pos(), -23222, true, false));
        }
        return new ArrayList<WaypointRenderTarget>(targets.values());
    }

    public static void tick(Minecraft client) {
        if (client == null) {
            return;
        }
        if (client.level != null && !WarpWaypointManager.isPrisonWorld((Level)client.level)) {
            WarpWaypointManager.clearAllWaypoints(client);
            return;
        }
        WarpWaypointManager.ensureBuiltInWaypoints();
        WarpWaypointManager.captureWarpDataFromCurrentScreen(client);
        WarpWaypointManager.resolvePendingWarp(client);
        WarpWaypointManager.refreshVisibleWaypoints(client);
    }

    public static void refreshVisibleWaypoints(Minecraft client) {
        boolean changed;
        if (client == null) {
            return;
        }
        ClientPacketListener networkHandler = client.getConnection();
        if (networkHandler == null || client.level == null || !WarpWaypointManager.isPrisonWorld((Level)client.level) || !WarpWaypointManager.shouldShowWaypoints(client)) {
            if (networkHandler != null) {
                WarpWaypointManager.clearTrackedWaypoints(networkHandler.getWaypointManager());
            }
            trackedWaypoints.clear();
            lastAppliedDimensionId = "";
            lastShouldShow = false;
            lastNetworkHandler = networkHandler;
            return;
        }
        String dimensionId = WarpWaypointManager.normalizeDimensionId(client.level.dimension().identifier().toString());
        List<WaypointRenderTarget> targets = WarpWaypointManager.getRenderTargets(client);
        LinkedHashMap<String, TrackedWaypoint> desiredWaypoints = new LinkedHashMap<String, TrackedWaypoint>();
        for (WaypointRenderTarget target : targets) {
            TrackedWaypoint waypoint = WarpWaypointManager.createWaypoint(target);
            if (waypoint == null) continue;
            desiredWaypoints.put(WarpWaypointManager.targetKey(target), waypoint);
        }
        boolean bl = changed = networkHandler != lastNetworkHandler || !dimensionId.equals(lastAppliedDimensionId) || !lastShouldShow || trackedWaypoints.size() != desiredWaypoints.size() || !trackedWaypoints.keySet().equals(desiredWaypoints.keySet());
        if (!changed) {
            return;
        }
        WarpWaypointManager.clearTrackedWaypoints(networkHandler.getWaypointManager());
        for (Map.Entry entry : desiredWaypoints.entrySet()) {
            networkHandler.getWaypointManager().trackWaypoint((TrackedWaypoint)entry.getValue());
            trackedWaypoints.put((String)entry.getKey(), (TrackedWaypoint)entry.getValue());
        }
        lastAppliedDimensionId = dimensionId;
        lastShouldShow = true;
        lastNetworkHandler = networkHandler;
    }

    private static void resolvePendingWarp(Minecraft client) {
        boolean changedPosition;
        if (pendingWarp == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - WarpWaypointManager.pendingWarp.createdAtMillis > 8000L) {
            pendingWarp = null;
            return;
        }
        if (client.player == null || client.level == null) {
            return;
        }
        BlockPos currentPos = client.player.blockPosition();
        ResourceKey currentDimension = client.level.dimension();
        boolean changedDimension = WarpWaypointManager.pendingWarp.startDimension != null && WarpWaypointManager.pendingWarp.startDimension != currentDimension;
        boolean bl = changedPosition = WarpWaypointManager.pendingWarp.startPos == null || WarpWaypointManager.pendingWarp.startPos.distSqr(currentPos) >= 16.0;
        if (!changedDimension && !changedPosition) {
            return;
        }
        WarpWaypointManager.upsertWarpEntry(WarpWaypointManager.pendingWarp.warpName, (ResourceKey<Level>)currentDimension, currentPos);
        pendingWarp = null;
        WarpWaypointManager.refreshVisibleWaypoints(client);
    }

    private static void captureWarpDataFromCurrentScreen(Minecraft client) {
        AbstractContainerScreen handledScreen;
        block7: {
            block6: {
                if (client.level == null) {
                    return;
                }
                Screen screen = client.gui.screen();
                if (!(screen instanceof AbstractContainerScreen)) break block6;
                handledScreen = (AbstractContainerScreen)screen;
                if (WarpWaypointManager.isSavedWarpScreen(screen.getTitle().getString())) break block7;
            }
            return;
        }
        boolean changed = false;
        for (Slot slot : handledScreen.getMenu().slots) {
            ParsedWarpData parsed;
            ItemStack stack = slot.getItem();
            if (stack == null || stack.isEmpty() || (parsed = WarpWaypointManager.parseWarpStack(stack, (ResourceKey<Level>)client.level.dimension())) == null) continue;
            changed |= WarpWaypointManager.upsertWarpEntry(parsed.warpName(), parsed.dimension(), parsed.pos());
        }
        if (changed) {
            AxialConfigManager.save();
            WarpWaypointManager.refreshVisibleWaypoints(client);
        }
    }

    private static boolean upsertWarpEntry(String warpName, ResourceKey<Level> dimension, BlockPos pos) {
        AxialConfig config = AxialConfigManager.get();
        String normalizedName = WarpWaypointManager.normalizeWarpName(warpName);
        String dimensionId = WarpWaypointManager.normalizeDimensionId(dimension.identifier().toString());
        for (AxialConfig.WarpWaypointEntry entry : config.warpWaypoints) {
            if (!WarpWaypointManager.normalizeWarpName(entry.warpName).equals(normalizedName) || !dimensionId.equals(WarpWaypointManager.normalizeDimensionId(entry.dimensionId))) continue;
            boolean changed = !Objects.equals(entry.warpName, warpName) || !Objects.equals(WarpWaypointManager.normalizeDimensionId(entry.dimensionId), dimensionId) || entry.x != pos.getX() || entry.y != pos.getY() || entry.z != pos.getZ();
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
        AxialConfig.WarpWaypointEntry entry = new AxialConfig.WarpWaypointEntry();
        entry.warpName = warpName;
        entry.dimensionId = dimensionId;
        entry.x = pos.getX();
        entry.y = pos.getY();
        entry.z = pos.getZ();
        entry.enabled = Boolean.TRUE;
        config.warpWaypoints.add(entry);
        return true;
    }

    private static boolean shouldShowWaypoints(Minecraft client) {
        return client.level != null && WarpWaypointManager.isPrisonWorld((Level)client.level) && STRING_POSITIONAL_WAYPOINT_CTOR != null;
    }

    public static boolean ensureBuiltInWaypoints() {
        return WarpWaypointManager.ensureBuiltInWaypoints(AxialConfigManager.get());
    }

    public static boolean ensureBuiltInWaypoints(AxialConfig config) {
        if (config == null) {
            return false;
        }
        boolean changed = false;
        for (DefaultWarpWaypoint waypoint : DEFAULT_WARP_WAYPOINTS) {
            changed |= WarpWaypointManager.upsertDefaultWaypoint(config, waypoint);
        }
        if (changed) {
            AxialConfigManager.save();
        }
        return changed;
    }

    public static List<AxialConfig.WarpWaypointEntry> getBuiltInMineWaypoints() {
        ArrayList<AxialConfig.WarpWaypointEntry> entries = new ArrayList<AxialConfig.WarpWaypointEntry>();
        AxialConfig config = AxialConfigManager.get();
        for (DefaultWarpWaypoint waypoint : DEFAULT_WARP_WAYPOINTS) {
            AxialConfig.WarpWaypointEntry entry = WarpWaypointManager.findWaypointEntry(config, waypoint.warpName, waypoint.dimensionId);
            if (entry == null) continue;
            entries.add(entry);
        }
        return entries;
    }

    public static boolean setAllBuiltInMineWaypointsEnabled(boolean enabled) {
        AxialConfig config = AxialConfigManager.get();
        boolean changed = false;
        for (DefaultWarpWaypoint waypoint : DEFAULT_WARP_WAYPOINTS) {
            AxialConfig.WarpWaypointEntry entry = WarpWaypointManager.findWaypointEntry(config, waypoint.warpName, waypoint.dimensionId);
            if (entry == null || Boolean.valueOf(enabled).equals(entry.enabled)) continue;
            entry.enabled = enabled;
            changed = true;
        }
        if (changed) {
            AxialConfigManager.save();
        }
        return changed;
    }

    private static AxialConfig.WarpWaypointEntry findWaypointEntry(AxialConfig config, String warpName, String dimensionId) {
        if (config == null || config.warpWaypoints == null) {
            return null;
        }
        String normalizedName = WarpWaypointManager.normalizeWarpName(warpName);
        String normalizedDimension = WarpWaypointManager.normalizeDimensionId(dimensionId);
        for (AxialConfig.WarpWaypointEntry entry : config.warpWaypoints) {
            if (entry == null || !WarpWaypointManager.normalizeWarpName(entry.warpName).equals(normalizedName) || !normalizedDimension.equals(WarpWaypointManager.normalizeDimensionId(entry.dimensionId))) continue;
            return entry;
        }
        return null;
    }

    private static boolean upsertDefaultWaypoint(AxialConfig config, DefaultWarpWaypoint waypoint) {
        for (AxialConfig.WarpWaypointEntry entry : config.warpWaypoints) {
            if (entry == null || !WarpWaypointManager.normalizeWarpName(entry.warpName).equals(WarpWaypointManager.normalizeWarpName(waypoint.warpName)) || !waypoint.dimensionId.equals(entry.dimensionId)) continue;
            boolean changed = false;
            if (entry.x != waypoint.x || entry.y != waypoint.y || entry.z != waypoint.z) {
                entry.x = waypoint.x;
                entry.y = waypoint.y;
                entry.z = waypoint.z;
                changed = true;
            }
            if (entry.enabled == null) {
                entry.enabled = Boolean.TRUE;
                changed = true;
            }
            if (entry.warpName == null || entry.warpName.isBlank()) {
                entry.warpName = waypoint.warpName;
                changed = true;
            }
            return changed;
        }
        AxialConfig.WarpWaypointEntry entry = new AxialConfig.WarpWaypointEntry();
        entry.warpName = waypoint.warpName;
        entry.dimensionId = waypoint.dimensionId;
        entry.x = waypoint.x;
        entry.y = waypoint.y;
        entry.z = waypoint.z;
        entry.enabled = Boolean.TRUE;
        config.warpWaypoints.add(entry);
        return true;
    }

    private static boolean shouldRenderEntry(AxialConfig.WarpWaypointEntry entry, String dimensionId) {
        return entry != null && (entry.enabled == null || Boolean.TRUE.equals(entry.enabled)) && entry.warpName != null && entry.dimensionId != null && dimensionId.equals(WarpWaypointManager.normalizeDimensionId(entry.dimensionId));
    }

    private static boolean isWaypointEnabled(AxialConfig.WarpWaypointEntry entry) {
        return entry != null && (entry.enabled == null || Boolean.TRUE.equals(entry.enabled));
    }

    private static void addTarget(Map<String, WaypointRenderTarget> targets, WaypointRenderTarget target) {
        if (target == null) {
            return;
        }
        String key = target.pos().getX() + ":" + target.pos().getY() + ":" + target.pos().getZ() + ":" + target.meteor();
        targets.putIfAbsent(key, target);
    }

    private static boolean isBuiltInMineWaypoint(AxialConfig.WarpWaypointEntry entry) {
        if (entry == null || entry.dimensionId == null || !PRISON_DIMENSION_ID.equals(WarpWaypointManager.normalizeDimensionId(entry.dimensionId))) {
            return false;
        }
        for (DefaultWarpWaypoint waypoint : DEFAULT_WARP_WAYPOINTS) {
            if (!waypoint.dimensionId.equals(entry.dimensionId) || waypoint.x != entry.x || waypoint.y != entry.y || waypoint.z != entry.z) continue;
            return true;
        }
        return false;
    }

    private static Map<String, AxialConfig.WarpWaypointEntry> getEntriesForDimension(String dimensionId) {
        LinkedHashMap<String, AxialConfig.WarpWaypointEntry> result = new LinkedHashMap<String, AxialConfig.WarpWaypointEntry>();
        for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.get().warpWaypoints) {
            if (!WarpWaypointManager.shouldRenderEntry(entry, dimensionId)) continue;
            result.put(WarpWaypointManager.entryKey(entry.warpName, entry.dimensionId), entry);
        }
        return result;
    }

    private static boolean hasDuplicateWarpName(String warpName) {
        int matches = 0;
        String normalized = WarpWaypointManager.normalizeWarpName(warpName);
        for (AxialConfig.WarpWaypointEntry entry : AxialConfigManager.get().warpWaypoints) {
            if (entry.enabled != null && !Boolean.TRUE.equals(entry.enabled) || !WarpWaypointManager.normalizeWarpName(entry.warpName).equals(normalized) || ++matches <= 1) continue;
            return true;
        }
        return false;
    }

    private static String entryKey(String warpName, String dimensionId) {
        return WarpWaypointManager.normalizeWarpName(warpName) + "@" + dimensionId;
    }

    private static String normalizeWarpName(String warpName) {
        return warpName == null ? "" : warpName.trim().toLowerCase(Locale.ROOT);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static TrackedWaypoint createWaypoint(AxialConfig.WarpWaypointEntry entry, boolean includeDimensionSuffix, boolean mineWaypoint) {
        if (STRING_POSITIONAL_WAYPOINT_CTOR == null) {
            return null;
        }
        Waypoint.Icon config = new Waypoint.Icon();
        config.style = WaypointStyleAssets.DEFAULT;
        config.color = Optional.of(WarpWaypointManager.colorForWarp(entry.warpName));
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        buffer.writeVarInt(entry.x);
        buffer.writeVarInt(entry.y);
        buffer.writeVarInt(entry.z);
        String label = WarpWaypointManager.formatWaypointLabel(entry.warpName, entry.dimensionId, includeDimensionSuffix, mineWaypoint);
        try {
            TrackedWaypoint class_112002 = (TrackedWaypoint)STRING_POSITIONAL_WAYPOINT_CTOR.newInstance(Either.right(label), config, buffer);
            return class_112002;
        }
        catch (ReflectiveOperationException ignored) {
            TrackedWaypoint class_112003 = null;
            return class_112003;
        }
        finally {
            buffer.release();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static TrackedWaypoint createWaypoint(WaypointRenderTarget target) {
        if (STRING_POSITIONAL_WAYPOINT_CTOR == null) {
            return null;
        }
        Waypoint.Icon config = new Waypoint.Icon();
        config.style = WaypointStyleAssets.DEFAULT;
        config.color = Optional.of(target.color());
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        buffer.writeVarInt(target.pos().getX());
        buffer.writeVarInt(target.pos().getY());
        buffer.writeVarInt(target.pos().getZ());
        try {
            TrackedWaypoint class_112002 = (TrackedWaypoint)STRING_POSITIONAL_WAYPOINT_CTOR.newInstance(Either.right(target.label()), config, buffer);
            return class_112002;
        }
        catch (ReflectiveOperationException ignored) {
            TrackedWaypoint class_112003 = null;
            return class_112003;
        }
        finally {
            buffer.release();
        }
    }

    private static void clearTrackedWaypoints(ClientWaypointManager waypointHandler) {
        for (TrackedWaypoint waypoint : trackedWaypoints.values()) {
            waypointHandler.untrackWaypoint(waypoint);
        }
        trackedWaypoints.clear();
    }

    private static String targetKey(WaypointRenderTarget target) {
        return WarpWaypointManager.normalizeWarpName(target.label()) + "@" + target.pos().getX() + "@" + target.pos().getY() + "@" + target.pos().getZ() + "@" + target.color() + "@" + target.meteor() + "@" + target.mineWaypoint();
    }

    private static int colorForWarp(String warpName) {
        String normalized = WarpWaypointManager.normalizeWarpName(warpName);
        if (normalized.contains("coal")) {
            return -10855846;
        }
        if (normalized.contains("iron")) {
            return -3618616;
        }
        if (normalized.contains("lapis")) {
            return -13674282;
        }
        if (normalized.contains("gold")) {
            return -733121;
        }
        if (normalized.contains("redstone")) {
            return -1754827;
        }
        if (normalized.contains("emerald")) {
            return -10360756;
        }
        if (normalized.contains("diamond")) {
            return -8398337;
        }
        int hash = Math.abs(normalized.hashCode());
        int red = 64 + (hash & 0x7F);
        int green = 96 + (hash >> 7 & 0x5F);
        int blue = 128 + (hash >> 13 & 0x3F);
        return red << 16 | green << 8 | blue;
    }

    public static String shortDimensionName(String dimensionId) {
        int colonIndex;
        if (dimensionId == null || dimensionId.isBlank()) {
            return "unknown";
        }
        int slashIndex = dimensionId.lastIndexOf(47);
        int separatorIndex = Math.max(slashIndex, colonIndex = dimensionId.lastIndexOf(58));
        return separatorIndex >= 0 ? dimensionId.substring(separatorIndex + 1) : dimensionId;
    }

    private static String formatWaypointLabel(String warpName, String dimensionId, boolean includeDimensionSuffix, boolean mineWaypoint) {
        String simplified;
        String label = warpName == null ? "" : warpName.trim();
        if (mineWaypoint && !(simplified = ((String)label).replaceFirst("(?i)\\s+mine$", "").trim()).isEmpty()) {
            label = simplified.toLowerCase(Locale.ROOT);
        }
        if (includeDimensionSuffix && dimensionId != null && !dimensionId.isBlank()) {
            label = label + " [" + WarpWaypointManager.shortDimensionName(dimensionId) + "]";
        }
        return label;
    }

    public static boolean isPrisonWorld(Level world) {
        if (world == null) {
            return false;
        }
        String dimensionId = world.dimension().identifier().toString();
        String normalized = WarpWaypointManager.shortDimensionName(dimensionId).toLowerCase(Locale.ROOT);
        return "prison".equals(normalized);
    }

    private static String normalizeDimensionId(String dimensionId) {
        if (dimensionId == null) {
            return "";
        }
        String trimmed = dimensionId.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String normalized = WarpWaypointManager.shortDimensionName(trimmed).toLowerCase(Locale.ROOT);
        if ("prison".equals(normalized)) {
            return PRISON_DIMENSION_ID;
        }
        return trimmed;
    }

    private static void clearAllWaypoints(Minecraft client) {
        ClientPacketListener networkHandler = client.getConnection();
        if (networkHandler != null) {
            WarpWaypointManager.clearTrackedWaypoints(networkHandler.getWaypointManager());
        }
        pendingWarp = null;
        trackedWaypoints.clear();
    }

    private static Constructor<?> resolveConstructor() {
        try {
            Class<?> positionalClass = Class.forName("net.minecraft.world.waypoint.TrackedWaypoint$Positional");
            Constructor<?> constructor = positionalClass.getDeclaredConstructor(Either.class, Waypoint.Icon.class, FriendlyByteBuf.class);
            constructor.setAccessible(true);
            return constructor;
        }
        catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static boolean isSavedWarpScreen(String title) {
        String lower = title == null ? "" : title.toLowerCase(Locale.ROOT);
        return lower.contains("saved warp") || lower.contains("your warps") || lower.equals("warps") || lower.equals("warp");
    }

    private static String extractWarpName(String trimmed, String normalized) {
        if (normalized.startsWith("warp ")) {
            return trimmed.substring(5).trim();
        }
        if (normalized.startsWith("mines tp ")) {
            return trimmed.substring(9).trim();
        }
        if (normalized.startsWith("mines warp ")) {
            return trimmed.substring(11).trim();
        }
        if (normalized.startsWith("prison mines tp ")) {
            return trimmed.substring(16).trim();
        }
        return "";
    }

    private static ParsedWarpData parseWarpStack(ItemStack stack, ResourceKey<Level> fallbackDimension) {
        String warpName = stack.getHoverName().getString().trim();
        if (warpName.isEmpty()) {
            return null;
        }
        ArrayList<String> lines = new ArrayList<String>();
        lines.add(warpName);
        ItemLore lore = (ItemLore)stack.getComponents().get(DataComponents.LORE);
        if (lore != null) {
            for (Component line : lore.lines()) {
                lines.add(line.getString());
            }
        }
        Integer x = null;
        Integer y = null;
        Integer z = null;
        for (String line : lines) {
            Matcher xyzMatcher = XYZ_PATTERN.matcher(line);
            while (xyzMatcher.find()) {
                int value = WarpWaypointManager.parseInt(xyzMatcher.group(2));
                switch (xyzMatcher.group(1).toLowerCase(Locale.ROOT)) {
                    case "x": {
                        x = value;
                        break;
                    }
                    case "y": {
                        y = value;
                        break;
                    }
                    case "z": {
                        z = value;
                        break;
                    }
                }
            }
            if (x == null || y == null || z == null) continue;
            break;
        }
        if (x == null || y == null || z == null) {
            for (String line : lines) {
                Matcher tupleMatcher = TUPLE_PATTERN.matcher(line);
                if (!tupleMatcher.find()) continue;
                x = WarpWaypointManager.parseInt(tupleMatcher.group(1));
                y = WarpWaypointManager.parseInt(tupleMatcher.group(2));
                z = WarpWaypointManager.parseInt(tupleMatcher.group(3));
                break;
            }
        }
        if (x == null || y == null || z == null) {
            return null;
        }
        ResourceKey<Level> dimension = WarpWaypointManager.parseDimension(lines).orElse(fallbackDimension);
        return new ParsedWarpData(warpName, dimension, new BlockPos(x.intValue(), y.intValue(), z.intValue()));
    }

    private static Optional<ResourceKey<Level>> parseDimension(List<String> lines) {
        for (String line : lines) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("minecraft:the_nether") || lower.contains(" nether")) {
                return Optional.of(Level.NETHER);
            }
            if (lower.contains("minecraft:the_end") || lower.contains(" the end") || lower.endsWith(" end")) {
                return Optional.of(Level.END);
            }
            if (!lower.contains("minecraft:overworld") && !lower.contains("overworld")) continue;
            return Optional.of(Level.OVERWORLD);
        }
        return Optional.empty();
    }

    private static int parseInt(String raw) {
        try {
            return Integer.parseInt(raw.trim());
        }
        catch (NumberFormatException ignored) {
            return 0;
        }
    }

    static {
        trackedWaypoints = new LinkedHashMap<String, TrackedWaypoint>();
        lastAppliedDimensionId = "";
    }

    @Environment(value=EnvType.CLIENT)
    private record PendingWarp(String warpName, long createdAtMillis, ResourceKey<Level> startDimension, BlockPos startPos) {
    }

    @Environment(value=EnvType.CLIENT)
    public record WaypointRenderTarget(String label, BlockPos pos, int color, boolean meteor, boolean mineWaypoint) {
    }

    @Environment(value=EnvType.CLIENT)
    private record ParsedWarpData(String warpName, ResourceKey<Level> dimension, BlockPos pos) {
    }

    @Environment(value=EnvType.CLIENT)
    private record DefaultWarpWaypoint(String warpName, String dimensionId, int x, int y, int z) {
    }
}
