/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.Locale;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialUiTheme;

@Environment(value=EnvType.CLIENT)
public final class HudTitleRenamerScreen
extends Screen {
    private static final int PANEL_PADDING = 18;
    private static final int HEADER_HEIGHT = 30;
    private static final int CONTENT_TOP = 10;
    private static final int FIELD_HEIGHT = 20;
    private static final int FIELD_WIDTH = 280;
    private static final int FIELD_GAP = 12;
    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 18;
    private static final long BUTTON_PRESS_MS = 140L;
    private final Screen parent;
    private final String label;
    private final String defaultValue;
    private final Consumer<String> setter;
    private String value;
    private boolean focused;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private long donePressedUntilMs;
    private long resetPressedUntilMs;

    public HudTitleRenamerScreen(Screen parent, String label, String currentValue, String defaultValue, Consumer<String> setter) {
        super(AxialUiTheme.uiText((label + " RENAMER").toUpperCase(Locale.ROOT)));
        this.parent = parent;
        this.label = label;
        this.defaultValue = defaultValue == null ? "" : defaultValue;
        this.setter = setter;
        this.value = currentValue == null ? this.defaultValue : currentValue;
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
        AxialUiTheme.drawPanel(context, this.panelX, this.panelY, this.panelWidth, this.panelHeight);
        context.centeredText(this.font, this.title, this.panelX + this.panelWidth / 2, this.panelY + 10, -525313);
        context.centeredText(this.font, AxialUiTheme.uiText("TYPE A NEW TITLE, OR RESET IT TO THE MOD DEFAULT."), this.panelX + this.panelWidth / 2, this.panelY + 22, -3745550);
        this.drawField(context, mouseX, mouseY);
        this.drawButtons(context, mouseX, mouseY);
    }

    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) {
            return true;
        }
        if (click.button() != 0) {
            return false;
        }
        if (this.insideField(click.x(), click.y())) {
            this.focused = true;
            return true;
        }
        this.focused = false;
        if (this.insideButton(click.x(), click.y(), this.doneButtonX(), this.buttonY())) {
            this.donePressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            this.applyValue();
            this.onClose();
            return true;
        }
        if (this.insideButton(click.x(), click.y(), this.resetButtonX(), this.buttonY())) {
            this.resetPressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            this.value = this.defaultValue;
            this.applyValue();
            return true;
        }
        return true;
    }

    public boolean keyPressed(KeyEvent input) {
        if (input.isEscape()) {
            this.onClose();
            return true;
        }
        if (!this.focused) {
            return super.keyPressed(input);
        }
        if (input.isConfirmation()) {
            this.applyValue();
            this.focused = false;
            this.onClose();
            return true;
        }
        if (input.input() == 259 && !this.value.isEmpty()) {
            this.value = this.value.substring(0, this.value.length() - 1);
            this.applyValue();
            return true;
        }
        if (input.isPaste()) {
            String clipboard;
            Minecraft client = Minecraft.getInstance();
            if (client.keyboardHandler != null && (clipboard = client.keyboardHandler.getClipboard()) != null) {
                this.appendText(clipboard);
            }
            return true;
        }
        if (input.isCopy()) {
            Minecraft client = Minecraft.getInstance();
            if (client.keyboardHandler != null) {
                client.keyboardHandler.setClipboard(this.value);
            }
            return true;
        }
        return super.keyPressed(input);
    }

    public boolean charTyped(CharacterEvent input) {
        if (!this.focused) {
            return super.charTyped(input);
        }
        String typed = input.codepointAsString();
        if (typed != null && !typed.isEmpty()) {
            this.appendText(typed);
            return true;
        }
        return false;
    }

    private void appendText(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        StringBuilder builder = new StringBuilder(this.value);
        for (int index = 0; index < text.length(); ++index) {
            char chr = text.charAt(index);
            if (chr == '\n' || chr == '\r') continue;
            if (builder.length() >= 48) break;
            builder.append(chr);
        }
        this.value = builder.toString();
        this.applyValue();
    }

    private void applyValue() {
        String normalized;
        this.value = normalized = this.value == null ? "" : this.value;
        this.setter.accept(normalized);
        AxialConfigManager.save();
    }

    private void drawField(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        int fieldX = this.panelX + 18;
        int fieldY = this.panelY + 30 + 10;
        boolean hovered = this.insideField(mouseX, mouseY);
        int border = this.focused ? -2493697 : (hovered ? -7489050 : -1334998068);
        context.fill(fieldX, fieldY, fieldX + 280, fieldY + 20, -1710155738);
        context.outline(fieldX, fieldY, 280, 20, border);
        String shown = this.value;
        int textY = fieldY + 6;
        context.text(this.font, AxialUiTheme.uiText(shown), fieldX + 6, textY, -3745550);
        if (this.focused) {
            context.text(this.font, AxialUiTheme.uiText("_"), fieldX + 6 + this.font.width(shown), textY, -525313);
        }
    }

    private void drawButtons(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        int y = this.buttonY();
        int doneX = this.doneButtonX();
        int resetX = this.resetButtonX();
        boolean doneHovered = this.insideButton(mouseX, mouseY, doneX, y);
        boolean resetHovered = this.insideButton(mouseX, mouseY, resetX, y);
        boolean donePressed = System.currentTimeMillis() < this.donePressedUntilMs;
        boolean resetPressed = System.currentTimeMillis() < this.resetPressedUntilMs;
        AxialUiTheme.drawButton(context, this.font, doneX, y, 80, 18, "DONE", "", doneHovered, donePressed, -4625409);
        AxialUiTheme.drawButton(context, this.font, resetX, y, 80, 18, "RESET", "", resetHovered, resetPressed, -36224);
    }

    private void rebuildLayout() {
        this.panelWidth = 316;
        this.panelHeight = 108;
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = Math.max(16, (this.height - this.panelHeight) / 2);
    }

    private int buttonY() {
        return this.panelY + 30 + 10 + 20 + 12;
    }

    private int doneButtonX() {
        return this.panelX + 18;
    }

    private int resetButtonX() {
        return this.panelX + 18 + 80 + 10;
    }

    private boolean insideField(double mouseX, double mouseY) {
        int fieldX = this.panelX + 18;
        int fieldY = this.panelY + 30 + 10;
        return mouseX >= (double)fieldX && mouseX <= (double)(fieldX + 280) && mouseY >= (double)fieldY && mouseY <= (double)(fieldY + 20);
    }

    private boolean insideButton(double mouseX, double mouseY, int x, int y) {
        return mouseX >= (double)x && mouseX <= (double)(x + 80) && mouseY >= (double)y && mouseY <= (double)(y + 18);
    }
}
