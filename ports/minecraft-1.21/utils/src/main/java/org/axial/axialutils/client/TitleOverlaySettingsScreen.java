package org.axial.axialutils.client;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;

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
      this.addDrawableChild(this.scaleSlider);
      this.scaleSlider.updateFromModel(AxialConfigManager.get().titleOverlayScale);
   }

   public void close() {
      AxialConfigManager.save();

      assert this.client != null;

      this.client.setScreen(this.parent);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      this.rebuildLayout();
      AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
      AxialUiTheme.drawPanel(context, this.panelX, this.panelY, this.panelWidth, this.panelHeight);
      context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.panelX + this.panelWidth / 2, this.panelY + 10, -525313);
      context.drawCenteredTextWithShadow(
         this.textRenderer, AxialUiTheme.uiText("TITLE SCALE, CENTERING,"), this.panelX + this.panelWidth / 2, this.panelY + 21, -3745550
      );
      context.drawCenteredTextWithShadow(
         this.textRenderer, AxialUiTheme.uiText("AND ON/OFF TOGGLE"), this.panelX + this.panelWidth / 2, this.panelY + 31, -3745550
      );
      this.drawPreview(context);
      this.drawControls(context, mouseX, mouseY);
   }

   private void drawPreview(DrawContext context) {
      int previewX = this.panelX + 18;
      int previewY = this.panelY + 30 + 10;
      int previewWidth = this.panelWidth - 36;
      int previewHeight = 78;
      context.fill(previewX, previewY, previewX + previewWidth, previewY + previewHeight, -1710155738);
      context.drawBorder(previewX, previewY, previewWidth, previewHeight, -855638017);
      this.drawPreviewOverlay(context, previewX, previewY, previewWidth, previewHeight);
   }

   private void drawPreviewOverlay(DrawContext context, int previewX, int previewY, int previewWidth, int previewHeight) {
      if (!AxialConfigManager.get().titleOverlayEnabled) {
         context.drawCenteredTextWithShadow(
            this.textRenderer, AxialUiTheme.uiText("OVERLAY DISABLED"), previewX + previewWidth / 2, previewY + previewHeight / 2 - 4, -36224
         );
      } else {
         float scale = Math.max(0.1F, AxialConfigManager.get().titleOverlayScale);
         float titleScale = 4.0F * scale;
         float subtitleScale = 2.0F * scale;
         Text titleText = AxialUiTheme.uiText("TITLE");
         Text subtitleText = AxialUiTheme.uiText("SUBTITLE");
         int titleWidth = this.textRenderer.getWidth(titleText);
         int subtitleWidth = this.textRenderer.getWidth(subtitleText);
         int alpha = 140;
         int color = ((alpha << 24) | 0xFFFFFF);
         context.getMatrices().push();
         context.getMatrices().translate(previewX + (AxialConfigManager.get().titleOverlayCentered ? previewWidth / 2 : 8), previewY + previewHeight / 2,0);
         context.getMatrices().push();
         context.getMatrices().scale(titleScale, titleScale,1);
         context.drawTextWithBackground(
            this.textRenderer, titleText, AxialConfigManager.get().titleOverlayCentered ? -titleWidth / 2 : 0, -10, titleWidth, color
         );
         context.getMatrices().pop();
         context.getMatrices().push();
         context.getMatrices().scale(subtitleScale, subtitleScale,1);
         context.drawTextWithBackground(
            this.textRenderer, subtitleText, AxialConfigManager.get().titleOverlayCentered ? -subtitleWidth / 2 : 0, 5, subtitleWidth, color
         );
         context.getMatrices().pop();
         context.getMatrices().pop();
      }
   }

   private void drawControls(DrawContext context, int mouseX, int mouseY) {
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
      AxialUiTheme.drawButton(context, this.textRenderer, this.panelX + 18, doneY, 80, 18, "DONE", "", doneHovered, donePressed, -4625409);
   }

   private void drawStyledButton(
      DrawContext context, int mouseX, int mouseY, int x, int y, int width, int height, Text label, boolean enabled, long pressedUntilMs
   ) {
      boolean hovered = this.insideButton(mouseX, mouseY, x, y, width, height);
      boolean pressed = System.currentTimeMillis() < pressedUntilMs;
      AxialUiTheme.drawButton(context, this.textRenderer, x, y, width, height, label.getString(), "", hovered, pressed, enabled ? -11216998 : -36224);
   }

   private Text enabledButtonLabel() {
      return AxialUiTheme.uiText("TITLES: " + (AxialConfigManager.get().titleOverlayEnabled ? "ON" : "OFF"));
   }

   private Text centeredButtonLabel() {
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

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click click, boolean doubled) {
      if (super.mouseClicked(click.x(),click.y(),click.button())) {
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
            this.close();
            return true;
         } else {
            return false;
         }
      }
   }

   private float clampScale(float value) {
      return MathHelper.clamp(value, 0.5F, 3.0F);
   }

   private float sliderValueToScale(float sliderValue) {
      float progress = MathHelper.clamp(sliderValue, 0.0F, 1.0F);
      return 0.5F + progress * 2.5F;
   }

   private float scaleToSliderValue(float scaleValue) {
      float clamped = this.clampScale(scaleValue);
      return (clamped - 0.5F) / 2.5F;
   }

   @Environment(EnvType.CLIENT)
   private final class ScaleSliderWidget extends SliderWidget {
      private ScaleSliderWidget(int x, int y, int width, int height, Text text, double value) {
         super(x, y, width, height, text, value);
      }

      private void updateFromModel(float scaleValue) {
         this.value = net.minecraft.util.math.MathHelper.clamp(TitleOverlaySettingsScreen.this.scaleToSliderValue(scaleValue),0d,1d);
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
