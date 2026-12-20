package org.axial.axialutils.client;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import com.axial.compat.DrawStyle;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import com.axial.compat.GizmoDrawing;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public final class WaypointOverlayRenderer {
   private static final float TEXT_SCALE = 0.03F;
   private static final float LABEL_TEXT_SCALE = 0.85F;
   private static final double HIDE_DISTANCE_METERS = 30.0;
   private static final int TEXT_COLOR = -461867;
   private static final int TEXT_BACKGROUND_COLOR = -1441327337;
   private static final int METEOR_COLOR = -24246;
   private static final int BEAM_OUTLINE_COLOR = 16777215;
   private static final double MAX_RENDER_DISTANCE = 16384.0;

   private WaypointOverlayRenderer() {
   }

   public static void render(WorldRenderContext context) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.world != null && client.player != null && client.textRenderer != null) {
         Camera camera = client.gameRenderer.getCamera();
         if (camera != null && camera.isReady()) {
            List<WarpWaypointManager.WaypointRenderTarget> targets = WarpWaypointManager.getRenderTargets(client);
            if (!targets.isEmpty()) {
               for (WarpWaypointManager.WaypointRenderTarget target : targets) {
                  BlockPos pos = target.pos();
                  if (!(client.player.squaredDistanceTo(Vec3d.ofCenter(pos)) <= 900.0)) {
                     renderBeam(client.world, pos, target.color(), target.meteor());
                  }
               }
            }
         }
      }
   }

   public static void renderLabels(DrawContext context, RenderTickCounter tickCounter) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.world != null && client.player != null && client.textRenderer != null) {
         Camera camera = client.gameRenderer.getCamera();
         if (camera != null && camera.isReady()) {
            List<WarpWaypointManager.WaypointRenderTarget> targets = WarpWaypointManager.getRenderTargets(client);
            if (!targets.isEmpty()) {
               Vec3d cameraPos = camera.getPos();
               TextRenderer textRenderer = client.textRenderer;
               Matrix4f projectionMatrix = client.gameRenderer.getBasicProjectionMatrix(((Integer)client.options.getFov().getValue()).intValue());
               Quaternionf inverseRotation = new Quaternionf(camera.getRotation()).conjugate();
               int screenWidth = client.getWindow().getScaledWidth();
               int screenHeight = client.getWindow().getScaledHeight();

               for (WarpWaypointManager.WaypointRenderTarget target : targets) {
                  Vec3d labelWorldPos;
                  Vec3d screenPos;
                  if (!(client.player.squaredDistanceTo(Vec3d.ofCenter(target.pos())) <= 900.0)
                     && (
                           screenPos = projectToScreen(
                              labelWorldPos = new Vec3d(target.pos().getX() + 0.5, client.player.getEyeY(), target.pos().getZ() + 0.5),
                              cameraPos,
                              inverseRotation,
                              projectionMatrix,
                              screenWidth,
                              screenHeight
                           )
                        )
                        != null) {
                     String label = formatLabel(target, cameraPos.distanceTo(labelWorldPos));
                     int textColor = target.meteor() ? -24246 : -461867;
                     int labelWidth = Math.round(textRenderer.getWidth(label) * 0.85F) + 8;
                     int labelHeight = 14;
                     int beamX = (int)Math.round(screenPos.x);
                     int beamY = (int)Math.round(screenPos.y);
                     int x = beamX + 8;
                     if (x + labelWidth > screenWidth) {
                        x = beamX - labelWidth - 8;
                     }

                     x = clampScreenX(x, labelWidth, screenWidth);
                     int y = clampScreenY(beamY - labelHeight / 2, labelHeight, screenHeight);
                     context.fill(x, y, x + labelWidth, y + labelHeight, -1441327337);
                     context.drawBorder(x, y, labelWidth, labelHeight, target.color());
                     context.getMatrices().push();
                     context.getMatrices().scale(0.85F, 0.85F,1);
                     context.drawTextWithShadow(textRenderer, label, Math.round((x + 5) / 0.85F), Math.round((y + 3) / 0.85F), textColor);
                     context.getMatrices().pop();
                  }
               }
            }
         }
      }
   }

   private static String formatLabel(WarpWaypointManager.WaypointRenderTarget target, double getDistance) {
      String name = target.label();
      String simplified;
      if (target.mineWaypoint() && name != null && !(simplified = name.replaceFirst("(?i)\\s+mine$", "").trim()).isEmpty()) {
         name = simplified.toLowerCase(Locale.ROOT);
      }

      if (name != null) {
         name = name.replaceFirst("^\\s*[-–—_]+\\s*", "").trim();
      }

      return name + " [" + formatDistance(getDistance) + "]";
   }

   private static void renderBeam(World world, BlockPos pos, int color, boolean meteor) {
      if (world != null) {
         int alpha = meteor ? 136 : 102;
         int rgba = alpha << 24 | color & 16777215;
         DrawStyle beamStyle = DrawStyle.filledAndStroked(16777215, 1.0F, rgba);
         double halfWidth = meteor ? 0.45 : 0.35;
         double minY = world.getBottomY();
         double maxY = world.getTopY() - 1 + 1.0;
         Vec3d min = new Vec3d(pos.getX() + 0.5 - halfWidth, minY, pos.getZ() + 0.5 - halfWidth);
         Vec3d max = new Vec3d(pos.getX() + 0.5 + halfWidth, maxY, pos.getZ() + 0.5 + halfWidth);

         for (Direction direction : Direction.values()) {
            GizmoDrawing.face(min, max, direction, beamStyle);
         }
      }
   }

   private static Vec3d projectToScreen(
      Vec3d worldPos, Vec3d cameraPos, Quaternionf inverseRotation, Matrix4f projectionMatrix, int screenWidth, int screenHeight
   ) {
      Vector4f vec = new Vector4f((float)(worldPos.x - cameraPos.x), (float)(worldPos.y - cameraPos.y), (float)(worldPos.z - cameraPos.z), 1.0F);
      vec.rotate(inverseRotation);
      vec.mul(projectionMatrix);
      if (!(vec.w <= 0.0F) && !Float.isNaN(vec.w)) {
         float ndcX = vec.x / vec.w;
         float ndcY = vec.y / vec.w;
         if (!Float.isNaN(ndcX) && !Float.isNaN(ndcY) && !Float.isInfinite(ndcX) && !Float.isInfinite(ndcY)) {
            double screenX = (ndcX * 0.5 + 0.5) * screenWidth;
            double screenY = (1.0 - (ndcY * 0.5 + 0.5)) * screenHeight;
            return !(screenX < -512.0) && !(screenX > screenWidth + 512) && !(screenY < -512.0) && !(screenY > screenHeight + 512)
               ? new Vec3d(screenX, screenY, 0.0)
               : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static int clampScreenX(int x, int width, int screenWidth) {
      return Math.max(0, Math.min(x, Math.max(0, screenWidth - width)));
   }

   private static int clampScreenY(int y, int height, int screenHeight) {
      return Math.max(0, Math.min(y, Math.max(0, screenHeight - height)));
   }

   private static String formatDistance(double getDistance) {
      return getDistance >= 1000.0 ? String.format(Locale.ROOT, "%.1fkm", getDistance / 1000.0) : String.format(Locale.ROOT, "%dm", Math.round(getDistance));
   }
}
