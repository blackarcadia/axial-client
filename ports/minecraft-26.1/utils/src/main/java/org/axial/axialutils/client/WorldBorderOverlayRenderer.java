/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import org.axial.axialutils.client.AxialConfig;
import org.axial.axialutils.client.AxialConfigManager;

@Environment(value=EnvType.CLIENT)
public final class WorldBorderOverlayRenderer {
    private static final int OUTLINE_COLOR = -49088;
    private static final int FILL_COLOR = -855703552;
    private static final float OUTLINE_WIDTH = 1.5f;
    private static final double BORDER_THICKNESS = 0.015;
    private static final int VERTICAL_RADIUS = 40;
    private static final GizmoStyle BORDER_STYLE = GizmoStyle.strokeAndFill((int)-49088, (float)1.5f, (int)-855703552);

    private WorldBorderOverlayRenderer() {
    }

    public static void render(Minecraft client) {
        AxialConfig config = AxialConfigManager.get();
        if (!Boolean.TRUE.equals(config.showWorldBorderOverlay) || client == null || client.level == null || client.player == null) {
            return;
        }
        WorldBorderOverlayRenderer.drawWorldBorder(client);
    }

    private static void drawWorldBorder(Minecraft client) {
        int maxY;
        ClientLevel world = client.level;
        if (world == null) {
            return;
        }
        Vec3 cameraPos = new Vec3(client.player.getX(), client.player.getY(), client.player.getZ());
        int horizontalRadius = Math.max(16, (Integer)client.options.renderDistance().get() * 16);
        int minY = Math.max(world.getMinY(), Mth.floor((double)(cameraPos.y - 40.0)));
        if (minY > (maxY = Math.min(world.getMaxY(), Mth.floor((double)(cameraPos.y + 40.0))))) {
            return;
        }
        WorldBorder border = world.getWorldBorder();
        double west = border.getMinX();
        double east = border.getMaxX();
        double north = border.getMinZ();
        double south = border.getMaxZ();
        if (Math.abs(cameraPos.x - west) <= (double)horizontalRadius) {
            WorldBorderOverlayRenderer.drawBorderPlaneX(west, minY, maxY, Mth.floor((double)(cameraPos.z - (double)horizontalRadius)), Mth.floor((double)(cameraPos.z + (double)horizontalRadius)));
        }
        if (Math.abs(cameraPos.x - east) <= (double)horizontalRadius) {
            WorldBorderOverlayRenderer.drawBorderPlaneX(east, minY, maxY, Mth.floor((double)(cameraPos.z - (double)horizontalRadius)), Mth.floor((double)(cameraPos.z + (double)horizontalRadius)));
        }
        if (Math.abs(cameraPos.z - north) <= (double)horizontalRadius) {
            WorldBorderOverlayRenderer.drawBorderPlaneZ(north, minY, maxY, Mth.floor((double)(cameraPos.x - (double)horizontalRadius)), Mth.floor((double)(cameraPos.x + (double)horizontalRadius)));
        }
        if (Math.abs(cameraPos.z - south) <= (double)horizontalRadius) {
            WorldBorderOverlayRenderer.drawBorderPlaneZ(south, minY, maxY, Mth.floor((double)(cameraPos.x - (double)horizontalRadius)), Mth.floor((double)(cameraPos.x + (double)horizontalRadius)));
        }
    }

    private static void drawBorderPlaneX(double x, int minY, int maxY, int minZ, int maxZ) {
        Vec3 min = new Vec3(x - 0.015, (double)minY, (double)minZ);
        Vec3 max = new Vec3(x + 0.015, (double)maxY + 1.0, (double)maxZ + 1.0);
        Gizmos.rect((Vec3)min, (Vec3)max, (Direction)Direction.EAST, (GizmoStyle)BORDER_STYLE);
        Gizmos.rect((Vec3)min, (Vec3)max, (Direction)Direction.WEST, (GizmoStyle)BORDER_STYLE);
    }

    private static void drawBorderPlaneZ(double z, int minY, int maxY, int minX, int maxX) {
        Vec3 min = new Vec3((double)minX, (double)minY, z - 0.015);
        Vec3 max = new Vec3((double)maxX + 1.0, (double)maxY + 1.0, z + 0.015);
        Gizmos.rect((Vec3)min, (Vec3)max, (Direction)Direction.NORTH, (GizmoStyle)BORDER_STYLE);
        Gizmos.rect((Vec3)min, (Vec3)max, (Direction)Direction.SOUTH, (GizmoStyle)BORDER_STYLE);
    }
}

