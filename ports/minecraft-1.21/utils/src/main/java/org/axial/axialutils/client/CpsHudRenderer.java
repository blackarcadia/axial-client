package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public final class CpsHudRenderer {
   private static final int BACKGROUND_COLOR = 2047480608;
   private static final int BORDER_COLOR = -864233473;
   private static final int PADDING = 5;
   private static final int LINE_HEIGHT = 11;

   private CpsHudRenderer() {
   }

   public static void render(DrawContext context, RenderTickCounter tickCounter) {
      MinecraftClient client = MinecraftClient.getInstance();
      AxialConfig config = AxialConfigManager.get();
      if (Boolean.TRUE.equals(config.showCps) && !client.options.hudHidden && client.player != null) {
         renderBox(context, client, config.cpsHudX, config.cpsHudY, false);
      }
   }

   public static void renderPreview(DrawContext context, MinecraftClient client, int x, int y) {
      renderBox(context, client, x, y, true);
   }

   public static int getWidth(MinecraftClient client) {
      AxialConfig config = AxialConfigManager.get();
      int titleWidth = client.textRenderer.getWidth(titleText(config));
      int valueWidth = client.textRenderer.getWidth(AxialUiTheme.uiText(CpsTracker.getClicksPerSecondText(client)));
      return Math.max(titleWidth, valueWidth) + 10;
   }

   public static int getHeight(MinecraftClient client) {
      return 36;
   }

   private static void renderBox(DrawContext context, MinecraftClient client, int x, int y, boolean preview) {
      AxialConfig config = AxialConfigManager.get();
      String cpsText = preview ? "CPS: 12" : CpsTracker.getClicksPerSecondText(client);
      int width = Math.max(client.textRenderer.getWidth(titleText(config)), client.textRenderer.getWidth(AxialUiTheme.uiText(cpsText))) + 10;
      int height = getHeight(client);
      if (Boolean.TRUE.equals(config.showCpsBox)) {
         context.fill(x, y, x + width, y + height, 2047480608);
         context.drawBorder(x, y, width, height, -864233473);
      }

      int textX = x + 5;
      int lineY = y + 5;
      context.drawTextWithShadow(client.textRenderer, titleText(config), textX, lineY, config.cpsHudTitleColor);
      context.drawTextWithShadow(client.textRenderer, AxialUiTheme.uiText(cpsText), textX, lineY + 11 + 1, config.cpsHudColor);
   }

   private static Text titleText(AxialConfig config) {
      return AxialUiTheme.uiBoldText(config.cpsHudTitleText == null ? "CPS HUD" : config.cpsHudTitleText);
   }
}
