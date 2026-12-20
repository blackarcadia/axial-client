/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.axial.axialutils.client.AxialConfig;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialUiTheme;
import org.axial.axialutils.client.CpsTracker;

@Environment(value=EnvType.CLIENT)
public final class CpsHudRenderer {
    private static final int BACKGROUND_COLOR = 2047480608;
    private static final int BORDER_COLOR = -864233473;
    private static final int PADDING = 5;
    private static final int LINE_HEIGHT = 11;

    private CpsHudRenderer() {
    }

    public static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        AxialConfig config = AxialConfigManager.get();
        if (!Boolean.TRUE.equals(config.showCps) || client.gui.hud.isHidden() || client.player == null) {
            return;
        }
        CpsHudRenderer.renderBox(context, client, config.cpsHudX, config.cpsHudY, false);
    }

    public static void renderPreview(GuiGraphicsExtractor context, Minecraft client, int x, int y) {
        CpsHudRenderer.renderBox(context, client, x, y, true);
    }

    public static int getWidth(Minecraft client) {
        AxialConfig config = AxialConfigManager.get();
        int titleWidth = client.font.width((FormattedText)CpsHudRenderer.titleText(config));
        int valueWidth = client.font.width((FormattedText)AxialUiTheme.uiText(CpsTracker.getClicksPerSecondText(client)));
        return Math.max(titleWidth, valueWidth) + 10;
    }

    public static int getHeight(Minecraft client) {
        return 36;
    }

    private static void renderBox(GuiGraphicsExtractor context, Minecraft client, int x, int y, boolean preview) {
        AxialConfig config = AxialConfigManager.get();
        String cpsText = preview ? "CPS: 12" : CpsTracker.getClicksPerSecondText(client);
        int width = Math.max(client.font.width((FormattedText)CpsHudRenderer.titleText(config)), client.font.width((FormattedText)AxialUiTheme.uiText(cpsText))) + 10;
        int height = CpsHudRenderer.getHeight(client);
        if (Boolean.TRUE.equals(config.showCpsBox)) {
            context.fill(x, y, x + width, y + height, 2047480608);
            context.outline(x, y, width, height, -864233473);
        }
        int textX = x + 5;
        int lineY = y + 5;
        context.text(client.font, CpsHudRenderer.titleText(config), textX, lineY, config.cpsHudTitleColor);
        context.text(client.font, AxialUiTheme.uiText(cpsText), textX, lineY + 11 + 1, config.cpsHudColor);
    }

    private static Component titleText(AxialConfig config) {
        return AxialUiTheme.uiBoldText(config.cpsHudTitleText == null ? "CPS HUD" : config.cpsHudTitleText);
    }
}
