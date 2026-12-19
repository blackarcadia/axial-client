package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;

/** Finite border walls: adjacent faces meet at corners without crossing them. */
public final class WorldBorderOverlayGeometry {
    private static final GizmoStyle STYLE = GizmoStyle.strokeAndFill(0xFFFF4040, 1.5f, 0xCCFF0000);

    private WorldBorderOverlayGeometry() { }

    public static void render(Minecraft client) {
        if (client.level == null || client.player == null) return;
        Vec3 camera = client.gameRenderer.getMainCamera().position();
        double radius = Math.max(16, client.options.renderDistance().get() * 16);
        WorldBorder border = client.level.getWorldBorder();
        double west = border.getMinX(), east = border.getMaxX();
        double north = border.getMinZ(), south = border.getMaxZ();
        double minX = Math.max(west, camera.x - radius), maxX = Math.min(east, camera.x + radius);
        double minZ = Math.max(north, camera.z - radius), maxZ = Math.min(south, camera.z + radius);
        double bottom = client.level.getMinY(), top = client.level.getMaxY() + 1.0;
        if (minZ < maxZ) {
            if (Math.abs(camera.x - west) < radius) wallX(west, bottom, top, minZ, maxZ, camera.x);
            if (Math.abs(camera.x - east) < radius) wallX(east, bottom, top, minZ, maxZ, camera.x);
        }
        if (minX < maxX) {
            if (Math.abs(camera.z - north) < radius) wallZ(north, bottom, top, minX, maxX, camera.z);
            if (Math.abs(camera.z - south) < radius) wallZ(south, bottom, top, minX, maxX, camera.z);
        }
    }

    private static void wallX(double x, double bottom, double top, double minZ, double maxZ, double cameraX) {
        // One camera-facing surface avoids blending the same translucent wall twice.
        Gizmos.rect(new Vec3(x, bottom, minZ), new Vec3(x, top, maxZ),
                cameraX < x ? Direction.WEST : Direction.EAST, STYLE);
    }

    private static void wallZ(double z, double bottom, double top, double minX, double maxX, double cameraZ) {
        Gizmos.rect(new Vec3(minX, bottom, z), new Vec3(maxX, top, z),
                cameraZ < z ? Direction.NORTH : Direction.SOUTH, STYLE);
    }
}
