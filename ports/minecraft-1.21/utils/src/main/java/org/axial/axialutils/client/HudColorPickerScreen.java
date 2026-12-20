package org.axial.axialutils.client;

import java.util.Locale;
import java.util.function.IntConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class HudColorPickerScreen extends Screen {
   private static final int PANEL_PADDING = 18;
   private static final int HEADER_HEIGHT = 30;
   private static final int CONTENT_TOP_GAP = 8;
   private static final int PREVIEW_GAP = 14;
   private static final int BUTTON_ROW_GAP = 14;
   private static final int SQUARE_SIZE = 132;
   private static final int HUE_WIDTH = 14;
   private static final int HUE_GAP = 10;
   private static final int PREVIEW_HEIGHT = 22;
   private static final int BUTTON_WIDTH = 80;
   private static final int BUTTON_HEIGHT = 18;
   private static final long BUTTON_PRESS_MS = 140L;
   private final Screen parent;
   private final String label;
   private final IntConsumer onChange;
   private final HudColorPickerScreen.ColorSliderWidget hueSlider;
   private final int initialColor;
   private int panelX;
   private int panelY;
   private int panelWidth;
   private int panelHeight;
   private int squareX;
   private int squareY;
   private int hueX;
   private int hueY;
   private long donePressedUntilMs;
   private long resetPressedUntilMs;
   private float hue;
   private float saturation;
   private float value;
   private boolean draggingSquare;

   public HudColorPickerScreen(Screen parent, String label, int initialColor, IntConsumer onChange) {
      super(AxialUiTheme.uiText((label + " COLOR").toUpperCase(Locale.ROOT)));
      this.parent = parent;
      this.label = label;
      this.initialColor = initialColor;
      this.onChange = onChange;
      float[] hsv = rgbToHsv(initialColor);
      this.hue = hsv[0];
      this.saturation = hsv[1];
      this.value = hsv[2];
      this.hueSlider = new HudColorPickerScreen.ColorSliderWidget(0, 0, 0, 20, AxialUiTheme.uiText("HUE"), (double)this.hue);
      this.hueSlider.updateFromModel(this.hue);
   }

   protected void init() {
      this.rebuildLayout();
      this.addDrawableChild(this.hueSlider);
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
         this.textRenderer,
         AxialUiTheme.uiText("DRAG IN THE SQUARE FOR SATURATION AND BRIGHTNESS, THEN MOVE THE HUE SLIDER."),
         this.panelX + this.panelWidth / 2,
         this.panelY + 22,
         -3745550
      );
      this.drawColorSquare(context, this.squareX, this.squareY);
      this.drawHueStrip(context, this.hueX, this.hueY);
      this.drawSelectionMarkers(context, this.squareX, this.squareY, this.hueX, this.hueY);
      this.drawPreview(context, this.squareX, this.squareY);
      this.drawButtons(context, mouseX, mouseY);
   }

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click click, boolean doubled) {
      if (super.mouseClicked(click.x(),click.y(),click.button())) {
         return true;
      } else if (click.button() != 0) {
         return false;
      } else if (this.insideSquare(click.x(), click.y())) {
         this.draggingSquare = true;
         this.updateSquare((int)click.x(), (int)click.y());
         return true;
      } else if (this.insideHueStrip(click.x(), click.y())) {
         this.updateHue((int)click.y());
         return true;
      } else if (this.insideButton(click.x(), click.y(), this.doneButtonX(), this.doneButtonY())) {
         this.donePressedUntilMs = System.currentTimeMillis() + 140L;
         AxialUiTheme.playButtonClickSound();
         this.close();
         return true;
      } else if (this.insideButton(click.x(), click.y(), this.resetButtonX(), this.resetButtonY())) {
         this.resetPressedUntilMs = System.currentTimeMillis() + 140L;
         AxialUiTheme.playButtonClickSound();
         this.setColor(this.initialColor);
         this.pushColor();
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseDragged(double axialX, double axialY, int axialButton, double axialDx, double axialDy) { return mouseDragged(new Click(axialX,axialY,axialButton),axialDx,axialDy); }
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
      if (this.draggingSquare) {
         this.updateSquare((int)click.x(), (int)click.y());
         return true;
      } else if (this.insideHueStrip(click.x(), click.y())) {
         this.updateHue((int)click.y());
         return true;
      } else {
         return super.mouseDragged(click.x(),click.y(),click.button(),deltaX,deltaY);
      }
   }

   public boolean mouseReleased(double axialX, double axialY, int axialButton) { return mouseReleased(new Click(axialX,axialY,axialButton)); }
    public boolean mouseReleased(Click click) {
      if (this.draggingSquare && click.button() == 0) {
         this.draggingSquare = false;
         return true;
      } else {
         return super.mouseReleased(click.x(),click.y(),click.button());
      }
   }

   private void drawButtons(DrawContext context, int mouseX, int mouseY) {
      int doneX = this.doneButtonX();
      int doneY = this.doneButtonY();
      int resetX = this.resetButtonX();
      int resetY = this.resetButtonY();
      boolean doneHovered = this.insideButton(mouseX, mouseY, doneX, doneY);
      boolean resetHovered = this.insideButton(mouseX, mouseY, resetX, resetY);
      boolean donePressed = System.currentTimeMillis() < this.donePressedUntilMs;
      boolean resetPressed = System.currentTimeMillis() < this.resetPressedUntilMs;
      AxialUiTheme.drawButton(context, this.textRenderer, doneX, doneY, 80, 18, "Done", "", doneHovered, donePressed, -4625409);
      AxialUiTheme.drawButton(context, this.textRenderer, resetX, resetY, 80, 18, "Reset", "", resetHovered, resetPressed, -36224);
   }

   private void rebuildLayout() {
      this.panelWidth = 192;
      this.panelHeight = 274;
      this.panelX = (this.width - this.panelWidth) / 2;
      this.panelY = Math.max(16, (this.height - this.panelHeight) / 2);
      this.squareX = this.panelX + 18;
      this.squareY = this.panelY + 30 + 8;
      this.hueX = this.squareX + 132 + 10;
      this.hueY = this.squareY;
      this.hueSlider.setPosition(this.squareX, this.squareY + 132 + 14);
      this.hueSlider.setWidth(156);
      this.hueSlider.setY(this.squareY + 132 + 14);
      this.hueSlider.updateFromModel(this.hue);
   }

   private void updateSquare(int mouseX, int mouseY) {
      float newSaturation = (mouseX - this.squareX) / 132.0F;
      float newValue = 1.0F - (mouseY - this.squareY) / 132.0F;
      this.saturation = MathHelper.clamp(newSaturation, 0.0F, 1.0F);
      this.value = MathHelper.clamp(newValue, 0.0F, 1.0F);
      this.pushColor();
   }

   private void updateHue(int mouseY) {
      float newHue = (mouseY - this.hueY) / 132.0F;
      this.hue = MathHelper.clamp(newHue, 0.0F, 1.0F);
      this.hueSlider.updateFromModel(this.hue);
      this.pushColor();
   }

   private void setColor(int argb) {
      float[] hsv = rgbToHsv(argb);
      this.hue = hsv[0];
      this.saturation = hsv[1];
      this.value = hsv[2];
      this.hueSlider.updateFromModel(this.hue);
   }

   private void pushColor() {
      int color = this.currentColor();
      this.onChange.accept(color);
      this.hueSlider.updateFromModel(this.hue);
   }

   private int currentColor() {
      return 0xFF000000 | MathHelper.hsvToRgb(this.hue, this.saturation, this.value);
   }

   private void drawPreview(DrawContext context, int squareX, int squareY) {
      int previewY = squareY + 132 + 34;
      int previewColor = this.currentColor();
      int previewWidth = 156;
      context.fill(this.panelX + 18, previewY, this.panelX + 18 + previewWidth, previewY + 22, -1441064165);
      context.drawBorder(this.panelX + 18, previewY, previewWidth, 22, -855638017);
      context.fill(this.panelX + 18 + 4, previewY + 4, this.panelX + 18 + 22, previewY + 18, previewColor);
      context.drawTextWithShadow(this.textRenderer, AxialUiTheme.uiText(this.label.toUpperCase(Locale.ROOT)), this.panelX + 18 + 28, previewY + 6, previewColor);
   }

   private void drawColorSquare(DrawContext context, int x, int y) {
      for (int row = 0; row < 132; row++) {
         float rowValue = 1.0F - row / 131.0F;

         for (int col = 0; col < 132; col++) {
            float colSaturation = col / 131.0F;
            int color = 0xFF000000 | MathHelper.hsvToRgb(this.hue, colSaturation, rowValue);
            context.fill(x + col, y + row, x + col + 1, y + row + 1, color);
         }
      }

      context.drawBorder(x, y, 132, 132, -855638017);
   }

   private void drawHueStrip(DrawContext context, int x, int y) {
      for (int row = 0; row < 132; row++) {
         float rowHue = row / 131.0F;
         int color = 0xFF000000 | MathHelper.hsvToRgb(rowHue, 1.0F, 1.0F);
         context.fill(x, y + row, x + 14, y + row + 1, color);
      }

      context.drawBorder(x, y, 14, 132, -855638017);
   }

   private void drawSelectionMarkers(DrawContext context, int squareX, int squareY, int hueX, int hueY) {
      int markerX = squareX + Math.round(this.saturation * 131.0F);
      int markerY = squareY + Math.round((1.0F - this.value) * 131.0F);
      context.drawHorizontalLine(markerX - 3, markerX + 3, markerY, -1);
      context.drawVerticalLine(markerX, markerY - 3, markerY + 3, -1);
      int hueMarkerY = hueY + Math.round(this.hue * 131.0F);
      context.drawHorizontalLine(hueX - 2, hueX + 14 + 1, hueMarkerY, -1);
   }

   private boolean insideSquare(double mouseX, double mouseY) {
      return mouseX >= this.squareX && mouseX <= this.squareX + 132 && mouseY >= this.squareY && mouseY <= this.squareY + 132;
   }

   private boolean insideHueStrip(double mouseX, double mouseY) {
      return mouseX >= this.hueX && mouseX <= this.hueX + 14 && mouseY >= this.hueY && mouseY <= this.hueY + 132;
   }

   private int doneButtonX() {
      return this.panelX + 18;
   }

   private int doneButtonY() {
      return this.panelY + this.panelHeight - 18 - 18;
   }

   private int resetButtonX() {
      return this.panelX + 18 + 90;
   }

   private int resetButtonY() {
      return this.panelY + this.panelHeight - 18 - 18;
   }

   private boolean insideButton(double mouseX, double mouseY, int x, int y) {
      return mouseX >= x && mouseX <= x + 80 && mouseY >= y && mouseY <= y + 18;
   }

   private static float[] rgbToHsv(int argb) {
      float r = (argb >> 16 & 0xFF) / 255.0F;
      float g = (argb >> 8 & 0xFF) / 255.0F;
      float elementCodec = (argb & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(g, elementCodec));
      float delta = max - Math.min(r, Math.min(g, elementCodec));
      float hue = delta == 0.0F
         ? 0.0F
         : (max == r ? (g - elementCodec) / delta % 6.0F : (max == g ? (elementCodec - r) / delta + 2.0F : (r - g) / delta + 4.0F));
      if ((hue = hue / 6.0F) < 0.0F) {
         hue++;
      }

      float saturation = max == 0.0F ? 0.0F : delta / max;
      return new float[]{hue, saturation, max};
   }

   @Environment(EnvType.CLIENT)
   private final class ColorSliderWidget extends SliderWidget {
      private ColorSliderWidget(int x, int y, int width, int height, Text text, double value) {
         super(x, y, width, height, text, value);
      }

      private void updateFromModel(float hueValue) {
         this.value = net.minecraft.util.math.MathHelper.clamp(hueValue,0d,1d);
         this.updateMessage();
      }

      protected void updateMessage() {
         this.setMessage(AxialUiTheme.uiText("HUE"));
      }

      protected void applyValue() {
         HudColorPickerScreen.this.hue = (float)this.value;
         HudColorPickerScreen.this.pushColor();
      }
   }
}
