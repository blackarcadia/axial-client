/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import org.axial.axialutils.client.AxialConfig;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialUiTheme;
import org.axial.axialutils.client.WarpWaypointManager;

@Environment(value=EnvType.CLIENT)
public final class WaypointSettingsScreen
extends Screen {
    private static final int PANEL_WIDTH = 480;
    private static final int PANEL_PADDING = 18;
    private static final int HEADER_HEIGHT = 30;
    private static final int TILE_HEIGHT = 20;
    private static final int ROW_GAP = 6;
    private static final int BACK_BUTTON_WIDTH = 24;
    private static final int BACK_BUTTON_HEIGHT = 18;
    private static final long BUTTON_PRESS_MS = 140L;
    private final Screen parent;
    private final List<WaypointRow> builtInRows = new ArrayList<WaypointRow>();
    private int panelX;
    private int panelY;
    private int panelTargetY;
    private int panelWidth;
    private int panelHeight;
    private int builtInTitleY;
    private float openAnimation = 1.0f;

    public WaypointSettingsScreen(Screen parent) {
        super(AxialUiTheme.uiText("WAYPOINT SETTINGS"));
        this.parent = parent;
        AxialConfigManager.save();
    }

    protected void init() {
        this.openAnimation = 0.0f;
        this.rebuildLayout();
    }

    public void onClose() {
        AxialConfigManager.save();
        assert (this.minecraft != null);
        this.minecraft.gui.setScreen(this.parent);
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);
        this.openAnimation = Math.min(1.0f, this.openAnimation + deltaTicks * 0.22f);
        this.rebuildLayout();
        AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
        int panelBaseY = this.panelY + this.visiblePanelOffset();
        AxialUiTheme.drawPanel(context, this.panelX, panelBaseY, 480, this.panelHeight);
        context.centeredText(this.font, this.title, this.panelX + 240, panelBaseY + 10, -525313);
        context.centeredText(this.font, AxialUiTheme.uiText("TOGGLE BUILT-IN WAYPOINT VISIBILITY"), this.panelX + 240, panelBaseY + 22, -3745550);
        this.drawSection(context, mouseX, mouseY, panelBaseY);
        this.drawHeaderButtons(context, mouseX, mouseY, panelBaseY);
    }

    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) {
            return true;
        }
        if (click.button() != 0) {
            return false;
        }
        int panelBaseY = this.panelY + this.visiblePanelOffset();
        this.rebuildLayout();
        if (this.insideBackButton(click.x(), click.y(), panelBaseY)) {
            AxialUiTheme.playButtonClickSound();
            this.onClose();
            return true;
        }
        for (WaypointRow row : this.builtInRows) {
            if (!row.contains(click.x(), click.y(), panelBaseY, this.panelTargetY)) continue;
            row.toggle();
            return true;
        }
        return false;
    }

    private void rebuildLayout() {
        this.panelWidth = 480;
        this.panelX = (this.width - this.panelWidth) / 2;
        int contentWidth = this.panelWidth - 36;
        this.builtInRows.clear();
        int builtInCount = WarpWaypointManager.getBuiltInMineWaypoints().size();
        int listSpan = builtInCount * 26;
        this.panelHeight = 74 + listSpan + 36;
        this.panelTargetY = this.panelY = Math.max(16, (this.height - this.panelHeight) / 2);
        int leftX = this.panelX + 18;
        int rowWidth = contentWidth;
        int headerY = this.panelTargetY + 30;
        this.builtInTitleY = headerY + 12;
        int builtInStartY = this.builtInTitleY + 14;
        List<AxialConfig.WarpWaypointEntry> builtIns = WarpWaypointManager.getBuiltInMineWaypoints();
        for (int index = 0; index < builtIns.size(); ++index) {
            AxialConfig.WarpWaypointEntry entry = builtIns.get(index);
            int rowY = builtInStartY + index * 26;
            this.builtInRows.add(new WaypointRow(leftX, rowY, rowWidth, 20, WaypointSettingsScreen.waypointLabel(entry), () -> WaypointSettingsScreen.entryState(entry), value -> {
                entry.enabled = value;
                AxialConfigManager.save();
                WarpWaypointManager.refreshVisibleWaypoints(Minecraft.getInstance());
            }, entry));
        }
    }

    private void drawHeaderButtons(GuiGraphicsExtractor context, int mouseX, int mouseY, int panelBaseY) {
        AxialUiTheme.drawButton(context, this.font, this.panelX + 18, panelBaseY + 6, 24, 18, "<-", "", this.insideBackButton(mouseX, mouseY, panelBaseY), false, -4625409);
    }

    private void drawSection(GuiGraphicsExtractor context, int mouseX, int mouseY, int panelBaseY) {
        int builtInTitle = panelBaseY + (this.builtInTitleY - this.panelTargetY);
        context.text(this.font, AxialUiTheme.uiText("BUILT-IN WAYPOINTS"), this.panelX + 18, builtInTitle, -3745550);
        for (WaypointRow row : this.builtInRows) {
            row.render(context, mouseX, mouseY, this.font, panelBaseY, this.panelTargetY);
        }
    }

    private boolean insideBackButton(double mouseX, double mouseY, int panelBaseY) {
        return WaypointSettingsScreen.hit(mouseX, mouseY, this.panelX + 18, panelBaseY + 6, 24, 18);
    }

    private int visiblePanelOffset() {
        return Math.round((1.0f - WaypointSettingsScreen.easeOutCubic(this.openAnimation)) * (float)(this.height - this.panelTargetY));
    }

    private static float easeOutCubic(float value) {
        float inverse = 1.0f - Mth.clamp((float)value, (float)0.0f, (float)1.0f);
        return 1.0f - inverse * inverse * inverse;
    }

    private static boolean hit(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= (double)x && mouseX <= (double)(x + width) && mouseY >= (double)y && mouseY <= (double)(y + height);
    }

    private static String waypointLabel(AxialConfig.WarpWaypointEntry entry) {
        if (entry == null || entry.warpName == null || entry.warpName.isBlank()) {
            return "UNNAMED WAYPOINT";
        }
        return entry.warpName.toUpperCase(Locale.ROOT);
    }

    private static Boolean entryState(AxialConfig.WarpWaypointEntry entry) {
        return entry == null || entry.enabled == null ? Boolean.TRUE : entry.enabled;
    }

    @Environment(value=EnvType.CLIENT)
    private static final class WaypointRow {
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final String label;
        private final BooleanGetter getter;
        private final BooleanSetter setter;
        private final AxialConfig.WarpWaypointEntry entry;
        private long pressedUntilMs;

        private WaypointRow(int x, int y, int width, int height, String label, BooleanGetter getter, BooleanSetter setter) {
            this(x, y, width, height, label, getter, setter, null);
        }

        private WaypointRow(int x, int y, int width, int height, String label, BooleanGetter getter, BooleanSetter setter, AxialConfig.WarpWaypointEntry entry) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.label = label;
            this.getter = getter;
            this.setter = setter;
            this.entry = entry;
        }

        boolean contains(double mouseX, double mouseY, int panelBaseY, int panelTargetY) {
            return WaypointSettingsScreen.hit(mouseX, mouseY, this.x, panelBaseY + this.y - panelTargetY, this.width, this.height);
        }

        void toggle() {
            boolean current = this.getter == null ? true : this.getter.get();
            boolean next = !current;
            this.pressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            if (this.setter != null) {
                this.setter.set(next);
            }
        }

        void render(GuiGraphicsExtractor context, int mouseX, int mouseY, Font textRenderer, int panelBaseY, int panelTargetY) {
            boolean hovered = this.contains(mouseX, mouseY, panelBaseY, panelTargetY);
            boolean pressed = System.currentTimeMillis() < this.pressedUntilMs;
            boolean enabled = this.getter == null || this.getter.get();
            int accent = enabled ? -11216998 : -36224;
            AxialUiTheme.drawButton(context, textRenderer, this.x, panelBaseY + this.y - panelTargetY, this.width, this.height, this.label, "", hovered, pressed, accent);
        }
    }

    @FunctionalInterface
    @Environment(value=EnvType.CLIENT)
    private static interface BooleanGetter {
        public boolean get();
    }

    @FunctionalInterface
    @Environment(value=EnvType.CLIENT)
    private static interface BooleanSetter {
        public void set(boolean var1);
    }
}
