/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.List;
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
import org.axial.axialutils.client.SatchelHudDataTracker;

@Environment(value=EnvType.CLIENT)
public final class SatchelHudRenderer {
    private static final int BACKGROUND_COLOR = 2047544075;
    private static final int BORDER_COLOR = -856428597;
    private static final int PADDING = 4;
    private static final int TITLE_HEIGHT = 10;
    private static final int ENTRY_HEIGHT = 21;
    private static final int ICON_SIZE = 16;
    private static final int TEXT_GAP = 5;

    private SatchelHudRenderer() {
    }

    public static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        AxialConfig config = AxialConfigManager.get();
        if (!config.showSatchelsHud.booleanValue() || client.gui.hud.isHidden() || client.player == null) {
            return;
        }
        SatchelHudRenderer.renderBox(context, client, config.satchelsHudX, config.satchelsHudY, false);
    }

    public static void renderPreview(GuiGraphicsExtractor context, Minecraft client, int x, int y) {
        boolean hasLiveSatchels = !SatchelHudDataTracker.getSatchels(client).isEmpty();
        SatchelHudRenderer.renderBox(context, client, x, y, !hasLiveSatchels);
    }

    public static int getWidth(Minecraft client) {
        return SatchelHudRenderer.boxMetrics(client, false).width();
    }

    public static int getHeight(Minecraft client) {
        return SatchelHudRenderer.boxMetrics(client, false).height();
    }

    private static void renderBox(GuiGraphicsExtractor context, Minecraft client, int x, int y, boolean preview) {
        List<SatchelHudDataTracker.SatchelEntry> satchels = SatchelHudRenderer.getSatchels(client, preview);
        AxialConfig config = AxialConfigManager.get();
        BoxMetrics metrics = SatchelHudRenderer.boxMetrics(client, preview);
        int width = metrics.width();
        int height = metrics.height();
        if (Boolean.TRUE.equals(config.showSatchelsHudBox)) {
            context.fill(x, y, x + width, y + height, 2047544075);
            context.outline(x, y, width, height, -856428597);
        }
        int textX = x + 4;
        int lineY = y + 4;
        context.text(client.font, SatchelHudRenderer.titleText(config), textX, lineY, config.satchelHudTitleColor);
        lineY += 10;
        if (satchels.isEmpty()) {
            return;
        }
        for (SatchelHudDataTracker.SatchelEntry satchel : satchels) {
            int iconX = textX;
            int iconY = lineY + 2;
            context.item(satchel.stack(), iconX, iconY);
            int nameX = iconX + 16 + 5;
            context.text(client.font, AxialUiTheme.uiText(satchel.label()), nameX, lineY + 1, satchel.color());
            context.text(client.font, AxialUiTheme.uiText(satchel.countText()), nameX, lineY + 11, config.satchelHudCountColor);
            lineY += 21;
        }
    }

    private static List<SatchelHudDataTracker.SatchelEntry> getSatchels(Minecraft client, boolean preview) {
        return preview ? SatchelHudDataTracker.previewSatchels() : SatchelHudDataTracker.getSatchels(client);
    }

    private static BoxMetrics boxMetrics(Minecraft client, boolean preview) {
        AxialConfig config = AxialConfigManager.get();
        List<SatchelHudDataTracker.SatchelEntry> satchels = SatchelHudRenderer.getSatchels(client, preview);
        int width = client.font.width((FormattedText)SatchelHudRenderer.titleText(config));
        for (SatchelHudDataTracker.SatchelEntry entry : satchels) {
            int nameWidth = client.font.width(entry.label());
            int countWidth = client.font.width(entry.countText());
            width = Math.max(width, 21 + Math.max(nameWidth, countWidth));
        }
        int height = 18 + satchels.size() * 21;
        return new BoxMetrics(width + 8, height);
    }

    private static Component titleText(AxialConfig config) {
        return AxialUiTheme.uiBoldText(config.satchelHudTitleText == null ? "SATCHEL HUD" : config.satchelHudTitleText);
    }

    @Environment(value=EnvType.CLIENT)
    private record BoxMetrics(int width, int height) {
    }
}
