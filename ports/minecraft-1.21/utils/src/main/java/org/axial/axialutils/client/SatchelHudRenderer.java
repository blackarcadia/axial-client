package org.axial.axialutils.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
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

   public static void render(DrawContext context, RenderTickCounter tickCounter) {
      MinecraftClient client = MinecraftClient.getInstance();
      AxialConfig config = AxialConfigManager.get();
      if (config.showSatchelsHud && !client.options.hudHidden && client.player != null) {
         renderBox(context, client, config.satchelsHudX, config.satchelsHudY, false);
      }
   }

   public static void renderPreview(DrawContext context, MinecraftClient client, int x, int y) {
      boolean hasLiveSatchels = !SatchelHudDataTracker.getSatchels(client).isEmpty();
      renderBox(context, client, x, y, !hasLiveSatchels);
   }

   public static int getWidth(MinecraftClient client) {
      return boxMetrics(client, false).width();
   }

   public static int getHeight(MinecraftClient client) {
      return boxMetrics(client, false).height();
   }

   private static void renderBox(DrawContext context, MinecraftClient client, int x, int y, boolean preview) {
      List<SatchelHudDataTracker.SatchelEntry> satchels = getSatchels(client, preview);
      AxialConfig config = AxialConfigManager.get();
      SatchelHudRenderer.BoxMetrics metrics = boxMetrics(client, preview);
      int width = metrics.width();
      int height = metrics.height();
      if (Boolean.TRUE.equals(config.showSatchelsHudBox)) {
         context.fill(x, y, x + width, y + height, 2047544075);
         context.drawBorder(x, y, width, height, -856428597);
      }

      int textX = x + 4;
      int lineY = y + 4;
      context.drawTextWithShadow(client.textRenderer, titleText(config), textX, lineY, config.satchelHudTitleColor);
      lineY += 10;
      if (!satchels.isEmpty()) {
         for (SatchelHudDataTracker.SatchelEntry satchel : satchels) {
            int iconY = lineY + 2;
            context.drawItem(satchel.stack(), textX, iconY);
            int nameX = textX + 16 + 5;
            context.drawTextWithShadow(client.textRenderer, AxialUiTheme.uiText(satchel.label()), nameX, lineY + 1, satchel.color());
            context.drawTextWithShadow(client.textRenderer, AxialUiTheme.uiText(satchel.countText()), nameX, lineY + 11, config.satchelHudCountColor);
            lineY += 21;
         }
      }
   }

   private static List<SatchelHudDataTracker.SatchelEntry> getSatchels(MinecraftClient client, boolean preview) {
      return preview ? SatchelHudDataTracker.previewSatchels() : SatchelHudDataTracker.getSatchels(client);
   }

   private static SatchelHudRenderer.BoxMetrics boxMetrics(MinecraftClient client, boolean preview) {
      AxialConfig config = AxialConfigManager.get();
      List<SatchelHudDataTracker.SatchelEntry> satchels = getSatchels(client, preview);
      int width = client.textRenderer.getWidth(titleText(config));

      for (SatchelHudDataTracker.SatchelEntry entry : satchels) {
         int nameWidth = client.textRenderer.getWidth(entry.label());
         int countWidth = client.textRenderer.getWidth(entry.countText());
         width = Math.max(width, 21 + Math.max(nameWidth, countWidth));
      }

      int height = 18 + satchels.size() * 21;
      return new SatchelHudRenderer.BoxMetrics(width + 8, height);
   }

   private static Text titleText(AxialConfig config) {
      return AxialUiTheme.uiBoldText(config.satchelHudTitleText == null ? "SATCHEL HUD" : config.satchelHudTitleText);
   }

   @Environment(EnvType.CLIENT)
   private record BoxMetrics(int width, int height) {
   }
}
