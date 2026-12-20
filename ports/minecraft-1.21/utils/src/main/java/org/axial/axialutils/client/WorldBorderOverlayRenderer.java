package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import com.axial.compat.DrawStyle;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.border.WorldBorder;
import com.axial.compat.GizmoDrawing;

@Environment(EnvType.CLIENT)
public final class WorldBorderOverlayRenderer {
   private static final int OUTLINE_COLOR = -49088;
   private static final int FILL_COLOR = -855703552;
   private static final float OUTLINE_WIDTH = 1.5F;
   private static final double BORDER_THICKNESS = 0.015;
   private static final int VERTICAL_RADIUS = 40;
   private static final DrawStyle BORDER_STYLE = DrawStyle.filledAndStroked(-49088, 1.5F, -855703552);

   private WorldBorderOverlayRenderer() {
   }

   public static void render(MinecraftClient client) {
      AxialConfig config = AxialConfigManager.get();
      if (Boolean.TRUE.equals(config.showWorldBorderOverlay) && client != null && client.world != null && client.player != null) {
         drawWorldBorder(client);
      }
   }

   private static void drawWorldBorder(MinecraftClient client) {
      if (client.world != null) {
         Vec3d playerPos = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
         int horizontalRadius = Math.max(16, (Integer)client.options.getViewDistance().getValue() * 16);
         int minY = client.world.getBottomY();
         int maxY = client.world.getTopY() - 1;
         if (maxY >= minY) {
            WorldBorder border = client.world.getWorldBorder();
            double west = border.getBoundWest();
            double east = border.getBoundEast();
            double north = border.getBoundNorth();
            double south = border.getBoundSouth();
            if (Math.abs(playerPos.x - west) < horizontalRadius) {
               drawBorderPlaneX(west, minY, maxY, (int)Math.floor(playerPos.z - horizontalRadius), (int)Math.floor(playerPos.z + horizontalRadius));
            }

            if (Math.abs(playerPos.x - east) < horizontalRadius) {
               drawBorderPlaneX(east, minY, maxY, (int)Math.floor(playerPos.z - horizontalRadius), (int)Math.floor(playerPos.z + horizontalRadius));
            }

            if (Math.abs(playerPos.z - north) < horizontalRadius) {
               drawBorderPlaneZ(north, minY, maxY, (int)Math.floor(playerPos.x - horizontalRadius), (int)Math.floor(playerPos.x + horizontalRadius));
            }

            if (Math.abs(playerPos.z - south) < horizontalRadius) {
               drawBorderPlaneZ(south, minY, maxY, (int)Math.floor(playerPos.x - horizontalRadius), (int)Math.floor(playerPos.x + horizontalRadius));
            }
         }
      }
   }

   private static void drawBorderPlaneX(double x, int minY, int maxY, int minZ, int maxZ) {
      Vec3d start = new Vec3d(x - 0.015, minY, minZ);
      Vec3d end = new Vec3d(x + 0.015, maxY + 1.0, maxZ + 1.0);
      GizmoDrawing.face(start, end, Direction.WEST, BORDER_STYLE);
      GizmoDrawing.face(start, end, Direction.EAST, BORDER_STYLE);
   }

   private static void drawBorderPlaneZ(double z, int minY, int maxY, int minX, int maxX) {
      Vec3d start = new Vec3d(minX, minY, z - 0.015);
      Vec3d end = new Vec3d(maxX + 1.0, maxY + 1.0, z + 0.015);
      GizmoDrawing.face(start, end, Direction.NORTH, BORDER_STYLE);
      GizmoDrawing.face(start, end, Direction.SOUTH, BORDER_STYLE);
   }
}
