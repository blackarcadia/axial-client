/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayList;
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
import org.axial.axialutils.client.MiningHudDataTracker;

@Environment(value=EnvType.CLIENT)
public final class AxialHudRenderer {
    private static final int BACKGROUND_COLOR = 2047874077;
    private static final int BORDER_COLOR = -855645094;
    private static final int PADDING = 5;
    private static final int LINE_HEIGHT = 11;
    private static final int TITLE_GAP = 4;

    private AxialHudRenderer() {
    }

    public static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        AxialConfig config = AxialConfigManager.get();
        if (!config.hudEnabled || client.gui.hud.isHidden() || client.player == null) {
            return;
        }
        MiningHudDataTracker.tick(client);
        AxialHudRenderer.renderBox(context, client, config.hudX, config.hudY, false);
    }

    public static void renderPreview(GuiGraphicsExtractor context, Minecraft client, int x, int y) {
        AxialHudRenderer.renderBox(context, client, x, y, true);
    }

    public static int getWidth(Minecraft client) {
        AxialConfig config = AxialConfigManager.get();
        int textWidth = 0;
        for (HudLine line : AxialHudRenderer.getLines(client, true)) {
            textWidth = Math.max(textWidth, client.font.width((FormattedText)line.text()));
        }
        textWidth = Math.max(textWidth, client.font.width((FormattedText)AxialHudRenderer.titleText(config)));
        return textWidth + 10;
    }

    public static int getHeight(Minecraft client) {
        int height = AxialHudRenderer.getLines(client, true).size() * 11 + 10;
        if (AxialHudRenderer.getLines(client, true).size() > 1) {
            height += 4;
        }
        return height;
    }

    private static void renderBox(GuiGraphicsExtractor context, Minecraft client, int x, int y, boolean preview) {
        AxialConfig config = AxialConfigManager.get();
        List<HudLine> lines = AxialHudRenderer.getLines(client, preview);
        int width = 0;
        for (HudLine line : lines) {
            width = Math.max(width, client.font.width((FormattedText)line.text()));
        }
        width = Math.max(width, client.font.width((FormattedText)AxialHudRenderer.titleText(config)));
        width += 10;
        int height = lines.size() * 11 + 10;
        if (lines.size() > 1) {
            height += 4;
        }
        if (Boolean.TRUE.equals(config.showInformationHudBox)) {
            context.fill(x, y, x + width, y + height, 2047874077);
            context.outline(x, y, width, height, -855645094);
        }
        int lineY = y + 5;
        for (int i = 0; i < lines.size(); ++i) {
            HudLine line = lines.get(i);
            context.text(client.font, line.text(), x + 5, lineY, line.color());
            lineY += 11;
            if (i != 0 || lines.size() <= 1) continue;
            lineY += 4;
        }
    }

    private static List<HudLine> getLines(Minecraft client, boolean preview) {
        ArrayList<HudLine> lines = new ArrayList<HudLine>();
        AxialConfig config = AxialConfigManager.get();
        lines.add(new HudLine(AxialHudRenderer.titleText(config), config.informationHudTitleColor));
        if (config.showPickaxeChargePerMinute) {
            String chargeAmount = preview ? "18.0" : MiningHudDataTracker.getPickaxeChargePerMinuteText(client);
            lines.add(new HudLine(AxialUiTheme.uiText("CHARGE/MIN: " + AxialHudRenderer.stripPrefix(chargeAmount, "Charge/min: ")), config.informationHudChargeColor));
        }
        if (config.showMiningXpPerMinute) {
            String miningXpAmount = preview ? "245" : MiningHudDataTracker.getMiningXpPerMinuteText(client);
            lines.add(new HudLine(AxialUiTheme.uiText("MINING XP/MIN: " + AxialHudRenderer.stripPrefix(miningXpAmount, "Mining XP/min: ")), config.informationHudXpColor));
        }
        return lines;
    }

    private static String stripPrefix(String value, String prefix) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.regionMatches(true, 0, prefix, 0, prefix.length())) {
            return trimmed.substring(prefix.length()).trim();
        }
        return trimmed;
    }

    private static Component titleText(AxialConfig config) {
        return AxialUiTheme.uiBoldText(config.informationHudTitleText == null ? "INFORMATION HUD" : config.informationHudTitleText);
    }

    @Environment(value=EnvType.CLIENT)
    private record HudLine(Component text, int color) {
    }
}
