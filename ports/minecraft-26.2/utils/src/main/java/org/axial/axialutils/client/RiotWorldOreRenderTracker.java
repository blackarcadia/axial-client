/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(value=EnvType.CLIENT)
public final class RiotWorldOreRenderTracker {
    private static final int WHITE_OVERLAY_COLOR = -1;
    private static final float WHITE_OVERLAY_WIDTH = 1.0f;
    private static final GizmoStyle WHITE_OVERLAY_STYLE = GizmoStyle.strokeAndFill((int)-1, (float)1.0f, (int)-1);
    private static final double OVERLAY_EXPANSION = 0.01;
    private static final Set<BlockPos> ORE_POSITIONS = new LinkedHashSet<BlockPos>();
    private static Object cachedWorld;

    private RiotWorldOreRenderTracker() {
    }

    public static void syncWorld(Minecraft client) {
        RiotWorldOreRenderTracker.syncWorld(client == null ? null : client.level);
    }

    public static void syncWorld(Object world) {
        if (world == cachedWorld) {
            return;
        }
        cachedWorld = world;
        ORE_POSITIONS.clear();
    }

    public static void captureBlock(Object world, BlockPos pos, BlockState state) {
        if (world == null || pos == null || state == null || !RiotWorldOreRenderTracker.isRiotWorld() || !RiotWorldOreRenderTracker.isOreBlock(state)) {
            return;
        }
        RiotWorldOreRenderTracker.syncWorld(world);
        ORE_POSITIONS.add(pos.immutable());
    }

    public static void render(Minecraft client) {
        if (client == null || client.level == null || client.player == null || !RiotWorldOreRenderTracker.isRiotWorld()) {
            return;
        }
        RiotWorldOreRenderTracker.syncWorld(client);
        for (BlockPos pos : ORE_POSITIONS) {
            RiotWorldOreRenderTracker.drawOpaqueWhiteFaces(client, pos);
        }
    }

    private static void drawOpaqueWhiteFaces(Minecraft client, BlockPos pos) {
        if (client == null || client.level == null) {
            return;
        }
        Vec3 min = new Vec3((double)pos.getX() - 0.01, (double)pos.getY() - 0.01, (double)pos.getZ() - 0.01);
        Vec3 max = min.add(1.02, 1.02, 1.02);
        for (Direction direction : Direction.values()) {
            if (!client.level.getBlockState(pos.relative(direction)).isAir()) continue;
            Gizmos.rect((Vec3)min, (Vec3)max, (Direction)direction, (GizmoStyle)WHITE_OVERLAY_STYLE);
        }
    }

    private static boolean isRiotWorld() {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.level == null) {
            return false;
        }
        ServerData serverEntry;
        String dimensionId = client.level.dimension().identifier().toString().toLowerCase(Locale.ROOT);
        if (dimensionId.contains("riotworld")) {
            return true;
        }
        ServerData class_6422 = serverEntry = client.getCurrentServer();
        if (serverEntry == null) {
            return false;
        }
        return RiotWorldOreRenderTracker.containsRiotWorld(serverEntry.ip) || RiotWorldOreRenderTracker.containsRiotWorld(serverEntry.name);
    }

    private static boolean isOreBlock(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String path = id.getPath().toLowerCase(Locale.ROOT);
        return path.contains("_ore") || path.equals("ancient_debris");
    }

    private static boolean containsRiotWorld(String value) {
        return value != null && value.toLowerCase(Locale.ROOT).contains("riotworld");
    }
}
