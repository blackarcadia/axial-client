/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.Locale;
import java.util.function.IntConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialUiTheme;

@Environment(value=EnvType.CLIENT)
public final class HudColorPickerScreen
extends Screen {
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
    private final ColorSliderWidget hueSlider;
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
        float[] hsv = HudColorPickerScreen.rgbToHsv(initialColor);
        this.hue = hsv[0];
        this.saturation = hsv[1];
        this.value = hsv[2];
        this.hueSlider = new ColorSliderWidget(0, 0, 0, 20, AxialUiTheme.uiText("HUE"), this.hue);
        this.hueSlider.updateFromModel(this.hue);
    }

    protected void init() {
        this.rebuildLayout();
        this.addRenderableWidget(this.hueSlider);
    }

    public void onClose() {
        AxialConfigManager.save();
        assert (this.minecraft != null);
        this.minecraft.gui.setScreen(this.parent);
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);
        this.rebuildLayout();
        AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
        AxialUiTheme.drawPanel(context, this.panelX, this.panelY, this.panelWidth, this.panelHeight);
        context.centeredText(this.font, this.title, this.panelX + this.panelWidth / 2, this.panelY + 10, -525313);
        context.centeredText(this.font, AxialUiTheme.uiText("DRAG IN THE SQUARE FOR SATURATION AND BRIGHTNESS, THEN MOVE THE HUE SLIDER."), this.panelX + this.panelWidth / 2, this.panelY + 22, -3745550);
        this.drawColorSquare(context, this.squareX, this.squareY);
        this.drawHueStrip(context, this.hueX, this.hueY);
        this.drawSelectionMarkers(context, this.squareX, this.squareY, this.hueX, this.hueY);
        this.drawPreview(context, this.squareX, this.squareY);
        this.drawButtons(context, mouseX, mouseY);
    }

    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) {
            return true;
        }
        if (click.button() != 0) {
            return false;
        }
        if (this.insideSquare(click.x(), click.y())) {
            this.draggingSquare = true;
            this.updateSquare((int)click.x(), (int)click.y());
            return true;
        }
        if (this.insideHueStrip(click.x(), click.y())) {
            this.updateHue((int)click.y());
            return true;
        }
        if (this.insideButton(click.x(), click.y(), this.doneButtonX(), this.doneButtonY())) {
            this.donePressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            this.onClose();
            return true;
        }
        if (this.insideButton(click.x(), click.y(), this.resetButtonX(), this.resetButtonY())) {
            this.resetPressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            this.setColor(this.initialColor);
            this.pushColor();
            return true;
        }
        return false;
    }

    public boolean mouseDragged(MouseButtonEvent click, double deltaX, double deltaY) {
        if (this.draggingSquare) {
            this.updateSquare((int)click.x(), (int)click.y());
            return true;
        }
        if (this.insideHueStrip(click.x(), click.y())) {
            this.updateHue((int)click.y());
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    public boolean mouseReleased(MouseButtonEvent click) {
        if (this.draggingSquare && click.button() == 0) {
            this.draggingSquare = false;
            return true;
        }
        return super.mouseReleased(click);
    }

    private void drawButtons(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        int doneX = this.doneButtonX();
        int doneY = this.doneButtonY();
        int resetX = this.resetButtonX();
        int resetY = this.resetButtonY();
        boolean doneHovered = this.insideButton(mouseX, mouseY, doneX, doneY);
        boolean resetHovered = this.insideButton(mouseX, mouseY, resetX, resetY);
        boolean donePressed = System.currentTimeMillis() < this.donePressedUntilMs;
        boolean resetPressed = System.currentTimeMillis() < this.resetPressedUntilMs;
        AxialUiTheme.drawButton(context, this.font, doneX, doneY, 80, 18, "Done", "", doneHovered, donePressed, -4625409);
        AxialUiTheme.drawButton(context, this.font, resetX, resetY, 80, 18, "Reset", "", resetHovered, resetPressed, -36224);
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
        float newSaturation = (float)(mouseX - this.squareX) / 132.0f;
        float newValue = 1.0f - (float)(mouseY - this.squareY) / 132.0f;
        this.saturation = Mth.clamp((float)newSaturation, (float)0.0f, (float)1.0f);
        this.value = Mth.clamp((float)newValue, (float)0.0f, (float)1.0f);
        this.pushColor();
    }

    private void updateHue(int mouseY) {
        float newHue = (float)(mouseY - this.hueY) / 132.0f;
        this.hue = Mth.clamp((float)newHue, (float)0.0f, (float)1.0f);
        this.hueSlider.updateFromModel(this.hue);
        this.pushColor();
    }

    private void setColor(int argb) {
        float[] hsv = HudColorPickerScreen.rgbToHsv(argb);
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
        return 0xFF000000 | Mth.hsvToRgb((float)this.hue, (float)this.saturation, (float)this.value);
    }

    private void drawPreview(GuiGraphicsExtractor context, int squareX, int squareY) {
        int previewY = squareY + 132 + 34;
        int previewColor = this.currentColor();
        int previewWidth = 156;
        context.fill(this.panelX + 18, previewY, this.panelX + 18 + previewWidth, previewY + 22, -1441064165);
        context.outline(this.panelX + 18, previewY, previewWidth, 22, -855638017);
        context.fill(this.panelX + 18 + 4, previewY + 4, this.panelX + 18 + 22, previewY + 18, previewColor);
        context.text(this.font, AxialUiTheme.uiText(this.label.toUpperCase(Locale.ROOT)), this.panelX + 18 + 28, previewY + 6, previewColor);
    }

    private void drawColorSquare(GuiGraphicsExtractor context, int x, int y) {
        for (int row = 0; row < 132; ++row) {
            float rowValue = 1.0f - (float)row / 131.0f;
            for (int col = 0; col < 132; ++col) {
                float colSaturation = (float)col / 131.0f;
                int color = 0xFF000000 | Mth.hsvToRgb((float)this.hue, (float)colSaturation, (float)rowValue);
                context.fill(x + col, y + row, x + col + 1, y + row + 1, color);
            }
        }
        context.outline(x, y, 132, 132, -855638017);
    }

    private void drawHueStrip(GuiGraphicsExtractor context, int x, int y) {
        for (int row = 0; row < 132; ++row) {
            float rowHue = (float)row / 131.0f;
            int color = 0xFF000000 | Mth.hsvToRgb((float)rowHue, (float)1.0f, (float)1.0f);
            context.fill(x, y + row, x + 14, y + row + 1, color);
        }
        context.outline(x, y, 14, 132, -855638017);
    }

    private void drawSelectionMarkers(GuiGraphicsExtractor context, int squareX, int squareY, int hueX, int hueY) {
        int markerX = squareX + Math.round(this.saturation * 131.0f);
        int markerY = squareY + Math.round((1.0f - this.value) * 131.0f);
        context.horizontalLine(markerX - 3, markerX + 3, markerY, -1);
        context.verticalLine(markerX, markerY - 3, markerY + 3, -1);
        int hueMarkerY = hueY + Math.round(this.hue * 131.0f);
        context.horizontalLine(hueX - 2, hueX + 14 + 1, hueMarkerY, -1);
    }

    private boolean insideSquare(double mouseX, double mouseY) {
        return mouseX >= (double)this.squareX && mouseX <= (double)(this.squareX + 132) && mouseY >= (double)this.squareY && mouseY <= (double)(this.squareY + 132);
    }

    private boolean insideHueStrip(double mouseX, double mouseY) {
        return mouseX >= (double)this.hueX && mouseX <= (double)(this.hueX + 14) && mouseY >= (double)this.hueY && mouseY <= (double)(this.hueY + 132);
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
        return mouseX >= (double)x && mouseX <= (double)(x + 80) && mouseY >= (double)y && mouseY <= (double)(y + 18);
    }

    private static float[] rgbToHsv(int argb) {
        float min;
        float r = (float)(argb >> 16 & 0xFF) / 255.0f;
        float g = (float)(argb >> 8 & 0xFF) / 255.0f;
        float elementCodec = (float)(argb & 0xFF) / 255.0f;
        float max = Math.max(r, Math.max(g, elementCodec));
        float delta = max - (min = Math.min(r, Math.min(g, elementCodec)));
        float hue = delta == 0.0f ? 0.0f : (max == r ? (g - elementCodec) / delta % 6.0f : (max == g ? (elementCodec - r) / delta + 2.0f : (r - g) / delta + 4.0f));
        if ((hue /= 6.0f) < 0.0f) {
            hue += 1.0f;
        }
        float saturation = max == 0.0f ? 0.0f : delta / max;
        float value = max;
        return new float[]{hue, saturation, value};
    }

    @Environment(value=EnvType.CLIENT)
    private final class ColorSliderWidget
    extends AbstractSliderButton {
        private ColorSliderWidget(int x, int y, int width, int height, Component text, double value) {
            super(x, y, width, height, text, value);
        }

        private void updateFromModel(float hueValue) {
            super.setValue((double)hueValue);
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
