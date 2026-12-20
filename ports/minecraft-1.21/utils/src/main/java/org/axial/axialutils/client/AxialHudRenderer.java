package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public final class AxialHudRenderer {
   private static final int BACKGROUND_COLOR = 2047874077;
   private static final int BORDER_COLOR = -855645094;
   private static final int PADDING = 5;
   private static final int LINE_HEIGHT = 11;
   private static final int TITLE_GAP = 4;

   private AxialHudRenderer() {
   }

   public static void render(DrawContext context, RenderTickCounter tickCounter) {
      MinecraftClient client = MinecraftClient.getInstance();
      AxialConfig config = AxialConfigManager.get();
      if (config.hudEnabled && !client.options.hudHidden && client.player != null) {
         MiningHudDataTracker.tick(client);
         renderBox(context, client, config.hudX, config.hudY, false);
      }
   }

   public static void renderPreview(DrawContext context, MinecraftClient client, int x, int y) {
      renderBox(context, client, x, y, true);
   }

   public static int getWidth(MinecraftClient client) {
      AxialConfig config = AxialConfigManager.get();
      int textWidth = 0;

      for (AxialHudRenderer.HudLine line : getLines(client, true)) {
         textWidth = Math.max(textWidth, client.textRenderer.getWidth(line.text()));
      }

      textWidth = Math.max(textWidth, client.textRenderer.getWidth(titleText(config)));
      return textWidth + 10;
   }

   public static int getHeight(MinecraftClient client) {
      int height = getLines(client, true).size() * 11 + 10;
      if (getLines(client, true).size() > 1) {
         height += 4;
      }

      return height;
   }

   private static void renderBox(DrawContext context, MinecraftClient client, int x, int y, boolean preview) {
      AxialConfig config = AxialConfigManager.get();
      List<AxialHudRenderer.HudLine> lines = getLines(client, preview);
      int width = 0;

      for (AxialHudRenderer.HudLine line : lines) {
         width = Math.max(width, client.textRenderer.getWidth(line.text()));
      }

      width = Math.max(width, client.textRenderer.getWidth(titleText(config)));
      width += 10;
      int height = lines.size() * 11 + 10;
      if (lines.size() > 1) {
         height += 4;
      }

      if (Boolean.TRUE.equals(config.showInformationHudBox)) {
         context.fill(x, y, x + width, y + height, 2047874077);
         context.drawBorder(x, y, width, height, -855645094);
      }

      int lineY = y + 5;

      for (int i = 0; i < lines.size(); i++) {
         AxialHudRenderer.HudLine line = lines.get(i);
         context.drawTextWithShadow(client.textRenderer, line.text(), x + 5, lineY, line.color());
         lineY += 11;
         if (i == 0 && lines.size() > 1) {
            lineY += 4;
         }
      }
   }

   private static List<AxialHudRenderer.HudLine> getLines(MinecraftClient client, boolean preview) {
      ArrayList<AxialHudRenderer.HudLine> lines = new ArrayList<>();
      AxialConfig config = AxialConfigManager.get();
      lines.add(new AxialHudRenderer.HudLine(titleText(config), config.informationHudTitleColor));
      if (config.showPickaxeChargePerMinute) {
         String chargeAmount = preview ? "18.0" : MiningHudDataTracker.getPickaxeChargePerMinuteText(client);
         lines.add(
            new AxialHudRenderer.HudLine(AxialUiTheme.uiText("CHARGE/MIN: " + stripPrefix(chargeAmount, "Charge/min: ")), config.informationHudChargeColor)
         );
      }

      if (config.showMiningXpPerMinute) {
         String miningXpAmount = preview ? "245" : MiningHudDataTracker.getMiningXpPerMinuteText(client);
         lines.add(
            new AxialHudRenderer.HudLine(AxialUiTheme.uiText("MINING XP/MIN: " + stripPrefix(miningXpAmount, "Mining XP/min: ")), config.informationHudXpColor)
         );
      }

      return lines;
   }

   private static String stripPrefix(String value, String prefix) {
      if (value == null) {
         return "";
      } else {
         String trimmed = value.trim();
         return trimmed.regionMatches(true, 0, prefix, 0, prefix.length()) ? trimmed.substring(prefix.length()).trim() : trimmed;
      }
   }

   private static Text titleText(AxialConfig config) {
      return AxialUiTheme.uiBoldText(config.informationHudTitleText == null ? "INFORMATION HUD" : config.informationHudTitleText);
   }

   @Environment(EnvType.CLIENT)
   private record HudLine(Text text, int color) {
   }
}
