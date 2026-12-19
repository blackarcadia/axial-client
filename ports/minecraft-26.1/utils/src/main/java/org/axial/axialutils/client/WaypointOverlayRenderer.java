/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;
import org.axial.axialutils.client.WarpWaypointManager;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector4f;

@Environment(value=EnvType.CLIENT)
public final class WaypointOverlayRenderer {
    private static final float TEXT_SCALE = 0.03f;
    private static final float LABEL_TEXT_SCALE = 0.85f;
    private static final double HIDE_DISTANCE_METERS = 30.0;
    private static final int TEXT_COLOR = -461867;
    private static final int TEXT_BACKGROUND_COLOR = -1441327337;
    private static final int METEOR_COLOR = -24246;
    private static final int BEAM_OUTLINE_COLOR = 0xFFFFFF;
    private static final double MAX_RENDER_DISTANCE = 16384.0;

    private WaypointOverlayRenderer() {
    }

    public static void render(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null || client.font == null) {
            return;
        }
        Camera camera = client.gameRenderer.getMainCamera();
        if (camera == null || !camera.isInitialized()) {
            return;
        }
        List<WarpWaypointManager.WaypointRenderTarget> targets = WarpWaypointManager.getRenderTargets(client);
        if (targets.isEmpty()) {
            return;
        }
        for (WarpWaypointManager.WaypointRenderTarget target : targets) {
            BlockPos pos = target.pos();
            if (client.player.distanceToSqr(new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5)) <= 900.0) continue;
            WaypointOverlayRenderer.renderBeam(client.level, pos, target.color(), target.meteor());
        }
    }

    public static void renderLabels(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null || client.font == null) {
            return;
        }
        Camera camera = client.gameRenderer.getMainCamera();
        if (camera == null || !camera.isInitialized()) {
            return;
        }
        List<WarpWaypointManager.WaypointRenderTarget> targets = WarpWaypointManager.getRenderTargets(client);
        if (targets.isEmpty()) {
            return;
        }
        Vec3 cameraPos = camera.position();
        Font textRenderer = client.font;
        Matrix4f projectionMatrix = new Matrix4f(client.gameRenderer.getGameRenderState().levelRenderState.cameraRenderState.projectionMatrix);
        Quaternionf inverseRotation = new Quaternionf((Quaternionfc)camera.rotation()).conjugate();
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        for (WarpWaypointManager.WaypointRenderTarget target : targets) {
            Vec3 labelWorldPos;
            Vec3 screenPos;
            BlockPos pos = target.pos();
            if (client.player.distanceToSqr(new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5)) <= 900.0 || (screenPos = WaypointOverlayRenderer.projectToScreen(labelWorldPos = new Vec3((double)pos.getX() + 0.5, client.player.getEyeY(), (double)pos.getZ() + 0.5), cameraPos, inverseRotation, projectionMatrix, screenWidth, screenHeight)) == null) continue;
            String label = WaypointOverlayRenderer.formatLabel(target, cameraPos.distanceTo(labelWorldPos));
            int textColor = target.meteor() ? -24246 : -461867;
            int labelWidth = Math.round((float)textRenderer.width(label) * 0.85f) + 8;
            int labelHeight = 14;
            int beamX = (int)Math.round(screenPos.x);
            int beamY = (int)Math.round(screenPos.y);
            int x = beamX + 8;
            if (x + labelWidth > screenWidth) {
                x = beamX - labelWidth - 8;
            }
            x = WaypointOverlayRenderer.clampScreenX(x, labelWidth, screenWidth);
            int y = WaypointOverlayRenderer.clampScreenY(beamY - labelHeight / 2, labelHeight, screenHeight);
            context.fill(x, y, x + labelWidth, y + labelHeight, -1441327337);
            context.outline(x, y, labelWidth, labelHeight, target.color());
            context.pose().pushMatrix();
            context.pose().scale(0.85f, 0.85f);
            context.text(textRenderer, label, Math.round((float)(x + 5) / 0.85f), Math.round((float)(y + 3) / 0.85f), textColor);
            context.pose().popMatrix();
        }
    }

    private static String formatLabel(WarpWaypointManager.WaypointRenderTarget target, double getDistance) {
        String simplified;
        String name = target.label();
        if (target.mineWaypoint() && name != null && !(simplified = name.replaceFirst("(?i)\\s+mine$", "").trim()).isEmpty()) {
            name = simplified.toLowerCase(Locale.ROOT);
        }
        if (name != null) {
            name = name.replaceFirst("^\\s*[-\u2013\u2014_]+\\s*", "").trim();
        }
        return name + " [" + WaypointOverlayRenderer.formatDistance(getDistance) + "]";
    }

    private static void renderBeam(ClientLevel world, BlockPos pos, int color, boolean meteor) {
        if (world == null) {
            return;
        }
        int alpha = meteor ? 136 : 102;
        int rgba = alpha << 24 | color & 0xFFFFFF;
        GizmoStyle beamStyle = GizmoStyle.strokeAndFill((int)0xFFFFFF, (float)1.0f, (int)rgba);
        double halfWidth = meteor ? 0.45 : 0.35;
        double minY = world.getMinY();
        double maxY = (double)world.getMaxY() + 1.0;
        Vec3 min = new Vec3((double)pos.getX() + 0.5 - halfWidth, minY, (double)pos.getZ() + 0.5 - halfWidth);
        Vec3 max = new Vec3((double)pos.getX() + 0.5 + halfWidth, maxY, (double)pos.getZ() + 0.5 + halfWidth);
        for (Direction direction : Direction.values()) {
            Gizmos.rect((Vec3)min, (Vec3)max, (Direction)direction, (GizmoStyle)beamStyle);
        }
    }

    private static Vec3 projectToScreen(Vec3 worldPos, Vec3 cameraPos, Quaternionf inverseRotation, Matrix4f projectionMatrix, int screenWidth, int screenHeight) {
        Vector4f vec = new Vector4f((float)(worldPos.x - cameraPos.x), (float)(worldPos.y - cameraPos.y), (float)(worldPos.z - cameraPos.z), 1.0f);
        vec.rotate((Quaternionfc)inverseRotation);
        vec.mul((Matrix4fc)projectionMatrix);
        if (vec.w <= 0.0f || Float.isNaN(vec.w)) {
            return null;
        }
        float ndcX = vec.x / vec.w;
        float ndcY = vec.y / vec.w;
        if (Float.isNaN(ndcX) || Float.isNaN(ndcY) || Float.isInfinite(ndcX) || Float.isInfinite(ndcY)) {
            return null;
        }
        double screenX = ((double)ndcX * 0.5 + 0.5) * (double)screenWidth;
        double screenY = (1.0 - ((double)ndcY * 0.5 + 0.5)) * (double)screenHeight;
        if (screenX < -512.0 || screenX > (double)(screenWidth + 512) || screenY < -512.0 || screenY > (double)(screenHeight + 512)) {
            return null;
        }
        return new Vec3(screenX, screenY, 0.0);
    }

    private static int clampScreenX(int x, int width, int screenWidth) {
        return Math.max(0, Math.min(x, Math.max(0, screenWidth - width)));
    }

    private static int clampScreenY(int y, int height, int screenHeight) {
        return Math.max(0, Math.min(y, Math.max(0, screenHeight - height)));
    }

    private static String formatDistance(double getDistance) {
        if (getDistance >= 1000.0) {
            return String.format(Locale.ROOT, "%.1fkm", getDistance / 1000.0);
        }
        return String.format(Locale.ROOT, "%dm", Math.round(getDistance));
    }
}
