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
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.axial.axialutils.client.ArmorHudRenderer;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialHudRenderer;
import org.axial.axialutils.client.AxialUiTheme;
import org.axial.axialutils.client.CpsHudRenderer;
import org.axial.axialutils.client.FissureHighlightTracker;
import org.axial.axialutils.client.HudColorPickerScreen;
import org.axial.axialutils.client.HudTitleRenamerScreen;
import org.axial.axialutils.client.SatchelHudRenderer;
import org.axial.axialutils.client.WaypointSettingsScreen;

@Environment(value=EnvType.CLIENT)
public final class AxialConfigScreen
extends Screen {
    private static final Identifier MENU_LOGO = Identifier.fromNamespaceAndPath((String)"axialutils", (String)"textures/gui/menu_logo.png");
    private static final int MENU_LOGO_WIDTH = 120;
    private static final int MENU_LOGO_HEIGHT = 59;
    private static final int TILE_WIDTH = 144;
    private static final int TILE_HEIGHT = 20;
    private static final int TILE_GAP = 10;
    private static final int PANEL_PADDING = 18;
    private static final int HEADER_HEIGHT = 30;
    private static final int MAIN_PANEL_HEIGHT = 168;
    private static final int SUBMENU_PANEL_HEIGHT = 168;
    private static final int MAIN_SCROLL_STEP = 30;
    private static final int MAIN_SCROLLBAR_WIDTH = 4;
    private static final long BUTTON_PRESS_MS = 140L;
    private static final int BACK_BUTTON_WIDTH = 24;
    private static final int BACK_BUTTON_HEIGHT = 18;
    private static final int COLOR_TILE_HEIGHT = 20;
    private static final int COLOR_EDITOR_HEADER_HEIGHT = 28;
    private static final int COLOR_EDITOR_SECTION_GAP = 8;
    private static final int COLOR_EDITOR_SQUARE = 96;
    private static final int COLOR_EDITOR_HUE_WIDTH = 12;
    private static final int COLOR_EDITOR_HUE_GAP = 8;
    private static final int COLOR_EDITOR_PREVIEW_HEIGHT = 18;
    private static final int COLOR_EDITOR_HEX_HEIGHT = 18;
    private static final int COLOR_EDITOR_HEX_GAP = 4;
    private static final int COLOR_EDITOR_BUTTON_WIDTH = 80;
    private static final int COLOR_EDITOR_BUTTON_HEIGHT = 16;
    private static final int COLOR_EDITOR_TOP_PADDING = 28;
    private static final int COLOR_EDITOR_HEIGHT = 198;
    private static final int NAV_TAB_WIDTH = 52;
    private static final int NAV_TAB_HEIGHT = 18;
    private static final int NAV_ICON_SIZE = 18;
    private static final int NAV_ICON_GAP = 0;
    private static final int NAV_HOVER_LABEL_HEIGHT = 16;
    private static final int NAV_HOVER_LABEL_GAP = 1;
    private static final int NAV_HOVER_LABEL_PAD_X = 8;
    private static final int MOVE_SNAP_DISTANCE = 8;
    private final Screen parent;
    private final Mode mode;
    private final List<MenuTile> tiles = new ArrayList<MenuTile>();
    private final List<OptionRow> optionRows = new ArrayList<OptionRow>();
    private boolean hudColorsExpanded;
    private boolean satchelColorsExpanded;
    private boolean fissureColorsExpanded;
    private boolean cpsColorsExpanded;
    private boolean armorHudColorsExpanded;
    private InlineColorEditor activeColorEditor;
    private int activeColorEditorTopY;
    private int panelTargetY;
    private int panelWidth;
    private int panelHeight;
    private float panelHeightAnimated;
    private int mainMenuContentHeight;
    private int mainMenuScrollOffset;
    private int submenuContentHeight;
    private int submenuScrollOffset;
    private long mainDonePressedUntilMs;
    private float openAnimation = 1.0f;
    private float modsNavHover;
    private float optionsNavHover;
    private float moveNavHover;
    private boolean draggingHud;
    private boolean draggingSatchelsHud;
    private boolean draggingCpsHud;
    private boolean draggingArmorHud;
    private int dragOffsetX;
    private int dragOffsetY;

    public AxialConfigScreen(Screen parent) {
        this(parent, Mode.MAIN);
    }

    public AxialConfigScreen(Screen parent, Mode mode) {
        super(AxialUiTheme.uiText(AxialConfigScreen.titleForMode(mode)));
        this.parent = parent;
        this.mode = mode;
        AxialUiTheme.playMenuOpenSound();
    }

    protected void init() {
        this.openAnimation = 0.0f;
        this.rebuildLayout();
        this.panelHeightAnimated = this.panelHeight;
    }

    public void onClose() {
        AxialConfigManager.save();
        assert (this.minecraft != null);
        this.minecraft.gui.setScreen(this.parent);
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);
        this.openAnimation = Math.min(1.0f, this.openAnimation + deltaTicks * 0.22f);
        Minecraft client = Minecraft.getInstance();
        if (AxialConfigManager.get().showSatchelsHud.booleanValue()) {
            SatchelHudRenderer.renderPreview(context, client, AxialConfigManager.get().satchelsHudX, AxialConfigManager.get().satchelsHudY);
        }
        AxialHudRenderer.renderPreview(context, client, AxialConfigManager.get().hudX, AxialConfigManager.get().hudY);
        if (Boolean.TRUE.equals(AxialConfigManager.get().showCps)) {
            CpsHudRenderer.renderPreview(context, client, AxialConfigManager.get().cpsHudX, AxialConfigManager.get().cpsHudY);
        }
        if (Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud)) {
            ArmorHudRenderer.renderPreview(context, client, AxialConfigManager.get().armorHudX, AxialConfigManager.get().armorHudY);
        }
        if (this.mode == Mode.MOVE) {
            this.renderMoveMode(context, client);
            return;
        }
        this.rebuildLayout();
        float heightBlend = Math.min(1.0f, deltaTicks * 0.24f);
        this.panelHeightAnimated += ((float)this.panelHeight - this.panelHeightAnimated) * heightBlend;
        this.drawPanel(context, mouseX, mouseY, deltaTicks);
        this.drawLogo(context);
    }

    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) {
            return true;
        }
        if (click.button() != 0) {
            return false;
        }
        Minecraft client = Minecraft.getInstance();
        if (this.mode == Mode.MOVE) {
            return this.beginMoveDrag(client, click.x(), click.y());
        }
        int panelBaseY = this.currentPanelBaseY();
        this.rebuildLayout();
        if (this.mode != Mode.MAIN && this.mode != Mode.MOVE && this.backButtonContains(click.x(), click.y(), panelBaseY)) {
            this.openMode(Mode.MAIN);
            return true;
        }
        if (this.handleTopNavClick(click.x(), click.y(), panelBaseY)) {
            return true;
        }
        if (this.mode == Mode.OPTIONS) {
            for (OptionRow row : this.optionRows) {
                if (!row.contains(click.x(), click.y(), panelBaseY)) continue;
                row.activate();
                return true;
            }
        } else {
            int viewportHeight = this.currentViewportHeight();
            int scrollOffset = this.getCurrentScrollOffset();
            for (MenuTile tile : this.tiles) {
                if (!tile.contains(click.x(), click.y(), panelBaseY, scrollOffset, viewportHeight)) continue;
                tile.activate();
                return true;
            }
            if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.mouseClicked(click.x(), click.y(), this.colorEditorX(panelBaseY), this.colorEditorY(panelBaseY))) {
                return true;
            }
        }
        int satchelsHudX = AxialConfigManager.get().satchelsHudX;
        int satchelsHudY = AxialConfigManager.get().satchelsHudY;
        int satchelsHudWidth = SatchelHudRenderer.getWidth(client);
        int satchelsHudHeight = SatchelHudRenderer.getHeight(client);
        if (click.x() >= (double)satchelsHudX && click.x() <= (double)(satchelsHudX + satchelsHudWidth) && click.y() >= (double)satchelsHudY && click.y() <= (double)(satchelsHudY + satchelsHudHeight) && this.canMoveSatchelsHud()) {
            this.draggingSatchelsHud = true;
            this.dragOffsetX = (int)click.x() - satchelsHudX;
            this.dragOffsetY = (int)click.y() - satchelsHudY;
            return true;
        }
        if (Boolean.TRUE.equals(AxialConfigManager.get().showCps)) {
            int cpsHudX = AxialConfigManager.get().cpsHudX;
            int cpsHudY = AxialConfigManager.get().cpsHudY;
            int cpsHudWidth = CpsHudRenderer.getWidth(client);
            int cpsHudHeight = CpsHudRenderer.getHeight(client);
            if (click.x() >= (double)cpsHudX && click.x() <= (double)(cpsHudX + cpsHudWidth) && click.y() >= (double)cpsHudY && click.y() <= (double)(cpsHudY + cpsHudHeight) && this.canMoveCpsHud()) {
                this.draggingCpsHud = true;
                this.dragOffsetX = (int)click.x() - cpsHudX;
                this.dragOffsetY = (int)click.y() - cpsHudY;
                return true;
            }
        }
        if (Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud)) {
            int armorHudX = AxialConfigManager.get().armorHudX;
            int armorHudY = AxialConfigManager.get().armorHudY;
            int armorHudWidth = ArmorHudRenderer.getWidth(client);
            int armorHudHeight = ArmorHudRenderer.getHeight(client);
            if (click.x() >= (double)armorHudX && click.x() <= (double)(armorHudX + armorHudWidth) && click.y() >= (double)armorHudY && click.y() <= (double)(armorHudY + armorHudHeight) && this.canMoveArmorHud()) {
                this.draggingArmorHud = true;
                this.dragOffsetX = (int)click.x() - armorHudX;
                this.dragOffsetY = (int)click.y() - armorHudY;
                return true;
            }
        }
        int hudX = AxialConfigManager.get().hudX;
        int hudY = AxialConfigManager.get().hudY;
        int hudWidth = AxialHudRenderer.getWidth(client);
        int hudHeight = AxialHudRenderer.getHeight(client);
        if (click.x() >= (double)hudX && click.x() <= (double)(hudX + hudWidth) && click.y() >= (double)hudY && click.y() <= (double)(hudY + hudHeight) && this.canMoveInfoHud()) {
            this.draggingHud = true;
            this.dragOffsetX = (int)click.x() - hudX;
            this.dragOffsetY = (int)click.y() - hudY;
            return true;
        }
        return false;
    }

    public boolean mouseDragged(MouseButtonEvent click, double deltaX, double deltaY) {
        Minecraft client = Minecraft.getInstance();
        if (this.mode != Mode.MOVE) {
            int panelBaseY = this.currentPanelBaseY();
            if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.mouseDragged(click.x(), click.y(), this.colorEditorX(panelBaseY), this.colorEditorY(panelBaseY))) {
                return true;
            }
            return super.mouseDragged(click, deltaX, deltaY);
        }
        if (this.draggingSatchelsHud) {
            this.applyMovePosition(client, HudTarget.SATCHELS, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
            return true;
        }
        if (this.draggingCpsHud) {
            this.applyMovePosition(client, HudTarget.CPS, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
            return true;
        }
        if (this.draggingArmorHud) {
            this.applyMovePosition(client, HudTarget.ARMOR, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
            return true;
        }
        if (this.draggingHud) {
            this.applyMovePosition(client, HudTarget.INFO, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
            return true;
        }
        return false;
    }

    public boolean mouseReleased(MouseButtonEvent click) {
        if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.mouseReleased(click.button())) {
            return true;
        }
        if (this.mode == Mode.MOVE && this.draggingSatchelsHud && click.button() == 0) {
            this.draggingSatchelsHud = false;
            AxialConfigManager.save();
            return true;
        }
        if (this.mode == Mode.MOVE && this.draggingCpsHud && click.button() == 0) {
            this.draggingCpsHud = false;
            AxialConfigManager.save();
            return true;
        }
        if (this.mode == Mode.MOVE && this.draggingArmorHud && click.button() == 0) {
            this.draggingArmorHud = false;
            AxialConfigManager.save();
            return true;
        }
        if (this.mode == Mode.MOVE && this.draggingHud && click.button() == 0) {
            this.draggingHud = false;
            AxialConfigManager.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int viewportHeight;
        if (this.mode == Mode.MOVE || this.mode == Mode.OPTIONS) {
            return false;
        }
        int contentHeight = this.currentContentHeight();
        if (contentHeight > (viewportHeight = this.currentViewportHeight())) {
            int maxScroll = Math.max(0, contentHeight - viewportHeight);
            int scrollStep = Math.max(6, 15);
            if (verticalAmount > 0.0) {
                this.setCurrentScrollOffset(this.getCurrentScrollOffset() - scrollStep, maxScroll);
                return true;
            }
            if (verticalAmount < 0.0) {
                this.setCurrentScrollOffset(this.getCurrentScrollOffset() + scrollStep, maxScroll);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean keyPressed(KeyEvent input) {
        if (this.mode == Mode.MOVE && input.isEscape()) {
            this.minecraft.gui.setScreen((Screen)new AxialConfigScreen(this.parent, Mode.MAIN));
            return true;
        }
        if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.keyPressed(input)) {
            return true;
        }
        return super.keyPressed(input);
    }

    public boolean charTyped(CharacterEvent input) {
        if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.charTyped(input)) {
            return true;
        }
        return super.charTyped(input);
    }

    private void rebuildLayout() {
        this.tiles.clear();
        this.optionRows.clear();
        this.activeColorEditorTopY = 0;
        int columns = this.mode == Mode.MAIN ? 3 : 2;
        this.panelWidth = this.mode == Mode.OPTIONS ? 420 : 144 * columns + 10 * (columns - 1) + 36;
        int panelX = (this.width - this.panelWidth) / 2;
        int startX = panelX + 18;
        int yCursor = 30;
        switch (this.mode.ordinal()) {
            case 0: {
                yCursor = this.addButtonRow(startX, yCursor, "HUD", () -> Minecraft.getInstance().gui.setScreen((Screen)new AxialConfigScreen(this, Mode.HUD)), () -> AxialConfigManager.get().hudEnabled, "SATCHEL HELPER", () -> Minecraft.getInstance().gui.setScreen((Screen)new AxialConfigScreen(this, Mode.SATCHEL)), () -> Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud), "WAYPOINT SETTINGS", () -> Minecraft.getInstance().gui.setScreen((Screen)new WaypointSettingsScreen(this)), () -> Boolean.TRUE.equals(AxialConfigManager.get().showMeteorLandingWaypoint));
                yCursor = this.addButtonRow(startX, yCursor, "FULL BRIGHT", () -> {
                    AxialConfigManager.get().fullBrightEnabled = !AxialConfigManager.get().fullBrightEnabled;
                    AxialConfigManager.save();
                }, () -> AxialConfigManager.get().fullBrightEnabled, "SMART MINING", () -> {
                    AxialConfigManager.get().smartMiningEnabled = !AxialConfigManager.get().smartMiningEnabled;
                    AxialConfigManager.save();
                }, () -> AxialConfigManager.get().smartMiningEnabled, "CPS", () -> Minecraft.getInstance().gui.setScreen((Screen)new AxialConfigScreen(this, Mode.CPS)), () -> Boolean.TRUE.equals(AxialConfigManager.get().showCps));
                yCursor = this.addButtonRow(startX, yCursor, "ARMOR HUD", () -> Minecraft.getInstance().gui.setScreen((Screen)new AxialConfigScreen(this, Mode.ARMOR)), () -> Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud), "FISSURE HIGHLIGHTS", () -> Minecraft.getInstance().gui.setScreen((Screen)new AxialConfigScreen(this, Mode.FISSURE)), () -> Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights), "CONTRABAND", () -> {
                    AxialConfigManager.get().showContrabandHighlights = !Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights);
                    AxialConfigManager.save();
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights));
                int bottomRowWidth = 298;
                int bottomRowX = panelX + (this.panelWidth - bottomRowWidth) / 2;
                yCursor = this.addButtonGrid(bottomRowX, yCursor, "SCOREBOARD", () -> {
                    AxialConfigManager.get().showScoreboard = !Boolean.TRUE.equals(AxialConfigManager.get().showScoreboard);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showScoreboard), "WORLD BORDER", () -> {
                    AxialConfigManager.get().showWorldBorderOverlay = !Boolean.TRUE.equals(AxialConfigManager.get().showWorldBorderOverlay);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showWorldBorderOverlay));
                break;
            }
            case 1: {
                this.addOptionRow(startX, yCursor, "RENDER DROPPED ENTITIES", () -> Boolean.TRUE.equals(AxialConfigManager.get().showEntityRendering), value -> {
                    AxialConfigManager.get().showEntityRendering = value;
                });
                this.addOptionRow(startX, yCursor += 30, "PLAYER SHADOWS", () -> Boolean.TRUE.equals(AxialConfigManager.get().showPlayerShadows), value -> {
                    AxialConfigManager.get().showPlayerShadows = value;
                });
                this.addOptionRow(startX, yCursor += 30, "RENDER LIQUID VISUALS", () -> Boolean.TRUE.equals(AxialConfigManager.get().showLiquidRendering), value -> {
                    AxialConfigManager.get().showLiquidRendering = value;
                });
                yCursor += 30;
                break;
            }
            case 3: {
                yCursor = this.addButtonGrid(startX, yCursor, this.hudStateLabel(), () -> {
                    AxialConfigManager.get().hudEnabled = !AxialConfigManager.get().hudEnabled;
                }, () -> AxialConfigManager.get().hudEnabled, "SHOW CHARGE / MIN", () -> {
                    AxialConfigManager.get().showPickaxeChargePerMinute = !AxialConfigManager.get().showPickaxeChargePerMinute;
                }, () -> AxialConfigManager.get().showPickaxeChargePerMinute);
                yCursor = this.addCenteredToggleTile(startX, yCursor, "BOX", () -> Boolean.TRUE.equals(AxialConfigManager.get().showInformationHudBox), value -> {
                    AxialConfigManager.get().showInformationHudBox = value;
                });
                yCursor = this.addCenteredActionTile(startX, yCursor, "TITLE", () -> Minecraft.getInstance().gui.setScreen((Screen)new HudTitleRenamerScreen(this, "INFORMATION HUD", AxialConfigManager.get().informationHudTitleText, "INFORMATION HUD", value -> {
                    AxialConfigManager.get().informationHudTitleText = value;
                })), null);
                yCursor = this.addButtonGrid(startX, yCursor, "SHOW MINING XP / MIN", () -> {
                    AxialConfigManager.get().showMiningXpPerMinute = !AxialConfigManager.get().showMiningXpPerMinute;
                }, () -> AxialConfigManager.get().showMiningXpPerMinute, this.hudColorsExpanded ? "HUD COLORS -" : "HUD COLORS +", () -> {
                    boolean bl = this.hudColorsExpanded = !this.hudColorsExpanded;
                    if (!this.hudColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == ColorGroup.HUD) {
                        this.activeColorEditor = null;
                    }
                }, null);
                if (!this.hudColorsExpanded) break;
                yCursor = this.addColorRows(startX, yCursor, ColorGroup.HUD);
                break;
            }
            case 4: {
                yCursor = this.addButtonGrid(startX, yCursor, this.satchelStateLabel(), () -> {
                    AxialConfigManager.get().showSatchelsHud = !Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud), this.satchelColorsExpanded ? "SATCHEL COLORS -" : "SATCHEL COLORS +", () -> {
                    boolean bl = this.satchelColorsExpanded = !this.satchelColorsExpanded;
                    if (!this.satchelColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == ColorGroup.SATCHEL) {
                        this.activeColorEditor = null;
                    }
                }, null);
                yCursor = this.addCenteredToggleTile(startX, yCursor, "BOX", () -> Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHudBox), value -> {
                    AxialConfigManager.get().showSatchelsHudBox = value;
                });
                yCursor = this.addCenteredActionTile(startX, yCursor, "TITLE", () -> Minecraft.getInstance().gui.setScreen((Screen)new HudTitleRenamerScreen(this, "SATCHEL HUD", AxialConfigManager.get().satchelHudTitleText, "SATCHEL HUD", value -> {
                    AxialConfigManager.get().satchelHudTitleText = value;
                })), null);
                if (!this.satchelColorsExpanded) break;
                yCursor = this.addColorRows(startX, yCursor, ColorGroup.SATCHEL);
                break;
            }
            case 6: {
                yCursor = this.addButtonGrid(startX, yCursor, this.cpsStateLabel(), () -> {
                    AxialConfigManager.get().showCps = !Boolean.TRUE.equals(AxialConfigManager.get().showCps);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showCps), this.cpsColorsExpanded ? "CPS COLORS -" : "CPS COLORS +", () -> {
                    boolean bl = this.cpsColorsExpanded = !this.cpsColorsExpanded;
                    if (!this.cpsColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == ColorGroup.CPS) {
                        this.activeColorEditor = null;
                    }
                }, null);
                yCursor = this.addCenteredToggleTile(startX, yCursor, "BOX", () -> Boolean.TRUE.equals(AxialConfigManager.get().showCpsBox), value -> {
                    AxialConfigManager.get().showCpsBox = value;
                });
                yCursor = this.addCenteredActionTile(startX, yCursor, "TITLE", () -> Minecraft.getInstance().gui.setScreen((Screen)new HudTitleRenamerScreen(this, "CPS HUD", AxialConfigManager.get().cpsHudTitleText, "CPS HUD", value -> {
                    AxialConfigManager.get().cpsHudTitleText = value;
                })), null);
                if (!this.cpsColorsExpanded) break;
                yCursor = this.addColorRows(startX, yCursor, ColorGroup.CPS);
                break;
            }
            case 7: {
                yCursor = this.addButtonGrid(startX, yCursor, this.armorStateLabel(), () -> {
                    AxialConfigManager.get().showArmorHud = !Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud), this.armorHudColorsExpanded ? "ARMOR COLORS -" : "ARMOR COLORS +", () -> {
                    boolean bl = this.armorHudColorsExpanded = !this.armorHudColorsExpanded;
                    if (!this.armorHudColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == ColorGroup.ARMOR) {
                        this.activeColorEditor = null;
                    }
                }, null);
                yCursor = this.addCenteredToggleTile(startX, yCursor, "BOX", () -> Boolean.TRUE.equals(AxialConfigManager.get().showArmorHudBox), value -> {
                    AxialConfigManager.get().showArmorHudBox = value;
                });
                yCursor = this.addCenteredActionTile(startX, yCursor, "TITLE", () -> Minecraft.getInstance().gui.setScreen((Screen)new HudTitleRenamerScreen(this, "ARMOR HUD", AxialConfigManager.get().armorHudTitleText, "ARMOR HUD", value -> {
                    AxialConfigManager.get().armorHudTitleText = value;
                })), null);
                yCursor = this.addCenteredToggleTile(startX, yCursor, "ITEM NAMES", () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowItemNames), value -> {
                    AxialConfigManager.get().armorHudShowItemNames = value;
                });
                yCursor = this.addButtonGrid(startX, yCursor, "HELMET", () -> {
                    AxialConfigManager.get().armorHudShowHelmet = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHelmet);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHelmet), "CHEST", () -> {
                    AxialConfigManager.get().armorHudShowChestplate = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowChestplate);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowChestplate));
                yCursor = this.addButtonGrid(startX, yCursor, "LEGS", () -> {
                    AxialConfigManager.get().armorHudShowLeggings = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowLeggings);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowLeggings), "BOOTS", () -> {
                    AxialConfigManager.get().armorHudShowBoots = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowBoots);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowBoots));
                yCursor = this.addButtonGrid(startX, yCursor, "DURABILITY", () -> {
                    AxialConfigManager.get().armorHudShowDurability = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowDurability);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowDurability), this.durabilityModeLabel(), () -> {
                    AxialConfigManager.get().armorHudDurabilityPercent = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudDurabilityPercent);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudDurabilityPercent));
                yCursor = this.addCenteredActionTile(startX, yCursor, "HELD ITEM", () -> {
                    AxialConfigManager.get().armorHudShowHeldItem = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHeldItem);
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHeldItem));
                if (!this.armorHudColorsExpanded) break;
                yCursor = this.addColorRows(startX, yCursor, ColorGroup.ARMOR);
                break;
            }
            case 2: {
                this.panelWidth = 0;
                this.panelHeight = 0;
                break;
            }
            case 5: {
                yCursor = this.addButtonGrid(startX, yCursor, this.fissureStateLabel(), () -> {
                    boolean enabled = !Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights);
                    AxialConfigManager.get().showFissureHighlights = enabled;
                    if (!enabled) {
                        FissureHighlightTracker.clear();
                    }
                }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights), this.fissureColorsExpanded ? "FISSURE COLORS -" : "FISSURE COLORS +", () -> {
                    boolean bl = this.fissureColorsExpanded = !this.fissureColorsExpanded;
                    if (!this.fissureColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == ColorGroup.FISSURE) {
                        this.activeColorEditor = null;
                    }
                }, null);
                if (!this.fissureColorsExpanded) break;
                yCursor = this.addColorRows(startX, yCursor, ColorGroup.FISSURE);
            }
        }
        int baseHeight = yCursor + 18;
        if (this.mode == Mode.MAIN) {
            this.panelHeight = 168;
            this.mainMenuContentHeight = baseHeight;
            int maxScroll = Math.max(0, this.mainMenuContentHeight - 168);
            this.mainMenuScrollOffset = Mth.clamp((int)this.mainMenuScrollOffset, (int)0, (int)maxScroll);
        } else if (this.mode == Mode.OPTIONS) {
            this.panelHeight = Math.min(this.height - 32, Math.max(48, baseHeight));
            this.submenuContentHeight = baseHeight;
            this.submenuScrollOffset = 0;
            this.mainMenuContentHeight = 0;
            this.mainMenuScrollOffset = 0;
        } else {
            this.panelHeight = Math.min(this.height - 32, Math.max(48, baseHeight));
            this.submenuContentHeight = baseHeight;
            int maxScroll = Math.max(0, this.submenuContentHeight - this.panelHeight);
            this.submenuScrollOffset = Mth.clamp((int)this.submenuScrollOffset, (int)0, (int)maxScroll);
            this.mainMenuContentHeight = 0;
            this.mainMenuScrollOffset = 0;
        }
        this.panelTargetY = (this.height - this.panelHeight) / 2;
        if (this.activeColorEditor != null && !this.activeColorEditor.appliesTo(this.mode)) {
            this.activeColorEditor = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawPanel(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        int panelBaseY = this.currentPanelBaseY();
        int panelX = (this.width - this.panelWidth) / 2;
        AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
        AxialUiTheme.drawPanel(context, panelX, panelBaseY, this.panelWidth, this.panelHeight);
        context.centeredText(this.font, this.title, panelX + this.panelWidth / 2, panelBaseY + 10, -525313);
        if (this.mode != Mode.MAIN && this.mode != Mode.MOVE) {
            this.drawBackButton(context, mouseX, mouseY, panelX, panelBaseY);
        }
        this.drawTopNav(context, mouseX, mouseY, panelX, panelBaseY, deltaTicks);
        context.enableScissor(panelX, panelBaseY + 30, panelX + this.panelWidth, panelBaseY + this.panelHeight - 18);
        try {
            if (this.mode == Mode.OPTIONS) {
                for (OptionRow row : this.optionRows) {
                    row.render(context, mouseX, mouseY, this.font, panelBaseY);
                }
            } else {
                int scrollOffset = this.getCurrentScrollOffset();
                int viewportHeight = this.currentViewportHeight();
                for (MenuTile tile : this.tiles) {
                    tile.render(context, mouseX, mouseY, this.font, panelBaseY, scrollOffset, viewportHeight);
                }
                if (this.currentContentHeight() > this.currentViewportHeight()) {
                    this.drawScrollBar(context, panelX, panelBaseY);
                }
                if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.isVisible()) {
                    this.activeColorEditor.render(context, mouseX, mouseY, this.colorEditorX(panelBaseY), this.colorEditorY(panelBaseY));
                }
            }
        }
        finally {
            context.disableScissor();
        }
    }

    private void drawTopNav(GuiGraphicsExtractor context, int mouseX, int mouseY, int panelX, int panelBaseY, float deltaTicks) {
        int startX;
        if (this.mode != Mode.MAIN) {
            return;
        }
        float hoverBlend = Math.min(1.0f, deltaTicks * 0.55f);
        this.modsNavHover = this.animateHover(this.modsNavHover, this.navButtonHoverTarget(mouseX, mouseY, panelX, panelBaseY, NavTab.MODS), hoverBlend);
        this.optionsNavHover = this.animateHover(this.optionsNavHover, this.navButtonHoverTarget(mouseX, mouseY, panelX, panelBaseY, NavTab.OPTIONS), hoverBlend);
        this.moveNavHover = this.animateHover(this.moveNavHover, this.navButtonHoverTarget(mouseX, mouseY, panelX, panelBaseY, NavTab.MOVE), hoverBlend);
        int buttonY = Math.max(6, panelBaseY - 18);
        int rowWidth = 156;
        int modsX = startX = panelX + (this.panelWidth - rowWidth) / 2;
        int optionsX = modsX + 52;
        int moveX = optionsX + 52;
        this.drawNavButton(context, mouseX, mouseY, modsX, buttonY, 52, NavTab.MODS, this.mode == Mode.MAIN, this.modsNavHover);
        this.drawNavButton(context, mouseX, mouseY, optionsX, buttonY, 52, NavTab.OPTIONS, this.mode == Mode.OPTIONS, this.optionsNavHover);
        this.drawNavButton(context, mouseX, mouseY, moveX, buttonY, 52, NavTab.MOVE, false, this.moveNavHover);
    }

    private void drawNavButton(GuiGraphicsExtractor context, int mouseX, int mouseY, int x, int y, int width, NavTab tab, boolean active, float hoverAnimation) {
        boolean hovered = this.navButtonContains(mouseX, mouseY, x, y, width, 18);
        int accent = active ? -11216998 : -4625409;
        AxialUiTheme.drawIconButton(context, x, y, width, 18, hovered, false, accent);
        this.drawNavIcon(context, x, y, width, 18, tab);
        this.drawNavHoverLabel(context, mouseX, mouseY, x, y, width, tab, hoverAnimation);
    }

    private void drawNavIcon(GuiGraphicsExtractor context, int x, int y, int width, int height, NavTab tab) {
        int left = x + (width - 10) / 2;
        int top = y + (height - 10) / 2;
        int color = -1379585;
        switch (tab.ordinal()) {
            case 0: {
                context.fill(left, top, left + 2, top + 10, color);
                context.fill(left + 4, top, left + 6, top + 10, color);
                context.fill(left + 8, top, left + 10, top + 10, color);
                break;
            }
            case 1: {
                context.fill(left + 4, top + 4, left + 6, top + 6, color);
                context.fill(left + 2, top + 4, left + 4, top + 6, color);
                context.fill(left + 6, top + 4, left + 8, top + 6, color);
                context.fill(left + 4, top + 2, left + 6, top + 4, color);
                context.fill(left + 4, top + 6, left + 6, top + 8, color);
                context.fill(left + 1, top + 1, left + 3, top + 3, color);
                context.fill(left + 7, top + 1, left + 9, top + 3, color);
                context.fill(left + 1, top + 7, left + 3, top + 9, color);
                context.fill(left + 7, top + 7, left + 9, top + 9, color);
                break;
            }
            case 2: {
                context.fill(left + 4, top + 1, left + 6, top + 4, color);
                context.fill(left + 4, top + 7, left + 6, top + 10, color);
                context.fill(left + 1, top + 4, left + 4, top + 6, color);
                context.fill(left + 7, top + 4, left + 10, top + 6, color);
                context.fill(left + 3, top + 0, left + 7, top + 2, color);
                context.fill(left + 3, top + 9, left + 7, top + 11, color);
                context.fill(left + 0, top + 3, left + 2, top + 7, color);
                context.fill(left + 9, top + 3, left + 11, top + 7, color);
            }
        }
    }

    private void drawNavHoverLabel(GuiGraphicsExtractor context, int mouseX, int mouseY, int x, int y, int width, NavTab tab, float hoverAnimation) {
        if (hoverAnimation <= 0.01f) {
            return;
        }
        String label = switch (tab.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "MODS";
            case 1 -> "OPTIONS";
            case 2 -> "MOVE ELEMENTS";
        };
        Component labelText = AxialUiTheme.uiText(label);
        int labelWidth = this.font.width((FormattedText)labelText);
        int boxWidth = Math.max(width, labelWidth + 16);
        int boxX = x + (width - boxWidth) / 2;
        int boxTop = y + 18 + 1;
        int animatedHeight = Math.max(1, Math.round(16.0f * hoverAnimation));
        int boxBottom = boxTop + animatedHeight;
        context.fill(boxX, boxTop, boxX + boxWidth, boxBottom, -803729622);
        context.fill(boxX + 1, boxTop + 1, boxX + boxWidth - 1, boxTop + 2, 0x22FFFFFF);
        context.outline(boxX, boxTop, boxWidth, animatedHeight, -1064612353);
        if (animatedHeight >= 16) {
            int textX = boxX + (boxWidth - labelWidth) / 2;
            int textY = boxTop + 4;
            context.text(this.font, labelText, textX, textY, -525313);
        }
    }

    private boolean navButtonContains(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= (double)x && mouseX <= (double)(x + width) && mouseY >= (double)y && mouseY <= (double)(y + height);
    }

    private boolean navButtonContains(double mouseX, double mouseY, int x, int y) {
        return this.navButtonContains(mouseX, mouseY, x, y, 18, 18);
    }

    private boolean handleTopNavClick(double mouseX, double mouseY, int panelBaseY) {
        int startX;
        if (this.mode != Mode.MAIN) {
            return false;
        }
        int panelX = (this.width - this.panelWidth) / 2;
        int buttonY = Math.max(6, panelBaseY - 18);
        int modsX = startX = panelX + (this.panelWidth - 156) / 2;
        int optionsX = modsX + 52;
        int moveX = optionsX + 52;
        if (this.navButtonContains(mouseX, mouseY, modsX, buttonY, 52, 18)) {
            this.openMode(Mode.MAIN);
            return true;
        }
        if (this.navButtonContains(mouseX, mouseY, optionsX, buttonY, 52, 18)) {
            this.openMode(Mode.OPTIONS);
            return true;
        }
        if (this.navButtonContains(mouseX, mouseY, moveX, buttonY, 52, 18)) {
            this.openMode(Mode.MOVE);
            return true;
        }
        return false;
    }

    private void drawBackButton(GuiGraphicsExtractor context, int mouseX, int mouseY, int panelX, int panelBaseY) {
        int x = panelX + 18;
        int y = panelBaseY + 6;
        boolean hovered = this.navButtonContains(mouseX, mouseY, x, y, 24, 18);
        AxialUiTheme.drawIconButton(context, x, y, 24, 18, hovered, false, -4625409);
        int color = -1379585;
        int centerX = x + 12;
        int centerY = y + 9;
        context.fill(centerX - 4, centerY - 1, centerX + 2, centerY + 1, color);
        context.fill(centerX - 4, centerY - 3, centerX - 2, centerY + 3, color);
        context.fill(centerX - 6, centerY - 2, centerX - 4, centerY + 2, color);
    }

    private boolean backButtonContains(double mouseX, double mouseY, int panelBaseY) {
        int panelX = (this.width - this.panelWidth) / 2;
        int x = panelX + 18;
        int y = panelBaseY + 6;
        return this.navButtonContains(mouseX, mouseY, x, y, 24, 18);
    }

    private float animateHover(float current, boolean hovered, float step) {
        float target = hovered ? 1.0f : 0.0f;
        return current + (target - current) * Math.min(1.0f, Math.max(0.0f, step));
    }

    private boolean navButtonHoverTarget(double mouseX, double mouseY, int panelX, int panelBaseY, NavTab tab) {
        int startX;
        int buttonY = Math.max(6, panelBaseY - 18);
        int modsX = startX = panelX + (this.panelWidth - 156) / 2;
        int optionsX = modsX + 52;
        int moveX = optionsX + 52;
        int x = switch (tab.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> modsX;
            case 1 -> optionsX;
            case 2 -> moveX;
        };
        return this.navButtonContains(mouseX, mouseY, x, buttonY, 52, 18);
    }

    private boolean canMoveInfoHud() {
        return this.mode == Mode.MOVE;
    }

    private boolean canMoveSatchelsHud() {
        return this.mode == Mode.MOVE;
    }

    private boolean canMoveCpsHud() {
        return this.mode == Mode.MOVE;
    }

    private boolean canMoveArmorHud() {
        return this.mode == Mode.MOVE;
    }

    private void openMode(Mode target) {
        if (this.mode == target) {
            return;
        }
        assert (this.minecraft != null);
        this.minecraft.gui.setScreen((Screen)new AxialConfigScreen(this.parent, target));
    }

    private boolean beginMoveDrag(Minecraft client, double mouseX, double mouseY) {
        int satchelsHudX = AxialConfigManager.get().satchelsHudX;
        int satchelsHudY = AxialConfigManager.get().satchelsHudY;
        int satchelsHudWidth = SatchelHudRenderer.getWidth(client);
        int satchelsHudHeight = SatchelHudRenderer.getHeight(client);
        if (mouseX >= (double)satchelsHudX && mouseX <= (double)(satchelsHudX + satchelsHudWidth) && mouseY >= (double)satchelsHudY && mouseY <= (double)(satchelsHudY + satchelsHudHeight) && Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud)) {
            this.draggingSatchelsHud = true;
            this.dragOffsetX = (int)mouseX - satchelsHudX;
            this.dragOffsetY = (int)mouseY - satchelsHudY;
            return true;
        }
        if (Boolean.TRUE.equals(AxialConfigManager.get().showCps)) {
            int cpsHudX = AxialConfigManager.get().cpsHudX;
            int cpsHudY = AxialConfigManager.get().cpsHudY;
            int cpsHudWidth = CpsHudRenderer.getWidth(client);
            int cpsHudHeight = CpsHudRenderer.getHeight(client);
            if (mouseX >= (double)cpsHudX && mouseX <= (double)(cpsHudX + cpsHudWidth) && mouseY >= (double)cpsHudY && mouseY <= (double)(cpsHudY + cpsHudHeight)) {
                this.draggingCpsHud = true;
                this.dragOffsetX = (int)mouseX - cpsHudX;
                this.dragOffsetY = (int)mouseY - cpsHudY;
                return true;
            }
        }
        if (Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud)) {
            int armorHudX = AxialConfigManager.get().armorHudX;
            int armorHudY = AxialConfigManager.get().armorHudY;
            int armorHudWidth = ArmorHudRenderer.getWidth(client);
            int armorHudHeight = ArmorHudRenderer.getHeight(client);
            if (mouseX >= (double)armorHudX && mouseX <= (double)(armorHudX + armorHudWidth) && mouseY >= (double)armorHudY && mouseY <= (double)(armorHudY + armorHudHeight)) {
                this.draggingArmorHud = true;
                this.dragOffsetX = (int)mouseX - armorHudX;
                this.dragOffsetY = (int)mouseY - armorHudY;
                return true;
            }
        }
        if (AxialConfigManager.get().hudEnabled) {
            int hudX = AxialConfigManager.get().hudX;
            int hudY = AxialConfigManager.get().hudY;
            int hudWidth = AxialHudRenderer.getWidth(client);
            int hudHeight = AxialHudRenderer.getHeight(client);
            if (mouseX >= (double)hudX && mouseX <= (double)(hudX + hudWidth) && mouseY >= (double)hudY && mouseY <= (double)(hudY + hudHeight)) {
                this.draggingHud = true;
                this.dragOffsetX = (int)mouseX - hudX;
                this.dragOffsetY = (int)mouseY - hudY;
                return true;
            }
        }
        return false;
    }

    private void drawLogo(GuiGraphicsExtractor context) {
        if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.isVisible()) {
            return;
        }
        if (this.mode == Mode.MOVE) {
            int logoX = (this.width - 120) / 2;
            int logoY = (this.height - 59) / 2;
            context.blit(RenderPipelines.GUI_TEXTURED, MENU_LOGO, logoX, logoY, 0.0f, 0.0f, 120, 59, 120, 59);
            return;
        }
        int logoX = (this.width - 120) / 2;
        int logoY = Math.max(6, this.currentPanelBaseY() - 59 - 18);
        context.blit(RenderPipelines.GUI_TEXTURED, MENU_LOGO, logoX, logoY, 0.0f, 0.0f, 120, 59, 120, 59);
    }

    private void renderMoveMode(GuiGraphicsExtractor context, Minecraft client) {
        AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
        this.drawMoveGuides(context);
        this.drawCenteredMoveLogo(context);
    }

    private void drawMoveGuides(GuiGraphicsExtractor context) {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        context.fill(centerX, 0, centerX + 1, this.height, -16777216);
        context.fill(0, centerY, this.width, centerY + 1, -16777216);
    }

    private void drawCenteredMoveLogo(GuiGraphicsExtractor context) {
        int logoX = (this.width - 120) / 2;
        int logoY = (this.height - 59) / 2;
        context.blit(RenderPipelines.GUI_TEXTURED, MENU_LOGO, logoX, logoY, 0.0f, 0.0f, 120, 59, 120, 59);
    }

    private void addToggleTile(int x, int y, String label, BooleanSupplier getter, BooleanConsumer setter) {
        this.tiles.add(new MenuTile(x, y, 144, 20, label, MenuTile.Kind.TOGGLE, getter, setter, null, null, null, null, null, null));
    }

    private void addOptionRow(int x, int y, String label, BooleanSupplier getter, BooleanConsumer setter) {
        this.optionRows.add(new OptionRow(x, y, this.panelWidth - 36, label, getter, setter));
    }

    private void addColorOptionRow(int x, int y, String label, ColorGetter getter, ColorSetter setter) {
        this.optionRows.add(new OptionRow(x, y, this.panelWidth - 36, label, getter, setter));
    }

    private void addActionTile(int x, int y, String label, Runnable action, BooleanSupplier accentGetter) {
        this.tiles.add(new MenuTile(x, y, 144, 20, label, MenuTile.Kind.ACTION, null, null, action, accentGetter, null, null, null, null));
    }

    private int addWideActionTile(int x, int y, String label, Runnable action, BooleanSupplier accentGetter) {
        int fullWidth = 452;
        this.tiles.add(new MenuTile(x, y, fullWidth, 20, label, MenuTile.Kind.ACTION, null, null, action, accentGetter, null, null, null, null));
        return y + 20 + 10;
    }

    private int addCenteredActionTile(int startX, int y, String label, Runnable action, BooleanSupplier accentGetter) {
        this.addActionTile(startX + 144 + 10, y, label, action, accentGetter);
        return y + 20 + 10;
    }

    private int addCenteredToggleTile(int startX, int y, String label, BooleanSupplier getter, BooleanConsumer setter) {
        this.addToggleTile(startX + 144 + 10, y, label, getter, setter);
        return y + 20 + 10;
    }

    private int addButtonGrid(int startX, int startY, String leftLabel, Runnable leftAction, BooleanSupplier leftAccentGetter, String rightLabel, Runnable rightAction, BooleanSupplier rightAccentGetter) {
        this.addActionTile(startX, startY, leftLabel, leftAction, leftAccentGetter);
        this.addActionTile(startX + 144 + 10, startY, rightLabel, rightAction, rightAccentGetter);
        return startY + 20 + 10;
    }

    private int addButtonRow(int startX, int startY, String firstLabel, Runnable firstAction, BooleanSupplier firstAccentGetter, String secondLabel, Runnable secondAction, BooleanSupplier secondAccentGetter, String thirdLabel, Runnable thirdAction, BooleanSupplier thirdAccentGetter) {
        this.addActionTile(startX, startY, firstLabel, firstAction, firstAccentGetter);
        this.addActionTile(startX + 144 + 10, startY, secondLabel, secondAction, secondAccentGetter);
        this.addActionTile(startX + 308, startY, thirdLabel, thirdAction, thirdAccentGetter);
        return startY + 20 + 10;
    }

    private int addColorRows(int startX, int startY, ColorGroup group) {
        int fullWidth = this.panelWidth - 36;
        int y = startY;
        if (group == ColorGroup.HUD) {
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.HUD_INFO_TITLE, "INFO TITLE", () -> AxialConfigManager.get().informationHudTitleColor, value -> {
                AxialConfigManager.get().informationHudTitleColor = value;
            });
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.HUD_CHARGE_MIN, "CHARGE / MIN", () -> AxialConfigManager.get().informationHudChargeColor, value -> {
                AxialConfigManager.get().informationHudChargeColor = value;
            });
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.HUD_XP_MIN, "XP / MIN", () -> AxialConfigManager.get().informationHudXpColor, value -> {
                AxialConfigManager.get().informationHudXpColor = value;
            });
        } else if (group == ColorGroup.FISSURE) {
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.FISSURE_DISPLAY, "FISSURE", () -> AxialConfigManager.get().fissureHighlightColor, value -> {
                AxialConfigManager.get().fissureHighlightColor = value;
            });
        } else if (group == ColorGroup.CPS) {
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.CPS_TITLE, "TITLE", () -> AxialConfigManager.get().cpsHudTitleColor, value -> {
                AxialConfigManager.get().cpsHudTitleColor = value;
            });
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.CPS_DISPLAY, "CPS", () -> AxialConfigManager.get().cpsHudColor, value -> {
                AxialConfigManager.get().cpsHudColor = value;
            });
        } else if (group == ColorGroup.ARMOR) {
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.ARMOR_DISPLAY, "ARMOR", () -> AxialConfigManager.get().armorHudColor, value -> {
                AxialConfigManager.get().armorHudColor = value;
            });
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.ARMOR_DURABILITY, "DURABILITY", () -> AxialConfigManager.get().armorHudDurabilityColor, value -> {
                AxialConfigManager.get().armorHudDurabilityColor = value;
            });
        } else {
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.SATCHEL_TITLE, "SATCHEL TITLE", () -> AxialConfigManager.get().satchelHudTitleColor, value -> {
                AxialConfigManager.get().satchelHudTitleColor = value;
            });
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.SATCHEL_COUNT, "SATCHEL COUNT", () -> AxialConfigManager.get().satchelHudCountColor, value -> {
                AxialConfigManager.get().satchelHudCountColor = value;
            });
            y = this.addColorRow(startX, y, fullWidth, group, ColorTarget.SATCHEL_EMPTY, "SATCHEL EMPTY", () -> AxialConfigManager.get().satchelHudEmptyColor, value -> {
                AxialConfigManager.get().satchelHudEmptyColor = value;
            });
        }
        return y;
    }

    private void addColorTile(int x, int y, int width, String label, ColorGroup group, ColorTarget target, ColorGetter getter, ColorSetter setter) {
        this.tiles.add(new MenuTile(x, y, width, 20, label, MenuTile.Kind.COLOR, null, null, null, null, getter, setter, group, target));
    }

    private int addColorRow(int startX, int y, int width, ColorGroup group, ColorTarget target, String label, ColorGetter getter, ColorSetter setter) {
        this.addColorTile(startX, y, width, label, group, target, getter, setter);
        int nextY = y + 20 + 10;
        if (this.shouldPlaceEditorAfter(group, target)) {
            this.activeColorEditorTopY = nextY;
            nextY += 208;
        }
        return nextY;
    }

    private boolean shouldPlaceEditorAfter(ColorGroup group, ColorTarget target) {
        return this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.isVisible() && this.activeColorEditor.group == group && this.activeColorEditor.target == target;
    }

    private int colorEditorX(int panelBaseY) {
        return (this.width - this.panelWidth) / 2 + 18;
    }

    private int colorEditorY(int panelBaseY) {
        return panelBaseY + this.activeColorEditorTopY - this.getCurrentScrollOffset();
    }

    private String hudStateLabel() {
        return AxialConfigManager.get().hudEnabled ? "ENABLED" : "DISABLED";
    }

    private String satchelStateLabel() {
        return Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud) ? "ENABLED" : "DISABLED";
    }

    private String fissureStateLabel() {
        return Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights) ? "ENABLED" : "DISABLED";
    }

    private String contrabandStateLabel() {
        return Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights) ? "ENABLED" : "DISABLED";
    }

    private String scoreboardStateLabel() {
        return Boolean.TRUE.equals(AxialConfigManager.get().showScoreboard) ? "ENABLED" : "DISABLED";
    }

    private String fullBrightStateLabel() {
        return AxialConfigManager.get().fullBrightEnabled ? "ENABLED" : "DISABLED";
    }

    private String cpsStateLabel() {
        return Boolean.TRUE.equals(AxialConfigManager.get().showCps) ? "ENABLED" : "DISABLED";
    }

    private String armorStateLabel() {
        return Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud) ? "ENABLED" : "DISABLED";
    }

    private String durabilityModeLabel() {
        return Boolean.TRUE.equals(AxialConfigManager.get().armorHudDurabilityPercent) ? "PERCENT" : "NUMBER";
    }

    private int visiblePanelOffset() {
        return Math.round((1.0f - AxialConfigScreen.easeOutCubic(this.openAnimation)) * (float)(this.height - this.panelTargetY));
    }

    private int currentContentHeight() {
        if (this.mode == Mode.MAIN) {
            return this.mainMenuContentHeight;
        }
        if (this.mode == Mode.OPTIONS) {
            return 30 + this.optionRows.size() * 30 + 18;
        }
        return this.submenuContentHeight;
    }

    private int currentViewportHeight() {
        return Math.round(this.panelHeightAnimated);
    }

    private int getCurrentScrollOffset() {
        return this.mode == Mode.MAIN ? this.mainMenuScrollOffset : this.submenuScrollOffset;
    }

    private void setCurrentScrollOffset(int value, int maxScroll) {
        int clamped = Mth.clamp((int)value, (int)0, (int)maxScroll);
        if (this.mode == Mode.MAIN) {
            this.mainMenuScrollOffset = clamped;
        } else {
            this.submenuScrollOffset = clamped;
        }
    }

    private void scrollCurrentToEnd() {
        if (this.mode == Mode.MAIN) {
            this.mainMenuScrollOffset = Integer.MAX_VALUE;
        } else {
            this.submenuScrollOffset = Integer.MAX_VALUE;
        }
    }

    private void drawScrollBar(GuiGraphicsExtractor context, int panelX, int panelBaseY) {
        int viewportTop = panelBaseY + 30;
        int viewportBottom = panelBaseY + this.currentViewportHeight() - 18;
        int viewportHeight = viewportBottom - viewportTop;
        int contentHeight = Math.max(viewportHeight + 1, this.currentContentHeight() - 30 - 18);
        int maxScroll = Math.max(1, contentHeight - viewportHeight);
        int trackX = panelX + this.panelWidth - 4 - 8;
        int trackY = viewportTop;
        int trackHeight = viewportHeight;
        int thumbHeight = Math.max(18, Math.round((float)trackHeight * ((float)trackHeight / (float)contentHeight)));
        int thumbTravel = Math.max(1, trackHeight - thumbHeight);
        int thumbY = trackY + Math.round((float)this.getCurrentScrollOffset() / (float)maxScroll * (float)thumbTravel);
        context.fill(trackX, trackY, trackX + 4, trackY + trackHeight, 0x2AFFFFFF);
        context.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, -1598460929);
    }

    private static float easeOutCubic(float value) {
        float inverse = 1.0f - Mth.clamp((float)value, (float)0.0f, (float)1.0f);
        return 1.0f - inverse * inverse * inverse;
    }

    private int currentPanelBaseY() {
        return Math.round(((float)this.height - this.panelHeightAnimated) / 2.0f) + this.visiblePanelOffset();
    }

    private void applyMovePosition(Minecraft client, HudTarget target, int desiredX, int desiredY) {
        switch (target.ordinal()) {
            case 0: {
                int maxX = Math.max(0, this.width - AxialHudRenderer.getWidth(client));
                int maxY = Math.max(0, this.height - AxialHudRenderer.getHeight(client));
                AxialConfigManager.get().hudX = this.snapPositionX(desiredX, AxialHudRenderer.getWidth(client), maxX);
                AxialConfigManager.get().hudY = this.snapPositionY(desiredY, AxialHudRenderer.getHeight(client), maxY);
                break;
            }
            case 1: {
                int maxX = Math.max(0, this.width - SatchelHudRenderer.getWidth(client));
                int maxY = Math.max(0, this.height - SatchelHudRenderer.getHeight(client));
                AxialConfigManager.get().satchelsHudX = this.snapPositionX(desiredX, SatchelHudRenderer.getWidth(client), maxX);
                AxialConfigManager.get().satchelsHudY = this.snapPositionY(desiredY, SatchelHudRenderer.getHeight(client), maxY);
                break;
            }
            case 2: {
                int maxX = Math.max(0, this.width - CpsHudRenderer.getWidth(client));
                int maxY = Math.max(0, this.height - CpsHudRenderer.getHeight(client));
                AxialConfigManager.get().cpsHudX = this.snapPositionX(desiredX, CpsHudRenderer.getWidth(client), maxX);
                AxialConfigManager.get().cpsHudY = this.snapPositionY(desiredY, CpsHudRenderer.getHeight(client), maxY);
                break;
            }
            case 3: {
                int maxX = Math.max(0, this.width - ArmorHudRenderer.getWidth(client));
                int maxY = Math.max(0, this.height - ArmorHudRenderer.getHeight(client));
                AxialConfigManager.get().armorHudX = this.snapPositionX(desiredX, ArmorHudRenderer.getWidth(client), maxX);
                AxialConfigManager.get().armorHudY = this.snapPositionY(desiredY, ArmorHudRenderer.getHeight(client), maxY);
            }
        }
    }

    private int snapPositionX(int desired, int elementSize, int maxValue) {
        int snapped = desired;
        float elementCenter = (float)desired + (float)elementSize / 2.0f;
        int centerLine = this.width / 2;
        if (Math.abs(elementCenter - (float)centerLine) <= 8.0f) {
            snapped = Math.round((float)centerLine - (float)elementSize / 2.0f);
        }
        return Mth.clamp((int)snapped, (int)0, (int)maxValue);
    }

    private int snapPositionY(int desired, int elementSize, int maxValue) {
        int snapped = desired;
        float elementCenter = (float)desired + (float)elementSize / 2.0f;
        int centerLine = this.height / 2;
        if (Math.abs(elementCenter - (float)centerLine) <= 8.0f) {
            snapped = Math.round((float)centerLine - (float)elementSize / 2.0f);
        }
        return Mth.clamp((int)snapped, (int)0, (int)maxValue);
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

    private static String titleForMode(Mode mode) {
        return switch (mode.ordinal()) {
            case 0 -> "MODS";
            case 1 -> "OPTIONS";
            case 2 -> "MOVE";
            case 3 -> "HUD";
            case 4 -> "SATCHEL HELPER";
            case 5 -> "FISSURE HIGHLIGHTS";
            case 6 -> "CPS";
            case 7 -> "ARMOR HUD";
            default -> "MOD NAVIGATION";
        };
    }

    @Environment(value=EnvType.CLIENT)
    static enum Mode {
        MAIN,
        OPTIONS,
        MOVE,
        HUD,
        SATCHEL,
        FISSURE,
        CPS,
        ARMOR;

    }

    @Environment(value=EnvType.CLIENT)
    private final class OptionRow {
        private final Kind kind;
        private final int x;
        private final int y;
        private final int width;
        private final String label;
        private final BooleanSupplier getter;
        private final BooleanConsumer setter;
        private final ColorGetter colorGetter;
        private final ColorSetter colorSetter;
        private long pressedUntilMs;

        private OptionRow(int x, int y, int width, String label, BooleanSupplier getter, BooleanConsumer setter) {
            this.kind = Kind.TOGGLE;
            this.x = x;
            this.y = y;
            this.width = width;
            this.label = label;
            this.getter = getter;
            this.setter = setter;
            this.colorGetter = null;
            this.colorSetter = null;
        }

        private OptionRow(int x, int y, int width, String label, ColorGetter colorGetter, ColorSetter colorSetter) {
            this.kind = Kind.COLOR;
            this.x = x;
            this.y = y;
            this.width = width;
            this.label = label;
            this.getter = null;
            this.setter = null;
            this.colorGetter = colorGetter;
            this.colorSetter = colorSetter;
        }

        boolean contains(double mouseX, double mouseY, int panelBaseY) {
            int drawY = panelBaseY + this.y;
            return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)drawY && mouseY <= (double)(drawY + 20);
        }

        void activate() {
            this.pressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            if (this.kind == Kind.TOGGLE) {
                this.setter.accept(!this.getter.getAsBoolean());
                AxialConfigManager.save();
                return;
            }
            Minecraft.getInstance().gui.setScreen((Screen)new HudColorPickerScreen(AxialConfigScreen.this, this.label, this.colorGetter.get(), value -> {
                this.colorSetter.set(value);
                AxialConfigManager.save();
            }));
        }

        void render(GuiGraphicsExtractor context, int mouseX, int mouseY, Font textRenderer, int panelBaseY) {
            boolean pressed;
            int drawY = panelBaseY + this.y;
            boolean hovered = this.contains(mouseX, mouseY, panelBaseY);
            boolean bl = pressed = System.currentTimeMillis() < this.pressedUntilMs;
            if (this.kind == Kind.TOGGLE) {
                int buttonX = this.x;
                int buttonY = drawY + 1;
                int accent = this.getter.getAsBoolean() ? -11216998 : -36224;
                AxialUiTheme.drawIconButton(context, buttonX, buttonY, 16, hovered, pressed, accent);
                int textY = drawY + 6;
                context.text(textRenderer, AxialUiTheme.uiText(this.label), this.x + 24, textY, -3745550);
                return;
            }
            int swatchSize = 18;
            int swatchX = this.x + this.width - swatchSize;
            int swatchY = drawY + 1;
            int accent = -4625409;
            AxialUiTheme.drawIconButton(context, swatchX, swatchY, swatchSize, hovered, pressed, accent);
            context.fill(swatchX + 3, swatchY + 3, swatchX + swatchSize - 3, swatchY + swatchSize - 3, this.colorGetter.get());
            int textY = drawY + 6;
            context.text(textRenderer, AxialUiTheme.uiText(this.label), this.x + 24, textY, -3745550);
        }

        @Environment(value=EnvType.CLIENT)
        private static enum Kind {
            TOGGLE,
            COLOR;

        }
    }

    @Environment(value=EnvType.CLIENT)
    private final class MenuTile {
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final String label;
        private final Kind kind;
        private final BooleanSupplier toggleGetter;
        private final BooleanConsumer toggleSetter;
        private final Runnable action;
        private final BooleanSupplier accentGetter;
        private final ColorGetter colorGetter;
        private final ColorSetter colorSetter;
        private final ColorGroup colorGroup;
        private final ColorTarget colorTarget;
        private long pressedUntilMs;

        private MenuTile(int x, int y, int width, int height, String label, Kind kind, BooleanSupplier toggleGetter, BooleanConsumer toggleSetter, Runnable action, BooleanSupplier accentGetter, ColorGetter colorGetter, ColorSetter colorSetter, ColorGroup colorGroup, ColorTarget colorTarget) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.label = label;
            this.kind = kind;
            this.toggleGetter = toggleGetter;
            this.toggleSetter = toggleSetter;
            this.action = action;
            this.accentGetter = accentGetter;
            this.colorGetter = colorGetter;
            this.colorSetter = colorSetter;
            this.colorGroup = colorGroup;
            this.colorTarget = colorTarget;
        }

        boolean contains(double mouseX, double mouseY, int panelBaseY, int scrollOffset, int viewportHeight) {
            int drawY = panelBaseY + this.y - scrollOffset;
            int viewportTop = panelBaseY + 30;
            int viewportBottom = panelBaseY + viewportHeight - 18;
            if (drawY + this.height < viewportTop || drawY > viewportBottom) {
                return false;
            }
            return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)drawY && mouseY <= (double)(drawY + this.height);
        }

        void activate() {
            this.pressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            if (this.kind == Kind.TOGGLE) {
                this.toggleSetter.accept(!this.toggleGetter.getAsBoolean());
                AxialConfigManager.save();
                return;
            }
            if (this.kind == Kind.COLOR) {
                if (AxialConfigScreen.this.activeColorEditor != null && AxialConfigScreen.this.activeColorEditor.group == this.colorGroup && AxialConfigScreen.this.activeColorEditor.target == this.colorTarget && AxialConfigScreen.this.activeColorEditor.isVisible()) {
                    AxialConfigScreen.this.activeColorEditor = null;
                    return;
                }
                AxialConfigScreen.this.activeColorEditor = new InlineColorEditor(this.colorGroup, this.colorTarget, this.label, this.colorGetter.get(), this.colorSetter);
                return;
            }
            this.action.run();
        }

        void render(GuiGraphicsExtractor context, int mouseX, int mouseY, Font textRenderer, int panelBaseY, int scrollOffset, int viewportHeight) {
            boolean pressed;
            int drawY = panelBaseY + this.y - scrollOffset;
            int viewportTop = panelBaseY + 30;
            int viewportBottom = panelBaseY + viewportHeight - 18;
            if (drawY + this.height < viewportTop || drawY > viewportBottom) {
                return;
            }
            boolean hovered = this.contains(mouseX, mouseY, panelBaseY, scrollOffset, viewportHeight);
            boolean bl = pressed = System.currentTimeMillis() < this.pressedUntilMs;
            int accent = this.kind == Kind.TOGGLE ? (this.toggleGetter.getAsBoolean() ? -11216998 : -36224) : (this.kind == Kind.COLOR ? -4625409 : (this.accentGetter != null ? (this.accentGetter.getAsBoolean() ? -11216998 : -36224) : -4625409));
            AxialUiTheme.drawButton(context, textRenderer, this.x, drawY, this.width, this.height, this.label, "", hovered, pressed, accent);
        }

        @Environment(value=EnvType.CLIENT)
        private static enum Kind {
            TOGGLE,
            ACTION,
            COLOR;

        }
    }

    @Environment(value=EnvType.CLIENT)
    private final class InlineColorEditor {
        private final ColorGroup group;
        private final ColorTarget target;
        private final String label;
        private final ColorSetter setter;
        private final int initialColor;
        private String hexInput;
        private boolean hexFocused;
        private float hue;
        private float saturation;
        private float value;
        private boolean draggingSquare;
        private long donePressedUntilMs;
        private long resetPressedUntilMs;

        private InlineColorEditor(ColorGroup group, ColorTarget target, String label, int initialColor, ColorSetter setter) {
            this.group = group;
            this.target = target;
            this.label = label;
            this.initialColor = initialColor;
            this.setter = setter;
            float[] hsv = AxialConfigScreen.rgbToHsv(initialColor);
            this.hue = hsv[0];
            this.saturation = hsv[1];
            this.value = hsv[2];
            this.hexInput = this.toHexString(initialColor);
        }

        private boolean appliesTo(Mode mode) {
            return switch (mode.ordinal()) {
                case 0 -> false;
                case 3 -> {
                    if (this.group == ColorGroup.HUD) {
                        yield true;
                    }
                    yield false;
                }
                case 4 -> {
                    if (this.group == ColorGroup.SATCHEL) {
                        yield true;
                    }
                    yield false;
                }
                case 5 -> {
                    if (this.group == ColorGroup.FISSURE) {
                        yield true;
                    }
                    yield false;
                }
                case 6 -> {
                    if (this.group == ColorGroup.CPS) {
                        yield true;
                    }
                    yield false;
                }
                case 7 -> {
                    if (this.group == ColorGroup.ARMOR) {
                        yield true;
                    }
                    yield false;
                }
                default -> false;
            };
        }

        private boolean isVisible() {
            return switch (this.group.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> AxialConfigScreen.this.hudColorsExpanded;
                case 1 -> AxialConfigScreen.this.satchelColorsExpanded;
                case 2 -> AxialConfigScreen.this.fissureColorsExpanded;
                case 3 -> AxialConfigScreen.this.cpsColorsExpanded;
                case 4 -> AxialConfigScreen.this.armorHudColorsExpanded;
            };
        }

        private void render(GuiGraphicsExtractor context, int mouseX, int mouseY, int x, int y) {
            int width = AxialConfigScreen.this.panelWidth - 36;
            int squareX = x;
            int squareY = y + 28;
            int hueX = squareX + 96 + 8;
            int hueY = squareY;
            int previewY = squareY + 96 + 8;
            int hexY = previewY + 18 + 4;
            int buttonsY = hexY + 18;
            context.fill(x, y, x + width, y + 198, -2146364380);
            context.fill(x, y, x + width, y + 1, -1602430977);
            context.outline(x, y, width, 198, -1435661364);
            context.text(AxialConfigScreen.this.font, AxialUiTheme.uiText((this.label + " COLOR").toUpperCase()), x + 8, y + 4, -525313);
            context.text(AxialConfigScreen.this.font, AxialUiTheme.uiText("DRAG THE SQUARE OR HUE STRIP."), x + 8, y + 16, -3745550);
            this.drawColorSquare(context, squareX, squareY);
            this.drawHueStrip(context, hueX, hueY);
            this.drawSelectionMarkers(context, squareX, squareY, hueX, hueY);
            this.drawPreview(context, x, previewY, width);
            this.drawHexBox(context, x, hexY, width, mouseX, mouseY);
            this.drawButtons(context, mouseX, mouseY, x, buttonsY);
        }

        private boolean mouseClicked(double mouseX, double mouseY, int x, int y) {
            if (!this.isVisible()) {
                return false;
            }
            if (this.insideSquare(mouseX, mouseY, x, y)) {
                this.draggingSquare = true;
                this.updateSquare((int)mouseX, (int)mouseY, x, y);
                return true;
            }
            if (this.insideHueStrip(mouseX, mouseY, x, y)) {
                this.updateHue((int)mouseY, x, y);
                return true;
            }
            int hexY = y + 28 + 96 + 8 + 18 + 4;
            if (this.insideHexBox(mouseX, mouseY, x, hexY)) {
                this.hexFocused = true;
                this.hexInput = this.toHexString(this.currentColor());
                return true;
            }
            int doneX = x;
            int doneY = hexY + 18;
            int resetX = x + 90;
            int resetY = doneY;
            if (this.insideButton(mouseX, mouseY, doneX, doneY)) {
                this.donePressedUntilMs = System.currentTimeMillis() + 140L;
                AxialUiTheme.playButtonClickSound();
                AxialConfigScreen.this.activeColorEditor = null;
                AxialConfigManager.save();
                return true;
            }
            if (this.insideButton(mouseX, mouseY, resetX, resetY)) {
                this.resetPressedUntilMs = System.currentTimeMillis() + 140L;
                AxialUiTheme.playButtonClickSound();
                this.setColor(this.initialColor);
                this.pushColor();
                return true;
            }
            return false;
        }

        private boolean mouseDragged(double mouseX, double mouseY, int x, int y) {
            if (this.draggingSquare) {
                this.updateSquare((int)mouseX, (int)mouseY, x, y);
                return true;
            }
            if (this.insideHueStrip(mouseX, mouseY, x, y)) {
                this.updateHue((int)mouseY, x, y);
                return true;
            }
            return false;
        }

        private boolean mouseReleased(int button) {
            if (this.draggingSquare && button == 0) {
                this.draggingSquare = false;
                return true;
            }
            return false;
        }

        private boolean keyPressed(KeyEvent input) {
            if (input.isEscape()) {
                this.hexFocused = false;
                AxialConfigScreen.this.activeColorEditor = null;
                return true;
            }
            if (!this.hexFocused) {
                return false;
            }
            if (input.isConfirmation()) {
                this.hexFocused = false;
                this.applyHexInput();
                return true;
            }
            if (input.input() == 259 && !this.hexInput.isEmpty()) {
                this.hexInput = this.hexInput.substring(0, this.hexInput.length() - 1);
                if (!this.hexInput.isEmpty()) {
                    this.applyHexInput();
                }
                return true;
            }
            if (input.isPaste()) {
                String pasted;
                String clipboard;
                Minecraft client = Minecraft.getInstance();
                if (client.keyboardHandler != null && (clipboard = client.keyboardHandler.getClipboard()) != null && !(pasted = this.normalizeHex(clipboard)).isEmpty()) {
                    this.hexInput = pasted.substring(0, Math.min(6, pasted.length()));
                    this.applyHexInput();
                }
                return true;
            }
            if (input.isCopy()) {
                Minecraft client = Minecraft.getInstance();
                if (client.keyboardHandler != null) {
                    client.keyboardHandler.setClipboard("#" + this.hexInput);
                }
                return true;
            }
            return false;
        }

        private boolean charTyped(CharacterEvent input) {
            if (!this.hexFocused) {
                return false;
            }
            String typed = input.codepointAsString();
            if (typed != null && typed.length() == 1 && this.isHexChar(typed.charAt(0)) && this.hexInput.length() < 6) {
                this.hexInput = this.hexInput + Character.toUpperCase(typed.charAt(0));
                this.applyHexInput();
                return true;
            }
            return false;
        }

        private void drawButtons(GuiGraphicsExtractor context, int mouseX, int mouseY, int x, int y) {
            boolean doneHovered = this.insideButton(mouseX, mouseY, x, y);
            boolean resetHovered = this.insideButton(mouseX, mouseY, x + 90, y);
            boolean donePressed = System.currentTimeMillis() < this.donePressedUntilMs;
            boolean resetPressed = System.currentTimeMillis() < this.resetPressedUntilMs;
            AxialUiTheme.drawButton(context, AxialConfigScreen.this.font, x, y, 80, 16, "Done", "", doneHovered, donePressed, -4625409);
            AxialUiTheme.drawButton(context, AxialConfigScreen.this.font, x + 90, y, 80, 16, "Reset", "", resetHovered, resetPressed, -36224);
        }

        private void drawHexBox(GuiGraphicsExtractor context, int x, int y, int width, int mouseX, int mouseY) {
            boolean hovered = this.insideHexBox(mouseX, mouseY, x, y);
            int border = this.hexFocused ? -2493697 : (hovered ? -7489050 : -1334998068);
            context.fill(x, y, x + width, y + 18, -1710155738);
            context.fill(x + 1, y + 1, x + width - 1, y + 2, 0x34FFFFFF);
            context.outline(x, y, width, 18, border);
            String valueText = this.hexInput.isEmpty() ? "#" : "#" + this.hexInput;
            int textColor = this.hexFocused ? -525313 : -3745550;
            int textY = y + 4;
            context.text(AxialConfigScreen.this.font, AxialUiTheme.uiText("HEX"), x + 6, textY, -3745550);
            context.text(AxialConfigScreen.this.font, AxialUiTheme.uiText(valueText), x + 44, textY, textColor);
            if (this.hexFocused) {
                int caretX = x + 44 + AxialConfigScreen.this.font.width(valueText);
                context.text(AxialConfigScreen.this.font, AxialUiTheme.uiText("_"), caretX, textY, textColor);
            }
        }

        private void updateSquare(int mouseX, int mouseY, int x, int y) {
            int squareX = x;
            int squareY = y + 28;
            float newSaturation = (float)(mouseX - squareX) / 96.0f;
            float newValue = 1.0f - (float)(mouseY - squareY) / 96.0f;
            this.saturation = Mth.clamp((float)newSaturation, (float)0.0f, (float)1.0f);
            this.value = Mth.clamp((float)newValue, (float)0.0f, (float)1.0f);
            this.pushColor();
            this.hexInput = this.toHexString(this.currentColor());
        }

        private void updateHue(int mouseY, int x, int y) {
            int hueY = y + 28;
            float newHue = (float)(mouseY - hueY) / 96.0f;
            this.hue = Mth.clamp((float)newHue, (float)0.0f, (float)1.0f);
            this.pushColor();
            this.hexInput = this.toHexString(this.currentColor());
        }

        private void setColor(int argb) {
            float[] hsv = AxialConfigScreen.rgbToHsv(argb);
            this.hue = hsv[0];
            this.saturation = hsv[1];
            this.value = hsv[2];
            this.hexInput = this.toHexString(argb);
        }

        private void pushColor() {
            this.setter.set(this.currentColor());
            AxialConfigManager.save();
        }

        private int currentColor() {
            return 0xFF000000 | Mth.hsvToRgb((float)this.hue, (float)this.saturation, (float)this.value);
        }

        private void drawPreview(GuiGraphicsExtractor context, int x, int y, int width) {
            int previewColor = this.currentColor();
            context.fill(x, y, x + width, y + 18, -1441786332);
            context.outline(x, y, width, 18, -1871868980);
            context.fill(x + 4, y + 4, x + 22, y + 18, previewColor);
        }

        private void drawColorSquare(GuiGraphicsExtractor context, int x, int y) {
            for (int row = 0; row < 96; ++row) {
                float rowValue = 1.0f - (float)row / 95.0f;
                for (int col = 0; col < 96; ++col) {
                    float colSaturation = (float)col / 95.0f;
                    int color = 0xFF000000 | Mth.hsvToRgb((float)this.hue, (float)colSaturation, (float)rowValue);
                    context.fill(x + col, y + row, x + col + 1, y + row + 1, color);
                }
            }
            context.outline(x, y, 96, 96, -1325925377);
        }

        private void drawHueStrip(GuiGraphicsExtractor context, int x, int y) {
            for (int row = 0; row < 96; ++row) {
                float rowHue = (float)row / 95.0f;
                int color = 0xFF000000 | Mth.hsvToRgb((float)rowHue, (float)1.0f, (float)1.0f);
                context.fill(x, y + row, x + 12, y + row + 1, color);
            }
            context.outline(x, y, 12, 96, -1325925377);
        }

        private void drawSelectionMarkers(GuiGraphicsExtractor context, int squareX, int squareY, int hueX, int hueY) {
            int markerX = squareX + Math.round(this.saturation * 95.0f);
            int markerY = squareY + Math.round((1.0f - this.value) * 95.0f);
            context.horizontalLine(markerX - 3, markerX + 3, markerY, -1);
            context.verticalLine(markerX, markerY - 3, markerY + 3, -1);
            int hueMarkerY = hueY + Math.round(this.hue * 95.0f);
            context.horizontalLine(hueX - 2, hueX + 12 + 1, hueMarkerY, -1);
        }

        private boolean insideSquare(double mouseX, double mouseY, int x, int y) {
            int squareY = y + 28;
            return mouseX >= (double)x && mouseX <= (double)(x + 96) && mouseY >= (double)squareY && mouseY <= (double)(squareY + 96);
        }

        private boolean insideHueStrip(double mouseX, double mouseY, int x, int y) {
            int stripX = x + 96 + 8;
            int stripY = y + 28;
            return mouseX >= (double)stripX && mouseX <= (double)(stripX + 12) && mouseY >= (double)stripY && mouseY <= (double)(stripY + 96);
        }

        private boolean insideHexBox(double mouseX, double mouseY, int x, int y) {
            return mouseX >= (double)x && mouseX <= (double)(x + AxialConfigScreen.this.panelWidth - 36) && mouseY >= (double)y && mouseY <= (double)(y + 18);
        }

        private boolean insideButton(double mouseX, double mouseY, int x, int y) {
            return mouseX >= (double)x && mouseX <= (double)(x + 80) && mouseY >= (double)y && mouseY <= (double)(y + 16);
        }

        private void applyHexInput() {
            String normalized = this.normalizeHex(this.hexInput);
            if (normalized.length() < 6) {
                this.hexInput = normalized;
                return;
            }
            int color = Integer.parseInt(normalized.substring(0, 6), 16);
            this.setColor(0xFF000000 | color);
            this.pushColor();
        }

        private String normalizeHex(String value) {
            if (value == null) {
                return "";
            }
            String normalized = value.trim().toUpperCase();
            if (normalized.startsWith("#")) {
                normalized = normalized.substring(1);
            }
            StringBuilder builder = new StringBuilder();
            for (int index = 0; index < normalized.length(); ++index) {
                char chr = normalized.charAt(index);
                if (!this.isHexChar(chr) || builder.length() >= 6) continue;
                builder.append(chr);
            }
            return builder.toString();
        }

        private boolean isHexChar(char chr) {
            return chr >= '0' && chr <= '9' || chr >= 'A' && chr <= 'F' || chr >= 'a' && chr <= 'f';
        }

        private String toHexString(int argb) {
            return String.format("%06X", argb & 0xFFFFFF);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static enum HudTarget {
        INFO,
        SATCHELS,
        CPS,
        ARMOR;

    }

    @Environment(value=EnvType.CLIENT)
    private static interface BooleanSupplier {
        public boolean getAsBoolean();
    }

    @Environment(value=EnvType.CLIENT)
    private static interface BooleanConsumer {
        public void accept(boolean var1);
    }

    @Environment(value=EnvType.CLIENT)
    private static enum ColorGroup {
        HUD,
        SATCHEL,
        FISSURE,
        CPS,
        ARMOR;

    }

    @Environment(value=EnvType.CLIENT)
    private static enum NavTab {
        MODS,
        OPTIONS,
        MOVE;

    }

    @Environment(value=EnvType.CLIENT)
    private static interface ColorGetter {
        public int get();
    }

    @Environment(value=EnvType.CLIENT)
    private static interface ColorSetter {
        public void set(int var1);
    }

    @Environment(value=EnvType.CLIENT)
    private static enum ColorTarget {
        HUD_INFO_TITLE,
        HUD_CHARGE_MIN,
        HUD_XP_MIN,
        SATCHEL_TITLE,
        SATCHEL_COUNT,
        SATCHEL_EMPTY,
        FISSURE_DISPLAY,
        CPS_DISPLAY,
        CPS_TITLE,
        ARMOR_DISPLAY,
        ARMOR_DURABILITY,
        WORLD_BORDER;

    }
}
