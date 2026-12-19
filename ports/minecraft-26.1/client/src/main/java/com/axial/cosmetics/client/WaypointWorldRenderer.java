package com.axial.cosmetics.client;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

/** Renders the persistent vertical marker used for player-created waypoints. */
public final class WaypointWorldRenderer {
    private static final double BEAM_HALF_WIDTH = 0.35;
    private static final float BEAM_OUTLINE_WIDTH = 1.0f;
    private static final int BEAM_ALPHA = 0x66;

    private WaypointWorldRenderer() { }

    public static void register() {
        // Gizmos are collected after entities. Registering earlier can leave the
        // marker behind terrain or omit it entirely, depending on the render path.
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> render());
    }

    private static void render() {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null || !WaypointConfig.enabled()) return;
        String dimension = client.level.dimension().identifier().toString();
        for (WaypointConfig.Entry waypoint : WaypointConfig.visibleFor(client)) {
            if (!dimension.equals(waypoint.dimension())) continue;
            BlockPos position = new BlockPos(waypoint.x(), waypoint.y(), waypoint.z());
            drawBeam(client.level, position, ChromaColor.resolve(waypoint.color()));
        }
    }

    private static void drawBeam(ClientLevel world, BlockPos position, int color) {
        int rgb = color & 0x00FFFFFF;
        GizmoStyle style = GizmoStyle.strokeAndFill(0x00FFFFFF, BEAM_OUTLINE_WIDTH, (BEAM_ALPHA << 24) | rgb);
        Vec3 min = new Vec3(position.getX() + 0.5 - BEAM_HALF_WIDTH, world.getMinY(), position.getZ() + 0.5 - BEAM_HALF_WIDTH);
        Vec3 max = new Vec3(position.getX() + 0.5 + BEAM_HALF_WIDTH, world.getMaxY() + 1.0, position.getZ() + 0.5 + BEAM_HALF_WIDTH);

        for (Direction direction : Direction.values()) {
            Gizmos.rect(min, max, direction, style);
        }
    }

}
