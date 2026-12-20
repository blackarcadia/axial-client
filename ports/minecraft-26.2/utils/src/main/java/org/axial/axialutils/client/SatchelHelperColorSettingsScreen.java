/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialUiTheme;
import org.axial.axialutils.client.HudColorPickerScreen;

@Environment(value=EnvType.CLIENT)
public final class SatchelHelperColorSettingsScreen
extends Screen {
    private static final int TILE_WIDTH = 168;
    private static final int TILE_HEIGHT = 20;
    private static final int TILE_GAP = 10;
    private static final int PANEL_PADDING = 18;
    private static final int HEADER_HEIGHT = 30;
    private static final long BUTTON_PRESS_MS = 140L;
    private final Screen parent;
    private final List<ColorTile> tiles = new ArrayList<ColorTile>();
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private long backPressedUntilMs;

    public SatchelHelperColorSettingsScreen(Screen parent) {
        super(AxialUiTheme.uiText("SATCHEL HELPER COLORS"));
        this.parent = parent;
    }

    protected void init() {
        this.rebuildLayout();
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
        this.drawPanel(context, mouseX, mouseY);
    }

    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) {
            return true;
        }
        if (click.button() != 0) {
            return false;
        }
        this.rebuildLayout();
        for (ColorTile tile : this.tiles) {
            if (!tile.contains(click.x(), click.y())) continue;
            tile.activate();
            return true;
        }
        int backWidth = 72;
        int backHeight = 20;
        int backX = this.panelX + this.panelWidth - 18 - backWidth;
        int backY = this.panelY + this.panelHeight - 18 - backHeight;
        if (click.x() >= (double)backX && click.x() <= (double)(backX + backWidth) && click.y() >= (double)backY && click.y() <= (double)(backY + backHeight)) {
            this.backPressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            this.onClose();
            return true;
        }
        return false;
    }

    private void rebuildLayout() {
        this.tiles.clear();
        this.panelWidth = 382;
        this.panelHeight = 116;
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = (this.height - this.panelHeight) / 2;
        int startX = this.panelX + 18;
        int startY = this.panelY + 30;
        this.addColorTile(startX, startY, "SATCHEL TITLE", () -> AxialConfigManager.get().satchelHudTitleColor, value -> {
            AxialConfigManager.get().satchelHudTitleColor = value;
        });
        this.addColorTile(startX + 168 + 10, startY, "SATCHEL COUNT", () -> AxialConfigManager.get().satchelHudCountColor, value -> {
            AxialConfigManager.get().satchelHudCountColor = value;
        });
        this.addColorTile(startX, startY + 20 + 10, "SATCHEL EMPTY", () -> AxialConfigManager.get().satchelHudEmptyColor, value -> {
            AxialConfigManager.get().satchelHudEmptyColor = value;
        });
    }

    private void drawPanel(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        AxialUiTheme.drawPanel(context, this.panelX, this.panelY, this.panelWidth, this.panelHeight);
        context.centeredText(this.font, this.title, this.panelX + this.panelWidth / 2, this.panelY + 10, -525313);
        context.centeredText(this.font, AxialUiTheme.uiText("PICK A COLOR, THEN FINE TUNE IT IN THE PICKER."), this.panelX + this.panelWidth / 2, this.panelY + 22, -3745550);
        for (ColorTile tile : this.tiles) {
            tile.render(context, mouseX, mouseY, this.font);
        }
        int backWidth = 72;
        int backHeight = 20;
        int backX = this.panelX + this.panelWidth - 18 - backWidth;
        int backY = this.panelY + this.panelHeight - 18 - backHeight;
        boolean hovered = mouseX >= backX && mouseX <= backX + backWidth && mouseY >= backY && mouseY <= backY + backHeight;
        boolean pressed = System.currentTimeMillis() < this.backPressedUntilMs;
        AxialUiTheme.drawButton(context, this.font, backX, backY, backWidth, backHeight, "BACK", "", hovered, pressed, -4625409);
    }

    private void addColorTile(int x, int y, String label, ColorGetter getter, ColorSetter setter) {
        this.tiles.add(new ColorTile(x, y, 168, 20, label, getter, setter));
    }

    @Environment(value=EnvType.CLIENT)
    private final class ColorTile {
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final String label;
        private final ColorGetter getter;
        private final ColorSetter setter;
        private long pressedUntilMs;

        private ColorTile(int x, int y, int width, int height, String label, ColorGetter getter, ColorSetter setter) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.label = label;
            this.getter = getter;
            this.setter = setter;
        }

        boolean contains(double mouseX, double mouseY) {
            return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.height);
        }

        void activate() {
            this.pressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            Minecraft.getInstance().gui.setScreen((Screen)new HudColorPickerScreen(SatchelHelperColorSettingsScreen.this, this.label, this.getter.get(), value -> {
                this.setter.set(value);
                AxialConfigManager.save();
            }));
        }

        void render(GuiGraphicsExtractor context, int mouseX, int mouseY, Font textRenderer) {
            boolean hovered = this.contains(mouseX, mouseY);
            boolean pressed = System.currentTimeMillis() < this.pressedUntilMs;
            AxialUiTheme.drawButton(context, textRenderer, this.x, this.y, this.width, this.height, this.label, "OPEN", hovered, pressed, -11216998);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static interface ColorGetter {
        public int get();
    }

    @Environment(value=EnvType.CLIENT)
    private static interface ColorSetter {
        public void set(int var1);
    }
}
