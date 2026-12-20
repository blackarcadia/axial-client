package org.axial.axialutils.client;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.ARGB;

@Environment(EnvType.CLIENT)
public final class TitleOverlaySettingsScreen extends Screen {
   private static final float MIN_SCALE = 0.5F;
   private static final float MAX_SCALE = 3.0F;
   private static final int PANEL_PADDING = 18;
   private static final int HEADER_HEIGHT = 30;
   private static final int CONTENT_TOP = 10;
   private static final int PREVIEW_HEIGHT = 78;
   private static final int PREVIEW_ALPHA = 140;
   private static final int ROW_HEIGHT = 20;
   private static final int ROW_GAP = 10;
   private static final int BUTTON_WIDTH = 80;
   private static final int BUTTON_HEIGHT = 18;
   private static final long BUTTON_PRESS_MS = 140L;
   private final Screen parent;
   private final TitleOverlaySettingsScreen.ScaleSliderWidget scaleSlider;
   private int panelX;
   private int panelY;
   private int panelWidth;
   private int panelHeight;
   private long titlesPressedUntilMs;
   private long centeredPressedUntilMs;
   private long donePressedUntilMs;

   public TitleOverlaySettingsScreen(Screen parent) {
      super(AxialUiTheme.uiText("TITLE OVERLAY"));
      this.parent = parent;
      this.scaleSlider = new TitleOverlaySettingsScreen.ScaleSliderWidget(
         0, 0, 0, 20, AxialUiTheme.uiText("SCALE"), (double)AxialConfigManager.get().titleOverlayScale
      );
      this.scaleSlider.updateFromModel(AxialConfigManager.get().titleOverlayScale);
   }

   protected void init() {
      this.rebuildLayout();
      this.addRenderableWidget(this.scaleSlider);
      this.scaleSlider.updateFromModel(AxialConfigManager.get().titleOverlayScale);
   }

   public void onClose() {
      AxialConfigManager.save();

      assert this.minecraft != null;

      this.minecraft.gui.setScreen(this.parent);
   }

   public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
      super.extractRenderState(context, mouseX, mouseY, deltaTicks);
      this.rebuildLayout();
      AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
      AxialUiTheme.drawPanel(context, this.panelX, this.panelY, this.panelWidth, this.panelHeight);
      context.centeredText(this.font, this.title, this.panelX + this.panelWidth / 2, this.panelY + 10, -525313);
      context.centeredText(this.font, AxialUiTheme.uiText("TITLE SCALE, CENTERING,"), this.panelX + this.panelWidth / 2, this.panelY + 21, -3745550);
      context.centeredText(this.font, AxialUiTheme.uiText("AND ON/OFF TOGGLE"), this.panelX + this.panelWidth / 2, this.panelY + 31, -3745550);
      this.drawPreview(context);
      this.drawControls(context, mouseX, mouseY);
   }

   private void drawPreview(GuiGraphicsExtractor context) {
      int previewX = this.panelX + 18;
      int previewY = this.panelY + 30 + 10;
      int previewWidth = this.panelWidth - 36;
      int previewHeight = 78;
      context.fill(previewX, previewY, previewX + previewWidth, previewY + previewHeight, -1710155738);
      context.outline(previewX, previewY, previewWidth, previewHeight, -855638017);
      this.drawPreviewOverlay(context, previewX, previewY, previewWidth, previewHeight);
   }

   private void drawPreviewOverlay(GuiGraphicsExtractor context, int previewX, int previewY, int previewWidth, int previewHeight) {
      if (!AxialConfigManager.get().titleOverlayEnabled) {
         context.centeredText(this.font, AxialUiTheme.uiText("OVERLAY DISABLED"), previewX + previewWidth / 2, previewY + previewHeight / 2 - 4, -36224);
      } else {
         float scale = Math.max(0.1F, AxialConfigManager.get().titleOverlayScale);
         float titleScale = 4.0F * scale;
         float subtitleScale = 2.0F * scale;
         Component titleText = AxialUiTheme.uiText("TITLE");
         Component subtitleText = AxialUiTheme.uiText("SUBTITLE");
         int titleWidth = this.font.width(titleText);
         int subtitleWidth = this.font.width(subtitleText);
         int alpha = 140;
         int color = ARGB.white(alpha);
         context.pose().pushMatrix();
         context.pose().translate(previewX + (AxialConfigManager.get().titleOverlayCentered ? previewWidth / 2 : 8), previewY + previewHeight / 2);
         context.pose().pushMatrix();
         context.pose().scale(titleScale, titleScale);
         context.textWithBackdrop(this.font, titleText, AxialConfigManager.get().titleOverlayCentered ? -titleWidth / 2 : 0, -10, titleWidth, color);
         context.pose().popMatrix();
         context.pose().pushMatrix();
         context.pose().scale(subtitleScale, subtitleScale);
         context.textWithBackdrop(this.font, subtitleText, AxialConfigManager.get().titleOverlayCentered ? -subtitleWidth / 2 : 0, 5, subtitleWidth, color);
         context.pose().popMatrix();
         context.pose().popMatrix();
      }
   }

   private void drawControls(GuiGraphicsExtractor context, int mouseX, int mouseY) {
      int sliderY = this.panelY + 30 + 78 + 20;
      int buttonY = sliderY + 20 + 10;
      int doneY = this.panelY + this.panelHeight - 18 - 18;
      this.scaleSlider.setPosition(this.panelX + 18, sliderY);
      this.scaleSlider.setWidth(this.panelWidth - 36);
      this.scaleSlider.setY(sliderY);
      this.drawStyledButton(
         context,
         mouseX,
         mouseY,
         this.panelX + 18,
         buttonY,
         135,
         20,
         this.enabledButtonLabel(),
         AxialConfigManager.get().titleOverlayEnabled,
         this.titlesPressedUntilMs
      );
      this.drawStyledButton(
         context,
         mouseX,
         mouseY,
         this.panelX + 163,
         buttonY,
         135,
         20,
         this.centeredButtonLabel(),
         AxialConfigManager.get().titleOverlayCentered,
         this.centeredPressedUntilMs
      );
      boolean doneHovered = this.insideButton(mouseX, mouseY, this.panelX + 18, doneY, 80, 18);
      boolean donePressed = System.currentTimeMillis() < this.donePressedUntilMs;
      AxialUiTheme.drawButton(context, this.font, this.panelX + 18, doneY, 80, 18, "DONE", "", doneHovered, donePressed, -4625409);
   }

   private void drawStyledButton(
      GuiGraphicsExtractor context, int mouseX, int mouseY, int x, int y, int width, int height, Component label, boolean enabled, long pressedUntilMs
   ) {
      boolean hovered = this.insideButton(mouseX, mouseY, x, y, width, height);
      boolean pressed = System.currentTimeMillis() < pressedUntilMs;
      AxialUiTheme.drawButton(context, this.font, x, y, width, height, label.getString(), "", hovered, pressed, enabled ? -11216998 : -36224);
   }

   private Component enabledButtonLabel() {
      return AxialUiTheme.uiText("TITLES: " + (AxialConfigManager.get().titleOverlayEnabled ? "ON" : "OFF"));
   }

   private Component centeredButtonLabel() {
      return AxialUiTheme.uiText("CENTERED: " + (AxialConfigManager.get().titleOverlayCentered ? "ON" : "OFF"));
   }

   private void rebuildLayout() {
      this.panelWidth = 316;
      this.panelHeight = 278;
      this.panelX = (this.width - this.panelWidth) / 2;
      this.panelY = Math.max(16, (this.height - this.panelHeight) / 2);
      this.scaleSlider.setPosition(this.panelX + 18, this.panelY + 130);
      this.scaleSlider.setWidth(this.panelWidth - 36);
      this.scaleSlider.setY(this.panelY + 130);
   }

   private boolean insideButton(double mouseX, double mouseY, int x, int y, int width, int height) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      if (super.mouseClicked(click, doubled)) {
         return true;
      } else if (click.button() != 0) {
         return false;
      } else {
         int sliderY = this.panelY + 30 + 78 + 20;
         int buttonY = sliderY + 20 + 10;
         int doneY = this.panelY + this.panelHeight - 18 - 18;
         if (this.insideButton(click.x(), click.y(), this.panelX + 18, buttonY, 135, 20)) {
            this.titlesPressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            AxialConfigManager.get().titleOverlayEnabled = !AxialConfigManager.get().titleOverlayEnabled;
            AxialConfigManager.save();
            return true;
         } else if (this.insideButton(click.x(), click.y(), this.panelX + 163, buttonY, 135, 20)) {
            this.centeredPressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            AxialConfigManager.get().titleOverlayCentered = !AxialConfigManager.get().titleOverlayCentered;
            AxialConfigManager.save();
            return true;
         } else if (this.insideButton(click.x(), click.y(), this.panelX + 18, doneY, 80, 18)) {
            this.donePressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            this.onClose();
            return true;
         } else {
            return false;
         }
      }
   }

   private float clampScale(float value) {
      return Mth.clamp(value, 0.5F, 3.0F);
   }

   private float sliderValueToScale(float sliderValue) {
      float progress = Mth.clamp(sliderValue, 0.0F, 1.0F);
      return 0.5F + progress * 2.5F;
   }

   private float scaleToSliderValue(float scaleValue) {
      float clamped = this.clampScale(scaleValue);
      return (clamped - 0.5F) / 2.5F;
   }

   @Environment(EnvType.CLIENT)
   private final class ScaleSliderWidget extends AbstractSliderButton {
      private ScaleSliderWidget(int x, int y, int width, int height, Component text, double value) {
         super(x, y, width, height, text, value);
      }

      private void updateFromModel(float scaleValue) {
         super.setValue(TitleOverlaySettingsScreen.this.scaleToSliderValue(scaleValue));
         this.updateMessage();
      }

      protected void updateMessage() {
         this.setMessage(
            AxialUiTheme.uiText("SCALE: " + String.format(Locale.ROOT, "%.2fx", TitleOverlaySettingsScreen.this.sliderValueToScale((float)this.value)))
         );
      }

      protected void applyValue() {
         AxialConfigManager.get().titleOverlayScale = TitleOverlaySettingsScreen.this.sliderValueToScale((float)this.value);
         AxialConfigManager.save();
         this.updateMessage();
      }
   }
}
