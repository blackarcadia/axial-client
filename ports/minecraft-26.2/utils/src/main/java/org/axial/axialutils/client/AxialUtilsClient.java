/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(value=EnvType.CLIENT)
public class AxialUtilsClient implements ClientModInitializer {
    public void onInitializeClient() {
        AxialModVerification.register();
        AxialClientBootstrap.registerLockedResourcePack();
        org.axial.axialutils.client.cosmetics.ArmorCosmeticItem.registerSyncedAnimatable();
        AxialClientBootstrap.registerArmorCosmetics();
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register(
                org.axial.axialutils.client.cosmetics.ArmorCosmeticFeatureRenderer::register);
        AxialConfigManager.load();
        AxialKeybinds.register();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("axialutils","axial_hud"), AxialHudRenderer::render);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("axialutils","satchels"), SatchelHudRenderer::render);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("axialutils","cps"), CpsHudRenderer::render);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("axialutils","armor"), ArmorHudRenderer::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AxialKeybinds.tick(client);
            AxialVisualEffects.tick(client);
            CpsTracker.tick(client);
            MiningHudDataTracker.tick(client);
            WarpWaypointManager.tick(client);
            AxialModVerification.tick(client);
        });
        LevelRenderEvents.START_MAIN.register(context -> RiotWorldOreRenderTracker.syncWorld(Minecraft.getInstance()));
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            Minecraft client = Minecraft.getInstance();
            if (client.level == null || client.player == null) {
                return;
            }
            if (Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights)) {
                for (BlockPos pos : FissureHighlightTracker.highlightedPositions(client)) {
                    AxialUtilsClient.drawExposedFaces(client, pos);
                }
            }
            RiotWorldOreRenderTracker.render(client);
            WorldBorderOverlayRenderer.render(client);
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(WaypointOverlayRenderer::render);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("axialutils","waypoint_labels"), WaypointOverlayRenderer::renderLabels);
    }

    public static boolean shouldUseAxialBorderHighlight(Minecraft client) {
        return AxialUtilsClient.isAxialServer(client);
    }

    public static boolean isAxialServer(Minecraft client) {
        if (client == null || client.hasSingleplayerServer()) {
            return false;
        }
        ServerData serverEntry = client.getCurrentServer();
        if (serverEntry == null) {
            return false;
        }
        return AxialUtilsClient.containsAxial(serverEntry.ip) || AxialUtilsClient.containsAxial(serverEntry.name) || AxialUtilsClient.containsPrison(serverEntry.ip) || AxialUtilsClient.containsPrison(serverEntry.name);
    }

    public static boolean shouldRenderInsideAxialBorder(Minecraft client, AABB box) {
        if (!AxialUtilsClient.shouldUseAxialBorderHighlight(client) || client.level == null || box == null) {
            return true;
        }
        WorldBorder border = client.level.getWorldBorder();
        return box.maxX > border.getMinX() && box.minX < border.getMaxX() && box.maxZ > border.getMinZ() && box.minZ < border.getMaxZ();
    }

    private static void drawExposedFaces(Minecraft client, BlockPos pos) {
        if (client.level == null) {
            return;
        }
        Vec3 min = new Vec3((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
        Vec3 max = min.add(1.0, 1.0, 1.0);
        int fissureColor = AxialConfigManager.get().fissureHighlightColor;
        int fissureFillColor = fissureColor & 0xFFFFFF | 0x88000000;
        int fissureOutlineColor = fissureColor & 0xFFFFFF | 0xFF000000;
        GizmoStyle fissureFaceStyle = GizmoStyle.strokeAndFill((int)fissureOutlineColor, (float)1.5f, (int)fissureFillColor);
        for (Direction direction : Direction.values()) {
            if (!client.level.getBlockState(pos.relative(direction)).isAir()) continue;
            Gizmos.rect((Vec3)min, (Vec3)max, (Direction)direction, (GizmoStyle)fissureFaceStyle);
        }
    }

    private static boolean containsAxial(String value) {
        return value != null && value.toLowerCase().contains("axial");
    }

    private static boolean containsPrison(String value) {
        if (value == null) {
            return false;
        }
        String lower = value.toLowerCase();
        return lower.contains("prison") || lower.contains("mine");
    }
}
