package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;

import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import com.axial.compat.CharInput;
import com.axial.compat.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class AxialConfigScreen extends Screen {
   private static final Identifier MENU_LOGO = Identifier.of("axialutils", "textures/gui/menu_logo.png");
   private static final int MENU_LOGO_WIDTH = 120;
   private static final int MENU_LOGO_HEIGHT = 59;
   private static final int TILE_WIDTH = 144;
   private static final int TILE_HEIGHT = 20;
   private static final int TILE_GAP = 10;
   private static final int PANEL_PADDING = 18;
   private static final int HEADER_HEIGHT = 30;
   private static final int MAIN_PANEL_HEIGHT = 198;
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
   private final AxialConfigScreen.Mode mode;
   private final List<AxialConfigScreen.MenuTile> tiles = new ArrayList<>();
   private final List<AxialConfigScreen.OptionRow> optionRows = new ArrayList<>();
   private boolean hudColorsExpanded;
   private boolean satchelColorsExpanded;
   private boolean fissureColorsExpanded;
   private boolean cpsColorsExpanded;
   private boolean armorHudColorsExpanded;
   private AxialConfigScreen.InlineColorEditor activeColorEditor;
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
   private float openAnimation = 1.0F;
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
      this(parent, AxialConfigScreen.Mode.MAIN);
   }

   public AxialConfigScreen(Screen parent, AxialConfigScreen.Mode mode) {
      super(AxialUiTheme.uiText(titleForMode(mode)));
      this.parent = parent;
      this.mode = mode;
      AxialUiTheme.playMenuOpenSound();
   }

   protected void init() {
      this.openAnimation = 0.0F;
      this.rebuildLayout();
      this.panelHeightAnimated = this.panelHeight;
   }

   public void close() {
      AxialConfigManager.save();

      assert this.client != null;

      this.client.setScreen(this.parent);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      this.openAnimation = Math.min(1.0F, this.openAnimation + deltaTicks * 0.22F);
      MinecraftClient client = MinecraftClient.getInstance();
      if (AxialConfigManager.get().showSatchelsHud) {
         SatchelHudRenderer.renderPreview(context, client, AxialConfigManager.get().satchelsHudX, AxialConfigManager.get().satchelsHudY);
      }

      AxialHudRenderer.renderPreview(context, client, AxialConfigManager.get().hudX, AxialConfigManager.get().hudY);
      if (Boolean.TRUE.equals(AxialConfigManager.get().showCps)) {
         CpsHudRenderer.renderPreview(context, client, AxialConfigManager.get().cpsHudX, AxialConfigManager.get().cpsHudY);
      }

      if (Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud)) {
         ArmorHudRenderer.renderPreview(context, client, AxialConfigManager.get().armorHudX, AxialConfigManager.get().armorHudY);
      }

      if (this.mode == AxialConfigScreen.Mode.MOVE) {
         this.renderMoveMode(context, client);
      } else {
         this.rebuildLayout();
         float heightBlend = Math.min(1.0F, deltaTicks * 0.24F);
         this.panelHeightAnimated = this.panelHeightAnimated + (this.panelHeight - this.panelHeightAnimated) * heightBlend;
         this.drawPanel(context, mouseX, mouseY, deltaTicks);
         this.drawLogo(context);
      }
   }

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click click, boolean doubled) {
      if (super.mouseClicked(click.x(),click.y(),click.button())) {
         return true;
      } else if (click.button() != 0) {
         return false;
      } else {
         MinecraftClient client = MinecraftClient.getInstance();
         if (this.mode == AxialConfigScreen.Mode.MOVE) {
            return this.beginMoveDrag(client, click.x(), click.y());
         } else {
            int panelBaseY = this.currentPanelBaseY();
            this.rebuildLayout();
            if (this.mode != AxialConfigScreen.Mode.MAIN
               && this.mode != AxialConfigScreen.Mode.MOVE
               && this.backButtonContains(click.x(), click.y(), panelBaseY)) {
               this.openMode(AxialConfigScreen.Mode.MAIN);
               return true;
            } else if (this.handleTopNavClick(click.x(), click.y(), panelBaseY)) {
               return true;
            } else {
               if (this.mode == AxialConfigScreen.Mode.OPTIONS) {
                  for (AxialConfigScreen.OptionRow row : this.optionRows) {
                     if (row.contains(click.x(), click.y(), panelBaseY)) {
                        row.activate();
                        return true;
                     }
                  }
               } else {
                  int viewportHeight = this.currentViewportHeight();
                  int scrollOffset = this.getCurrentScrollOffset();

                  for (AxialConfigScreen.MenuTile tile : this.tiles) {
                     if (tile.contains(click.x(), click.y(), panelBaseY, scrollOffset, viewportHeight)) {
                        tile.activate();
                        return true;
                     }
                  }

                  if (this.activeColorEditor != null
                     && this.activeColorEditor.appliesTo(this.mode)
                     && this.activeColorEditor.mouseClicked(click.x(), click.y(), this.colorEditorX(panelBaseY), this.colorEditorY(panelBaseY))) {
                     return true;
                  }
               }

               int satchelsHudX = AxialConfigManager.get().satchelsHudX;
               int satchelsHudY = AxialConfigManager.get().satchelsHudY;
               int satchelsHudWidth = SatchelHudRenderer.getWidth(client);
               int satchelsHudHeight = SatchelHudRenderer.getHeight(client);
               if (click.x() >= satchelsHudX
                  && click.x() <= satchelsHudX + satchelsHudWidth
                  && click.y() >= satchelsHudY
                  && click.y() <= satchelsHudY + satchelsHudHeight
                  && this.canMoveSatchelsHud()) {
                  this.draggingSatchelsHud = true;
                  this.dragOffsetX = (int)click.x() - satchelsHudX;
                  this.dragOffsetY = (int)click.y() - satchelsHudY;
                  return true;
               } else {
                  if (Boolean.TRUE.equals(AxialConfigManager.get().showCps)) {
                     int cpsHudX = AxialConfigManager.get().cpsHudX;
                     int cpsHudY = AxialConfigManager.get().cpsHudY;
                     int cpsHudWidth = CpsHudRenderer.getWidth(client);
                     int cpsHudHeight = CpsHudRenderer.getHeight(client);
                     if (click.x() >= cpsHudX
                        && click.x() <= cpsHudX + cpsHudWidth
                        && click.y() >= cpsHudY
                        && click.y() <= cpsHudY + cpsHudHeight
                        && this.canMoveCpsHud()) {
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
                     if (click.x() >= armorHudX
                        && click.x() <= armorHudX + armorHudWidth
                        && click.y() >= armorHudY
                        && click.y() <= armorHudY + armorHudHeight
                        && this.canMoveArmorHud()) {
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
                  if (click.x() >= hudX && click.x() <= hudX + hudWidth && click.y() >= hudY && click.y() <= hudY + hudHeight && this.canMoveInfoHud()) {
                     this.draggingHud = true;
                     this.dragOffsetX = (int)click.x() - hudX;
                     this.dragOffsetY = (int)click.y() - hudY;
                     return true;
                  } else {
                     return false;
                  }
               }
            }
         }
      }
   }

   public boolean mouseDragged(double axialX, double axialY, int axialButton, double axialDx, double axialDy) { return mouseDragged(new Click(axialX,axialY,axialButton),axialDx,axialDy); }
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (this.mode != AxialConfigScreen.Mode.MOVE) {
         int panelBaseY = this.currentPanelBaseY();
         return this.activeColorEditor != null
               && this.activeColorEditor.appliesTo(this.mode)
               && this.activeColorEditor.mouseDragged(click.x(), click.y(), this.colorEditorX(panelBaseY), this.colorEditorY(panelBaseY))
            ? true
            : super.mouseDragged(click.x(),click.y(),click.button(),deltaX,deltaY);
      } else if (this.draggingSatchelsHud) {
         this.applyMovePosition(client, AxialConfigScreen.HudTarget.SATCHELS, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
         return true;
      } else if (this.draggingCpsHud) {
         this.applyMovePosition(client, AxialConfigScreen.HudTarget.CPS, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
         return true;
      } else if (this.draggingArmorHud) {
         this.applyMovePosition(client, AxialConfigScreen.HudTarget.ARMOR, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
         return true;
      } else if (this.draggingHud) {
         this.applyMovePosition(client, AxialConfigScreen.HudTarget.INFO, (int)click.x() - this.dragOffsetX, (int)click.y() - this.dragOffsetY);
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseReleased(double axialX, double axialY, int axialButton) { return mouseReleased(new Click(axialX,axialY,axialButton)); }
    public boolean mouseReleased(Click click) {
      if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.mouseReleased(click.button())) {
         return true;
      } else if (this.mode == AxialConfigScreen.Mode.MOVE && this.draggingSatchelsHud && click.button() == 0) {
         this.draggingSatchelsHud = false;
         AxialConfigManager.save();
         return true;
      } else if (this.mode == AxialConfigScreen.Mode.MOVE && this.draggingCpsHud && click.button() == 0) {
         this.draggingCpsHud = false;
         AxialConfigManager.save();
         return true;
      } else if (this.mode == AxialConfigScreen.Mode.MOVE && this.draggingArmorHud && click.button() == 0) {
         this.draggingArmorHud = false;
         AxialConfigManager.save();
         return true;
      } else if (this.mode == AxialConfigScreen.Mode.MOVE && this.draggingHud && click.button() == 0) {
         this.draggingHud = false;
         AxialConfigManager.save();
         return true;
      } else {
         return super.mouseReleased(click.x(),click.y(),click.button());
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.mode != AxialConfigScreen.Mode.MOVE && this.mode != AxialConfigScreen.Mode.OPTIONS) {
         int contentHeight = this.currentContentHeight();
         int viewportHeight;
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
      } else {
         return false;
      }
   }

   public boolean keyPressed(int axialKey, int axialScan, int axialMods) { return keyPressed(new KeyInput(axialKey,axialScan,axialMods)); }
    public boolean keyPressed(KeyInput input) {
      if (this.mode == AxialConfigScreen.Mode.MOVE && input.isEscape()) {
         this.client.setScreen(new AxialConfigScreen(this.parent, AxialConfigScreen.Mode.MAIN));
         return true;
      } else {
         return this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.keyPressed(input.key(),input.scancode(),input.modifiers())
            ? true
            : super.keyPressed(input.key(),input.scancode(),input.modifiers());
      }
   }

   public boolean charTyped(char axialChar, int axialMods) { return charTyped(new CharInput(axialChar,axialMods)); }
    public boolean charTyped(CharInput input) {
      return this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.charTyped((char)input.codepoint(),input.modifiers())
         ? true
         : super.charTyped((char)input.codepoint(),input.modifiers());
   }

   private void rebuildLayout() {
      this.tiles.clear();
      this.optionRows.clear();
      this.activeColorEditorTopY = 0;
      int columns = this.mode == AxialConfigScreen.Mode.MAIN ? 3 : 2;
      this.panelWidth = this.mode == AxialConfigScreen.Mode.OPTIONS ? 420 : 144 * columns + 8 * (columns - 1) + 28;
      int panelX = (this.width - this.panelWidth) / 2;
      int startX = panelX + 14;
      int yCursor = 26;
      switch (this.mode) {
         case MAIN:
            int topRowWidth = 298;
            int topRowX = panelX + (this.panelWidth - topRowWidth) / 2;
            yCursor = this.addButtonGrid(
               topRowX,
               yCursor,
               "HUD",
               () -> MinecraftClient.getInstance().setScreen(new AxialConfigScreen(this, AxialConfigScreen.Mode.HUD)),
               () -> AxialConfigManager.get().hudEnabled,
               "SATCHEL HELPER",
               () -> MinecraftClient.getInstance().setScreen(new AxialConfigScreen(this, AxialConfigScreen.Mode.SATCHEL)),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud)
            );
            yCursor = this.addButtonRow(
               startX,
               yCursor,
               "FULL BRIGHT",
               () -> {
                  AxialConfigManager.get().fullBrightEnabled = !AxialConfigManager.get().fullBrightEnabled;
                  AxialConfigManager.save();
               },
               () -> AxialConfigManager.get().fullBrightEnabled,
               "SMART MINING",
               () -> {
                  AxialConfigManager.get().smartMiningEnabled = !AxialConfigManager.get().smartMiningEnabled;
                  AxialConfigManager.save();
               },
               () -> AxialConfigManager.get().smartMiningEnabled,
               "CPS",
               () -> MinecraftClient.getInstance().setScreen(new AxialConfigScreen(this, AxialConfigScreen.Mode.CPS)),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showCps)
            );
            yCursor = this.addButtonRow(
               startX,
               yCursor,
               "ARMOR HUD",
               () -> MinecraftClient.getInstance().setScreen(new AxialConfigScreen(this, AxialConfigScreen.Mode.ARMOR)),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud),
               "RUPTURE HIGHLIGHTS",
               () -> MinecraftClient.getInstance().setScreen(new AxialConfigScreen(this, AxialConfigScreen.Mode.FISSURE)),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights),
               "CONTRABAND",
               () -> {
                  AxialConfigManager.get().showContrabandHighlights = !Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights);
                  AxialConfigManager.save();
               },
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights)
            );
            int bottomRowWidth = 298;
            int bottomRowX = panelX + (this.panelWidth - bottomRowWidth) / 2;
            this.addActionTile(bottomRowX, yCursor, "SCOREBOARD", () -> {
               AxialConfigManager.get().showScoreboard = !Boolean.TRUE.equals(AxialConfigManager.get().showScoreboard);
               AxialConfigManager.save();
            }, () -> Boolean.TRUE.equals(AxialConfigManager.get().showScoreboard));
            this.addActionTile(
               bottomRowX + 154,
               yCursor,
               "WORLD BORDER",
               () -> AxialConfigManager.get().showWorldBorderOverlay = !Boolean.TRUE.equals(AxialConfigManager.get().showWorldBorderOverlay),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showWorldBorderOverlay)
            );
            yCursor += 28;
            yCursor = this.addWideActionTile(
               startX, yCursor, "TITLE OVERLAY", () -> MinecraftClient.getInstance().setScreen(new TitleOverlaySettingsScreen(this)), null
            );
            break;
         case OPTIONS:
            this.addDisabledActionTile(startX, yCursor, "COMING SOON");
            yCursor += 28;
            this.addOptionRow(
               startX,
               yCursor,
               "PLAYER SHADOWS",
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showPlayerShadows),
               value -> AxialConfigManager.get().showPlayerShadows = value
            );
            break;
         case MOVE:
            this.panelWidth = 0;
            this.panelHeight = 0;
            break;
         case HUD:
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               this.hudStateLabel(),
               () -> AxialConfigManager.get().hudEnabled = !AxialConfigManager.get().hudEnabled,
               () -> AxialConfigManager.get().hudEnabled,
               "SHOW CHARGE / MIN",
               () -> AxialConfigManager.get().showPickaxeChargePerMinute = !AxialConfigManager.get().showPickaxeChargePerMinute,
               () -> AxialConfigManager.get().showPickaxeChargePerMinute
            );
            yCursor = this.addCenteredToggleTile(
               startX,
               yCursor,
               "BOX",
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showInformationHudBox),
               value -> AxialConfigManager.get().showInformationHudBox = value
            );
            yCursor = this.addCenteredActionTile(
               startX,
               yCursor,
               "TITLE",
               () -> MinecraftClient.getInstance()
                  .setScreen(
                     new HudTitleRenamerScreen(
                        this,
                        "INFORMATION HUD",
                        AxialConfigManager.get().informationHudTitleText,
                        "INFORMATION HUD",
                        value -> AxialConfigManager.get().informationHudTitleText = value
                     )
                  ),
               null
            );
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               "SHOW MINING XP / MIN",
               () -> AxialConfigManager.get().showMiningXpPerMinute = !AxialConfigManager.get().showMiningXpPerMinute,
               () -> AxialConfigManager.get().showMiningXpPerMinute,
               this.hudColorsExpanded ? "HUD COLORS -" : "HUD COLORS +",
               () -> {
                  boolean bl = this.hudColorsExpanded = !this.hudColorsExpanded;
                  if (!this.hudColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == AxialConfigScreen.ColorGroup.HUD) {
                     this.activeColorEditor = null;
                  }
               },
               null
            );
            if (this.hudColorsExpanded) {
               yCursor = this.addColorRows(startX, yCursor, AxialConfigScreen.ColorGroup.HUD);
            }
            break;
         case SATCHEL:
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               this.satchelStateLabel(),
               () -> AxialConfigManager.get().showSatchelsHud = !Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud),
               this.satchelColorsExpanded ? "SATCHEL COLORS -" : "SATCHEL COLORS +",
               () -> {
                  boolean bl = this.satchelColorsExpanded = !this.satchelColorsExpanded;
                  if (!this.satchelColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == AxialConfigScreen.ColorGroup.SATCHEL) {
                     this.activeColorEditor = null;
                  }
               },
               null
            );
            yCursor = this.addCenteredToggleTile(
               startX,
               yCursor,
               "BOX",
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHudBox),
               value -> AxialConfigManager.get().showSatchelsHudBox = value
            );
            yCursor = this.addCenteredActionTile(
               startX,
               yCursor,
               "TITLE",
               () -> MinecraftClient.getInstance()
                  .setScreen(
                     new HudTitleRenamerScreen(
                        this,
                        "SATCHEL HUD",
                        AxialConfigManager.get().satchelHudTitleText,
                        "SATCHEL HUD",
                        value -> AxialConfigManager.get().satchelHudTitleText = value
                     )
                  ),
               null
            );
            if (this.satchelColorsExpanded) {
               yCursor = this.addColorRows(startX, yCursor, AxialConfigScreen.ColorGroup.SATCHEL);
            }
            break;
         case FISSURE:
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               this.fissureStateLabel(),
               () -> {
                  boolean enabled = !Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights);
                  AxialConfigManager.get().showFissureHighlights = enabled;
                  if (!enabled) {
                     FissureHighlightTracker.clear();
                  }
               },
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights),
               this.fissureColorsExpanded ? "RUPTURE COLORS -" : "RUPTURE COLORS +",
               () -> {
                  boolean bl = this.fissureColorsExpanded = !this.fissureColorsExpanded;
                  if (!this.fissureColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == AxialConfigScreen.ColorGroup.FISSURE) {
                     this.activeColorEditor = null;
                  }
               },
               null
            );
            if (this.fissureColorsExpanded) {
               yCursor = this.addColorRows(startX, yCursor, AxialConfigScreen.ColorGroup.FISSURE);
            }
            break;
         case CPS:
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               this.cpsStateLabel(),
               () -> AxialConfigManager.get().showCps = !Boolean.TRUE.equals(AxialConfigManager.get().showCps),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showCps),
               this.cpsColorsExpanded ? "CPS COLORS -" : "CPS COLORS +",
               () -> {
                  boolean bl = this.cpsColorsExpanded = !this.cpsColorsExpanded;
                  if (!this.cpsColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == AxialConfigScreen.ColorGroup.CPS) {
                     this.activeColorEditor = null;
                  }
               },
               null
            );
            yCursor = this.addCenteredToggleTile(
               startX, yCursor, "BOX", () -> Boolean.TRUE.equals(AxialConfigManager.get().showCpsBox), value -> AxialConfigManager.get().showCpsBox = value
            );
            yCursor = this.addCenteredActionTile(
               startX,
               yCursor,
               "TITLE",
               () -> MinecraftClient.getInstance()
                  .setScreen(
                     new HudTitleRenamerScreen(
                        this, "CPS HUD", AxialConfigManager.get().cpsHudTitleText, "CPS HUD", value -> AxialConfigManager.get().cpsHudTitleText = value
                     )
                  ),
               null
            );
            if (this.cpsColorsExpanded) {
               yCursor = this.addColorRows(startX, yCursor, AxialConfigScreen.ColorGroup.CPS);
            }
            break;
         case ARMOR:
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               this.armorStateLabel(),
               () -> AxialConfigManager.get().showArmorHud = !Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showArmorHud),
               this.armorHudColorsExpanded ? "ARMOR COLORS -" : "ARMOR COLORS +",
               () -> {
                  boolean bl = this.armorHudColorsExpanded = !this.armorHudColorsExpanded;
                  if (!this.armorHudColorsExpanded && this.activeColorEditor != null && this.activeColorEditor.group == AxialConfigScreen.ColorGroup.ARMOR) {
                     this.activeColorEditor = null;
                  }
               },
               null
            );
            yCursor = this.addCenteredToggleTile(
               startX,
               yCursor,
               "BOX",
               () -> Boolean.TRUE.equals(AxialConfigManager.get().showArmorHudBox),
               value -> AxialConfigManager.get().showArmorHudBox = value
            );
            yCursor = this.addCenteredActionTile(
               startX,
               yCursor,
               "TITLE",
               () -> MinecraftClient.getInstance()
                  .setScreen(
                     new HudTitleRenamerScreen(
                        this, "ARMOR HUD", AxialConfigManager.get().armorHudTitleText, "ARMOR HUD", value -> AxialConfigManager.get().armorHudTitleText = value
                     )
                  ),
               null
            );
            yCursor = this.addCenteredToggleTile(
               startX,
               yCursor,
               "ITEM NAMES",
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowItemNames),
               value -> AxialConfigManager.get().armorHudShowItemNames = value
            );
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               "HELMET",
               () -> AxialConfigManager.get().armorHudShowHelmet = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHelmet),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHelmet),
               "CHEST",
               () -> AxialConfigManager.get().armorHudShowChestplate = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowChestplate),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowChestplate)
            );
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               "LEGS",
               () -> AxialConfigManager.get().armorHudShowLeggings = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowLeggings),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowLeggings),
               "BOOTS",
               () -> AxialConfigManager.get().armorHudShowBoots = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowBoots),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowBoots)
            );
            yCursor = this.addButtonGrid(
               startX,
               yCursor,
               "DURABILITY",
               () -> AxialConfigManager.get().armorHudShowDurability = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowDurability),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowDurability),
               this.durabilityModeLabel(),
               () -> AxialConfigManager.get().armorHudDurabilityPercent = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudDurabilityPercent),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudDurabilityPercent)
            );
            yCursor = this.addCenteredActionTile(
               startX,
               yCursor,
               "HELD ITEM",
               () -> AxialConfigManager.get().armorHudShowHeldItem = !Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHeldItem),
               () -> Boolean.TRUE.equals(AxialConfigManager.get().armorHudShowHeldItem)
            );
            if (this.armorHudColorsExpanded) {
               yCursor = this.addColorRows(startX, yCursor, AxialConfigScreen.ColorGroup.ARMOR);
            }
      }

      int baseHeight = yCursor + 14;
      if (this.mode == AxialConfigScreen.Mode.MAIN) {
         this.panelHeight = 188;
         this.mainMenuContentHeight = baseHeight;
         int maxScroll = Math.max(0, this.mainMenuContentHeight - 188);
         this.mainMenuScrollOffset = MathHelper.clamp(this.mainMenuScrollOffset, 0, maxScroll);
      } else if (this.mode == AxialConfigScreen.Mode.OPTIONS) {
         this.panelHeight = Math.min(this.height - 32, Math.max(48, baseHeight));
         this.submenuContentHeight = baseHeight;
         this.submenuScrollOffset = 0;
         this.mainMenuContentHeight = 0;
         this.mainMenuScrollOffset = 0;
      } else {
         this.panelHeight = Math.min(this.height - 32, Math.max(48, baseHeight));
         this.submenuContentHeight = baseHeight;
         int maxScroll = Math.max(0, this.submenuContentHeight - this.panelHeight);
         this.submenuScrollOffset = MathHelper.clamp(this.submenuScrollOffset, 0, maxScroll);
         this.mainMenuContentHeight = 0;
         this.mainMenuScrollOffset = 0;
      }

      this.panelTargetY = (this.height - this.panelHeight) / 2;
      if (this.activeColorEditor != null && !this.activeColorEditor.appliesTo(this.mode)) {
         this.activeColorEditor = null;
      }
   }

   private void drawPanel(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      int panelBaseY = this.currentPanelBaseY();
      int panelX = (this.width - this.panelWidth) / 2;
      AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
      AxialUiTheme.drawPanel(context, panelX, panelBaseY, this.panelWidth, this.panelHeight);
      context.drawCenteredTextWithShadow(this.textRenderer, this.title, panelX + this.panelWidth / 2, panelBaseY + 8, -525313);
      if (this.mode != AxialConfigScreen.Mode.MAIN && this.mode != AxialConfigScreen.Mode.MOVE) {
         this.drawBackButton(context, mouseX, mouseY, panelX, panelBaseY);
      }

      this.drawTopNav(context, mouseX, mouseY, panelX, panelBaseY, deltaTicks);
      context.enableScissor(panelX, panelBaseY + 26, panelX + this.panelWidth, panelBaseY + this.panelHeight - 14);

      try {
         if (this.mode == AxialConfigScreen.Mode.OPTIONS) {
            for (AxialConfigScreen.OptionRow row : this.optionRows) {
               row.render(context, mouseX, mouseY, this.textRenderer, panelBaseY);
            }
         } else {
            int scrollOffset = this.getCurrentScrollOffset();
            int viewportHeight = this.currentViewportHeight();

            for (AxialConfigScreen.MenuTile tile : this.tiles) {
               tile.render(context, mouseX, mouseY, this.textRenderer, panelBaseY, scrollOffset, viewportHeight);
            }

            if (this.currentContentHeight() > this.currentViewportHeight()) {
               this.drawScrollBar(context, panelX, panelBaseY);
            }

            if (this.activeColorEditor != null && this.activeColorEditor.appliesTo(this.mode) && this.activeColorEditor.isVisible()) {
               this.activeColorEditor.render(context, mouseX, mouseY, this.colorEditorX(panelBaseY), this.colorEditorY(panelBaseY));
            }
         }
      } finally {
         context.disableScissor();
      }
   }

   private void drawTopNav(DrawContext context, int mouseX, int mouseY, int panelX, int panelBaseY, float deltaTicks) {
      if (this.mode == AxialConfigScreen.Mode.MAIN) {
         float hoverBlend = Math.min(1.0F, deltaTicks * 0.55F);
         this.modsNavHover = this.animateHover(
            this.modsNavHover, this.navButtonHoverTarget(mouseX, mouseY, panelX, panelBaseY, AxialConfigScreen.NavTab.MODS), hoverBlend
         );
         this.optionsNavHover = this.animateHover(
            this.optionsNavHover, this.navButtonHoverTarget(mouseX, mouseY, panelX, panelBaseY, AxialConfigScreen.NavTab.OPTIONS), hoverBlend
         );
         this.moveNavHover = this.animateHover(
            this.moveNavHover, this.navButtonHoverTarget(mouseX, mouseY, panelX, panelBaseY, AxialConfigScreen.NavTab.MOVE), hoverBlend
         );
         int buttonY = Math.max(6, panelBaseY - 18);
         int rowWidth = 156;
         int startX;
         int modsX = startX = panelX + (this.panelWidth - rowWidth) / 2;
         int optionsX = modsX + 52;
         int moveX = optionsX + 52;
         this.drawNavButton(
            context, mouseX, mouseY, modsX, buttonY, 52, AxialConfigScreen.NavTab.MODS, this.mode == AxialConfigScreen.Mode.MAIN, this.modsNavHover
         );
         this.drawNavButton(
            context, mouseX, mouseY, optionsX, buttonY, 52, AxialConfigScreen.NavTab.OPTIONS, this.mode == AxialConfigScreen.Mode.OPTIONS, this.optionsNavHover
         );
         this.drawNavButton(context, mouseX, mouseY, moveX, buttonY, 52, AxialConfigScreen.NavTab.MOVE, false, this.moveNavHover);
      }
   }

   private void drawNavButton(
      DrawContext context, int mouseX, int mouseY, int x, int y, int width, AxialConfigScreen.NavTab tab, boolean active, float hoverAnimation
   ) {
      boolean hovered = this.navButtonContains(mouseX, mouseY, x, y, width, 18);
      int accent = active ? -11216998 : -4625409;
      AxialUiTheme.drawIconButton(context, x, y, width, 18, hovered, false, accent);
      this.drawNavIcon(context, x, y, width, 18, tab);
      this.drawNavHoverLabel(context, mouseX, mouseY, x, y, width, tab, hoverAnimation);
   }

   private void drawNavIcon(DrawContext context, int x, int y, int width, int height, AxialConfigScreen.NavTab tab) {
      int left = x + (width - 10) / 2;
      int top = y + (height - 10) / 2;
      int color = -1379585;
      switch (tab) {
         case MODS:
            context.fill(left, top, left + 2, top + 10, color);
            context.fill(left + 4, top, left + 6, top + 10, color);
            context.fill(left + 8, top, left + 10, top + 10, color);
            break;
         case OPTIONS:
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
         case MOVE:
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

   private void drawNavHoverLabel(DrawContext context, int mouseX, int mouseY, int x, int y, int width, AxialConfigScreen.NavTab tab, float hoverAnimation) {
      if (!(hoverAnimation <= 0.01F)) {
         String label = switch (tab) {
            case MODS -> "MODS";
            case OPTIONS -> "OPTIONS";
            case MOVE -> "MOVE ELEMENTS";
         };
         Text labelText = AxialUiTheme.uiText(label);
         int labelWidth = this.textRenderer.getWidth(labelText);
         int boxWidth = Math.max(width, labelWidth + 16);
         int boxX = x + (width - boxWidth) / 2;
         int boxTop = y + 18 + 1;
         int animatedHeight = Math.max(1, Math.round(16.0F * hoverAnimation));
         int boxBottom = boxTop + animatedHeight;
         context.fill(boxX, boxTop, boxX + boxWidth, boxBottom, -803729622);
         context.fill(boxX + 1, boxTop + 1, boxX + boxWidth - 1, boxTop + 2, 587202559);
         context.drawBorder(boxX, boxTop, boxWidth, animatedHeight, -1064612353);
         if (animatedHeight >= 16) {
            int textX = boxX + (boxWidth - labelWidth) / 2;
            int textY = boxTop + 4;
            context.drawTextWithShadow(this.textRenderer, labelText, textX, textY, -525313);
         }
      }
   }

   private boolean navButtonContains(double mouseX, double mouseY, int x, int y, int width, int height) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   private boolean navButtonContains(double mouseX, double mouseY, int x, int y) {
      return this.navButtonContains(mouseX, mouseY, x, y, 18, 18);
   }

   private boolean handleTopNavClick(double mouseX, double mouseY, int panelBaseY) {
      if (this.mode != AxialConfigScreen.Mode.MAIN) {
         return false;
      } else {
         int panelX = (this.width - this.panelWidth) / 2;
         int buttonY = Math.max(6, panelBaseY - 18);
         int startX;
         int modsX = startX = panelX + (this.panelWidth - 156) / 2;
         int optionsX = modsX + 52;
         int moveX = optionsX + 52;
         if (this.navButtonContains(mouseX, mouseY, modsX, buttonY, 52, 18)) {
            this.openMode(AxialConfigScreen.Mode.MAIN);
            return true;
         } else if (this.navButtonContains(mouseX, mouseY, optionsX, buttonY, 52, 18)) {
            this.openMode(AxialConfigScreen.Mode.OPTIONS);
            return true;
         } else if (this.navButtonContains(mouseX, mouseY, moveX, buttonY, 52, 18)) {
            this.openMode(AxialConfigScreen.Mode.MOVE);
            return true;
         } else {
            return false;
         }
      }
   }

   private void drawBackButton(DrawContext context, int mouseX, int mouseY, int panelX, int panelBaseY) {
      int x = panelX + 14;
      int y = panelBaseY + 4;
      boolean hovered = this.navButtonContains(mouseX, mouseY, x, y, 24, 14);
      AxialUiTheme.drawIconButton(context, x, y, 24, 18, hovered, false, -4625409);
      int color = -1379585;
      int centerX = x + 12;
      int centerY = y + 9;
      context.fill(centerX - 4, centerY - 1, centerX + 2, centerY + 1, color);
      context.fill(centerX - 4, centerY - 3, centerX - 2, centerY + 3, color);
      context.fill(centerX - 4, centerY - 2, centerX - 4, centerY + 2, color);
   }

   private boolean backButtonContains(double mouseX, double mouseY, int panelBaseY) {
      int panelX = (this.width - this.panelWidth) / 2;
      int x = panelX + 14;
      int y = panelBaseY + 4;
      return this.navButtonContains(mouseX, mouseY, x, y, 24, 14);
   }

   private float animateHover(float current, boolean hovered, float step) {
      float target = hovered ? 1.0F : 0.0F;
      return current + (target - current) * Math.min(1.0F, Math.max(0.0F, step));
   }

   private boolean navButtonHoverTarget(double mouseX, double mouseY, int panelX, int panelBaseY, AxialConfigScreen.NavTab tab) {
      int buttonY = Math.max(6, panelBaseY - 18);
      int startX;
      int modsX = startX = panelX + (this.panelWidth - 156) / 2;
      int optionsX = modsX + 52;
      int moveX = optionsX + 52;

      int x = switch (tab) {
         case MODS -> modsX;
         case OPTIONS -> optionsX;
         case MOVE -> moveX;
      };
      return this.navButtonContains(mouseX, mouseY, x, buttonY, 52, 18);
   }

   private boolean canMoveInfoHud() {
      return this.mode == AxialConfigScreen.Mode.MOVE;
   }

   private boolean canMoveSatchelsHud() {
      return this.mode == AxialConfigScreen.Mode.MOVE;
   }

   private boolean canMoveCpsHud() {
      return this.mode == AxialConfigScreen.Mode.MOVE;
   }

   private boolean canMoveArmorHud() {
      return this.mode == AxialConfigScreen.Mode.MOVE;
   }

   private void openMode(AxialConfigScreen.Mode target) {
      if (this.mode != target) {
         assert this.client != null;

         this.client.setScreen(new AxialConfigScreen(this.parent, target));
      }
   }

   private boolean beginMoveDrag(MinecraftClient client, double mouseX, double mouseY) {
      int satchelsHudX = AxialConfigManager.get().satchelsHudX;
      int satchelsHudY = AxialConfigManager.get().satchelsHudY;
      int satchelsHudWidth = SatchelHudRenderer.getWidth(client);
      int satchelsHudHeight = SatchelHudRenderer.getHeight(client);
      if (mouseX >= satchelsHudX
         && mouseX <= satchelsHudX + satchelsHudWidth
         && mouseY >= satchelsHudY
         && mouseY <= satchelsHudY + satchelsHudHeight
         && Boolean.TRUE.equals(AxialConfigManager.get().showSatchelsHud)) {
         this.draggingSatchelsHud = true;
         this.dragOffsetX = (int)mouseX - satchelsHudX;
         this.dragOffsetY = (int)mouseY - satchelsHudY;
         return true;
      } else {
         if (Boolean.TRUE.equals(AxialConfigManager.get().showCps)) {
            int cpsHudX = AxialConfigManager.get().cpsHudX;
            int cpsHudY = AxialConfigManager.get().cpsHudY;
            int cpsHudWidth = CpsHudRenderer.getWidth(client);
            int cpsHudHeight = CpsHudRenderer.getHeight(client);
            if (mouseX >= cpsHudX && mouseX <= cpsHudX + cpsHudWidth && mouseY >= cpsHudY && mouseY <= cpsHudY + cpsHudHeight) {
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
            if (mouseX >= armorHudX && mouseX <= armorHudX + armorHudWidth && mouseY >= armorHudY && mouseY <= armorHudY + armorHudHeight) {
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
            if (mouseX >= hudX && mouseX <= hudX + hudWidth && mouseY >= hudY && mouseY <= hudY + hudHeight) {
               this.draggingHud = true;
               this.dragOffsetX = (int)mouseX - hudX;
               this.dragOffsetY = (int)mouseY - hudY;
               return true;
            }
         }

         return false;
      }
   }

   private void drawLogo(DrawContext context) {
      if (this.activeColorEditor == null || !this.activeColorEditor.appliesTo(this.mode) || !this.activeColorEditor.isVisible()) {
         if (this.mode == AxialConfigScreen.Mode.MOVE) {
            int logoX = (this.width - 120) / 2;
            int logoY = (this.height - 59) / 2;
            context.drawTexture( MENU_LOGO, logoX, logoY, 0.0F, 0.0F, 120, 59, 120, 59);
         } else {
            int logoX = (this.width - 120) / 2;
            int logoY = Math.max(6, this.currentPanelBaseY() - 59 - 18);
            context.drawTexture( MENU_LOGO, logoX, logoY, 0.0F, 0.0F, 120, 59, 120, 59);
         }
      }
   }

   private void renderMoveMode(DrawContext context, MinecraftClient client) {
      AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
      this.drawMoveGuides(context);
      this.drawCenteredMoveLogo(context);
   }

   private void drawMoveGuides(DrawContext context) {
      int centerX = this.width / 2;
      int centerY = this.height / 2;
      context.fill(centerX, 0, centerX + 1, this.height, -16777216);
      context.fill(0, centerY, this.width, centerY + 1, -16777216);
   }

   private void drawCenteredMoveLogo(DrawContext context) {
      int logoX = (this.width - 120) / 2;
      int logoY = (this.height - 59) / 2;
      context.drawTexture( MENU_LOGO, logoX, logoY, 0.0F, 0.0F, 120, 59, 120, 59);
   }

   private void addToggleTile(int x, int y, String label, AxialConfigScreen.BooleanSupplier getter, AxialConfigScreen.BooleanConsumer setter) {
      this.tiles
         .add(new AxialConfigScreen.MenuTile(x, y, 144, 20, label, AxialConfigScreen.MenuTile.Kind.TOGGLE, getter, setter, null, null, null, null, null, null));
   }

   private void addOptionRow(int x, int y, String label, AxialConfigScreen.BooleanSupplier getter, AxialConfigScreen.BooleanConsumer setter) {
      this.optionRows.add(new AxialConfigScreen.OptionRow(x, y, this.panelWidth - 28, label, getter, setter));
   }

   private void addColorOptionRow(int x, int y, String label, AxialConfigScreen.ColorGetter getter, AxialConfigScreen.ColorSetter setter) {
      this.optionRows.add(new AxialConfigScreen.OptionRow(x, y, this.panelWidth - 28, label, getter, setter));
   }

   private void addActionTile(int x, int y, String label, Runnable action, AxialConfigScreen.BooleanSupplier accentGetter) {
      this.tiles
         .add(
            new AxialConfigScreen.MenuTile(
               x, y, 144, 20, label, AxialConfigScreen.MenuTile.Kind.ACTION, null, null, action, accentGetter, null, null, null, null
            )
         );
   }

   private void addDisabledActionTile(int x, int y, String label) {
      this.tiles
         .add(new AxialConfigScreen.MenuTile(x, y, 144, 20, label, AxialConfigScreen.MenuTile.Kind.ACTION, null, null, null, null, null, null, null, null));
   }

   private int addWideActionTile(int x, int y, String label, Runnable action, AxialConfigScreen.BooleanSupplier accentGetter) {
      int fullWidth = this.panelWidth + this.panelWidth + -28;
      this.tiles
         .add(
            new AxialConfigScreen.MenuTile(
               x, y, fullWidth, 20, label, AxialConfigScreen.MenuTile.Kind.ACTION, null, null, action, accentGetter, null, null, null, null
            )
         );
      return y + 20 + 8;
   }

   private int addCenteredActionTile(int startX, int y, String label, Runnable action, AxialConfigScreen.BooleanSupplier accentGetter) {
      this.addActionTile(startX + 144 + 8, y, label, action, accentGetter);
      return y + 20 + 8;
   }

   private int addCenteredToggleTile(int startX, int y, String label, AxialConfigScreen.BooleanSupplier getter, AxialConfigScreen.BooleanConsumer setter) {
      this.addToggleTile(startX + 144 + 8, y, label, getter, setter);
      return y + 20 + 8;
   }

   private int addButtonGrid(
      int startX,
      int startY,
      String leftLabel,
      Runnable leftAction,
      AxialConfigScreen.BooleanSupplier leftAccentGetter,
      String rightLabel,
      Runnable rightAction,
      AxialConfigScreen.BooleanSupplier rightAccentGetter
   ) {
      this.addActionTile(startX, startY, leftLabel, leftAction, leftAccentGetter);
      this.addActionTile(startX + 144 + 8, startY, rightLabel, rightAction, rightAccentGetter);
      return startY + 20 + 8;
   }

   private int addButtonRow(
      int startX,
      int startY,
      String firstLabel,
      Runnable firstAction,
      AxialConfigScreen.BooleanSupplier firstAccentGetter,
      String secondLabel,
      Runnable secondAction,
      AxialConfigScreen.BooleanSupplier secondAccentGetter,
      String thirdLabel,
      Runnable thirdAction,
      AxialConfigScreen.BooleanSupplier thirdAccentGetter
   ) {
      this.addActionTile(startX, startY, firstLabel, firstAction, firstAccentGetter);
      this.addActionTile(startX + 144 + 8, startY, secondLabel, secondAction, secondAccentGetter);
      if (thirdLabel != null && thirdAction != null) {
         this.addActionTile(startX + 304, startY, thirdLabel, thirdAction, thirdAccentGetter);
      }

      return startY + 20 + 8;
   }

   private int addColorRows(int startX, int startY, AxialConfigScreen.ColorGroup group) {
      int fullWidth = this.panelWidth - 28;
      int var7;
      if (group == AxialConfigScreen.ColorGroup.HUD) {
         var7 = this.addColorRow(
            startX,
            startY,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.HUD_INFO_TITLE,
            "INFO TITLE",
            () -> AxialConfigManager.get().informationHudTitleColor,
            value -> AxialConfigManager.get().informationHudTitleColor = value
         );
         var7 = this.addColorRow(
            startX,
            var7,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.HUD_CHARGE_MIN,
            "CHARGE / MIN",
            () -> AxialConfigManager.get().informationHudChargeColor,
            value -> AxialConfigManager.get().informationHudChargeColor = value
         );
         var7 = this.addColorRow(
            startX,
            var7,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.HUD_XP_MIN,
            "XP / MIN",
            () -> AxialConfigManager.get().informationHudXpColor,
            value -> AxialConfigManager.get().informationHudXpColor = value
         );
      } else if (group == AxialConfigScreen.ColorGroup.FISSURE) {
         var7 = this.addColorRow(
            startX,
            startY,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.FISSURE_DISPLAY,
            "RUPTURE",
            () -> AxialConfigManager.get().fissureHighlightColor,
            value -> AxialConfigManager.get().fissureHighlightColor = value
         );
      } else if (group == AxialConfigScreen.ColorGroup.CPS) {
         var7 = this.addColorRow(
            startX,
            startY,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.CPS_TITLE,
            "TITLE",
            () -> AxialConfigManager.get().cpsHudTitleColor,
            value -> AxialConfigManager.get().cpsHudTitleColor = value
         );
         var7 = this.addColorRow(
            startX,
            var7,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.CPS_DISPLAY,
            "CPS",
            () -> AxialConfigManager.get().cpsHudColor,
            value -> AxialConfigManager.get().cpsHudColor = value
         );
      } else if (group == AxialConfigScreen.ColorGroup.ARMOR) {
         var7 = this.addColorRow(
            startX,
            startY,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.ARMOR_DISPLAY,
            "ARMOR",
            () -> AxialConfigManager.get().armorHudColor,
            value -> AxialConfigManager.get().armorHudColor = value
         );
         var7 = this.addColorRow(
            startX,
            var7,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.ARMOR_DURABILITY,
            "DURABILITY",
            () -> AxialConfigManager.get().armorHudDurabilityColor,
            value -> AxialConfigManager.get().armorHudDurabilityColor = value
         );
      } else {
         var7 = this.addColorRow(
            startX,
            startY,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.SATCHEL_TITLE,
            "SATCHEL TITLE",
            () -> AxialConfigManager.get().satchelHudTitleColor,
            value -> AxialConfigManager.get().satchelHudTitleColor = value
         );
         var7 = this.addColorRow(
            startX,
            var7,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.SATCHEL_COUNT,
            "SATCHEL COUNT",
            () -> AxialConfigManager.get().satchelHudCountColor,
            value -> AxialConfigManager.get().satchelHudCountColor = value
         );
         var7 = this.addColorRow(
            startX,
            var7,
            fullWidth,
            group,
            AxialConfigScreen.ColorTarget.SATCHEL_EMPTY,
            "SATCHEL EMPTY",
            () -> AxialConfigManager.get().satchelHudEmptyColor,
            value -> AxialConfigManager.get().satchelHudEmptyColor = value
         );
      }

      return var7;
   }

   private void addColorTile(
      int x,
      int y,
      int width,
      String label,
      AxialConfigScreen.ColorGroup group,
      AxialConfigScreen.ColorTarget target,
      AxialConfigScreen.ColorGetter getter,
      AxialConfigScreen.ColorSetter setter
   ) {
      this.tiles
         .add(
            new AxialConfigScreen.MenuTile(x, y, width, 20, label, AxialConfigScreen.MenuTile.Kind.COLOR, null, null, null, null, getter, setter, group, target)
         );
   }

   private int addColorRow(
      int startX,
      int y,
      int width,
      AxialConfigScreen.ColorGroup group,
      AxialConfigScreen.ColorTarget target,
      String label,
      AxialConfigScreen.ColorGetter getter,
      AxialConfigScreen.ColorSetter setter
   ) {
      this.addColorTile(startX, y, width, label, group, target, getter, setter);
      int nextY = y + 20 + 8;
      if (this.shouldPlaceEditorAfter(group, target)) {
         this.activeColorEditorTopY = nextY;
         nextY += 208;
      }

      return nextY;
   }

   private boolean shouldPlaceEditorAfter(AxialConfigScreen.ColorGroup group, AxialConfigScreen.ColorTarget target) {
      return this.activeColorEditor != null
         && this.activeColorEditor.appliesTo(this.mode)
         && this.activeColorEditor.isVisible()
         && this.activeColorEditor.group == group
         && this.activeColorEditor.target == target;
   }

   private int colorEditorX(int panelBaseY) {
      return (this.width - this.panelWidth) / 2 + 14;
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
      return Math.round((1.0F - easeOutCubic(this.openAnimation)) * (this.height - this.panelTargetY));
   }

   private int currentContentHeight() {
      if (this.mode == AxialConfigScreen.Mode.MAIN) {
         return this.mainMenuContentHeight;
      } else {
         return this.mode == AxialConfigScreen.Mode.OPTIONS ? 30 + this.optionRows.size() * 30 + 18 : this.submenuContentHeight;
      }
   }

   private int currentViewportHeight() {
      return Math.round(this.panelHeightAnimated);
   }

   private int getCurrentScrollOffset() {
      return this.mode == AxialConfigScreen.Mode.MAIN ? this.mainMenuScrollOffset : this.submenuScrollOffset;
   }

   private void setCurrentScrollOffset(int value, int maxScroll) {
      int clamped = MathHelper.clamp(value, 0, maxScroll);
      if (this.mode == AxialConfigScreen.Mode.MAIN) {
         this.mainMenuScrollOffset = clamped;
      } else {
         this.submenuScrollOffset = clamped;
      }
   }

   private void scrollCurrentToEnd() {
      if (this.mode == AxialConfigScreen.Mode.MAIN) {
         this.mainMenuScrollOffset = Integer.MAX_VALUE;
      } else {
         this.submenuScrollOffset = Integer.MAX_VALUE;
      }
   }

   private void drawScrollBar(DrawContext context, int panelX, int panelBaseY) {
      int viewportTop = panelBaseY + 30;
      int viewportBottom = panelBaseY + this.currentViewportHeight() - 18;
      int viewportHeight = viewportBottom - viewportTop;
      int contentHeight = Math.max(viewportHeight + 1, this.currentContentHeight() - 30 - 18);
      int maxScroll = Math.max(1, contentHeight - viewportHeight);
      int trackX = panelX + this.panelWidth - 4 - 8;
      int thumbHeight = Math.max(18, Math.round(viewportHeight * ((float)viewportHeight / contentHeight)));
      int thumbTravel = Math.max(1, viewportHeight - thumbHeight);
      int thumbY = viewportTop + Math.round((float)this.getCurrentScrollOffset() / maxScroll * thumbTravel);
      context.fill(trackX, viewportTop, trackX + 4, viewportTop + viewportHeight, 721420287);
      context.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, -1598460929);
   }

   private static float easeOutCubic(float value) {
      float inverse = 1.0F - MathHelper.clamp(value, 0.0F, 1.0F);
      return 1.0F - inverse * inverse * inverse;
   }

   private int currentPanelBaseY() {
      return Math.round((this.height - this.panelHeightAnimated) / 2.0F) + this.visiblePanelOffset();
   }

   private void applyMovePosition(MinecraftClient client, AxialConfigScreen.HudTarget target, int desiredX, int desiredY) {
      switch (target) {
         case INFO: {
            int maxX = Math.max(0, this.width - AxialHudRenderer.getWidth(client));
            int maxY = Math.max(0, this.height - AxialHudRenderer.getHeight(client));
            AxialConfigManager.get().hudX = this.snapPositionX(desiredX, AxialHudRenderer.getWidth(client), maxX);
            AxialConfigManager.get().hudY = this.snapPositionY(desiredY, AxialHudRenderer.getHeight(client), maxY);
            break;
         }
         case SATCHELS: {
            int maxX = Math.max(0, this.width - SatchelHudRenderer.getWidth(client));
            int maxY = Math.max(0, this.height - SatchelHudRenderer.getHeight(client));
            AxialConfigManager.get().satchelsHudX = this.snapPositionX(desiredX, SatchelHudRenderer.getWidth(client), maxX);
            AxialConfigManager.get().satchelsHudY = this.snapPositionY(desiredY, SatchelHudRenderer.getHeight(client), maxY);
            break;
         }
         case CPS: {
            int maxX = Math.max(0, this.width - CpsHudRenderer.getWidth(client));
            int maxY = Math.max(0, this.height - CpsHudRenderer.getHeight(client));
            AxialConfigManager.get().cpsHudX = this.snapPositionX(desiredX, CpsHudRenderer.getWidth(client), maxX);
            AxialConfigManager.get().cpsHudY = this.snapPositionY(desiredY, CpsHudRenderer.getHeight(client), maxY);
            break;
         }
         case ARMOR: {
            int maxX = Math.max(0, this.width - ArmorHudRenderer.getWidth(client));
            int maxY = Math.max(0, this.height - ArmorHudRenderer.getHeight(client));
            AxialConfigManager.get().armorHudX = this.snapPositionX(desiredX, ArmorHudRenderer.getWidth(client), maxX);
            AxialConfigManager.get().armorHudY = this.snapPositionY(desiredY, ArmorHudRenderer.getHeight(client), maxY);
         }
      }
   }

   private int snapPositionX(int desired, int elementSize, int maxValue) {
      int snapped = desired;
      float elementCenter = desired + elementSize / 2.0F;
      int centerLine = this.width / 2;
      if (Math.abs(elementCenter - centerLine) <= 8.0F) {
         snapped = Math.round(centerLine - elementSize / 2.0F);
      }

      return MathHelper.clamp(snapped, 0, maxValue);
   }

   private int snapPositionY(int desired, int elementSize, int maxValue) {
      int snapped = desired;
      float elementCenter = desired + elementSize / 2.0F;
      int centerLine = this.height / 2;
      if (Math.abs(elementCenter - centerLine) <= 8.0F) {
         snapped = Math.round(centerLine - elementSize / 2.0F);
      }

      return MathHelper.clamp(snapped, 0, maxValue);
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

   private static String titleForMode(AxialConfigScreen.Mode mode) {
      return switch (mode) {
         case MAIN -> "MODS";
         case OPTIONS -> "OPTIONS";
         case MOVE -> "MOVE";
         case HUD -> "HUD";
         case SATCHEL -> "SATCHEL HELPER";
         case FISSURE -> "RUPTURE HIGHLIGHTS";
         case CPS -> "CPS";
         case ARMOR -> "ARMOR HUD";
         default -> "MOD NAVIGATION";
      };
   }

   @Environment(EnvType.CLIENT)
   private interface BooleanConsumer {
      void accept(boolean var1);
   }

   @Environment(EnvType.CLIENT)
   private interface BooleanSupplier {
      boolean getAsBoolean();
   }

   @Environment(EnvType.CLIENT)
   private interface ColorGetter {
      int get();
   }

   @Environment(EnvType.CLIENT)
   private static enum ColorGroup {
      HUD,
      SATCHEL,
      FISSURE,
      CPS,
      ARMOR;
   }

   @Environment(EnvType.CLIENT)
   private interface ColorSetter {
      void set(int var1);
   }

   @Environment(EnvType.CLIENT)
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

   @Environment(EnvType.CLIENT)
   private static enum HudTarget {
      INFO,
      SATCHELS,
      CPS,
      ARMOR;
   }

   @Environment(EnvType.CLIENT)
   private final class InlineColorEditor {
      private final AxialConfigScreen.ColorGroup group;
      private final AxialConfigScreen.ColorTarget target;
      private final String label;
      private final AxialConfigScreen.ColorSetter setter;
      private final int initialColor;
      private String hexInput;
      private boolean hexFocused;
      private float hue;
      private float saturation;
      private float value;
      private boolean draggingSquare;
      private long donePressedUntilMs;
      private long resetPressedUntilMs;

      private InlineColorEditor(
         AxialConfigScreen.ColorGroup group, AxialConfigScreen.ColorTarget target, String label, int initialColor, AxialConfigScreen.ColorSetter setter
      ) {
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

      private boolean appliesTo(AxialConfigScreen.Mode mode) {
         return switch (mode) {
            case MAIN -> false;
            default -> false;
            case HUD -> this.group == AxialConfigScreen.ColorGroup.HUD;
            case SATCHEL -> this.group == AxialConfigScreen.ColorGroup.SATCHEL;
            case FISSURE -> this.group == AxialConfigScreen.ColorGroup.FISSURE;
            case CPS -> this.group == AxialConfigScreen.ColorGroup.CPS;
            case ARMOR -> this.group == AxialConfigScreen.ColorGroup.ARMOR;
         };
      }

      private boolean isVisible() {
         return switch (this.group) {
            case HUD -> AxialConfigScreen.this.hudColorsExpanded;
            case SATCHEL -> AxialConfigScreen.this.satchelColorsExpanded;
            case FISSURE -> AxialConfigScreen.this.fissureColorsExpanded;
            case CPS -> AxialConfigScreen.this.cpsColorsExpanded;
            case ARMOR -> AxialConfigScreen.this.armorHudColorsExpanded;
         };
      }

      private void render(DrawContext context, int mouseX, int mouseY, int x, int y) {
         int width = AxialConfigScreen.this.panelWidth - 36;
         int squareY = y + 28;
         int hueX = x + 96 + 8;
         int previewY = squareY + 96 + 8;
         int hexY = previewY + 18 + 4;
         int buttonsY = hexY + 18;
         context.fill(x, y, x + width, y + 198, -2146364380);
         context.fill(x, y, x + width, y + 1, -1602430977);
         context.drawBorder(x, y, width, 198, -1435661364);
         context.drawTextWithShadow(AxialConfigScreen.this.textRenderer, AxialUiTheme.uiText((this.label + " COLOR").toUpperCase()), x + 8, y + 4, -525313);
         context.drawTextWithShadow(AxialConfigScreen.this.textRenderer, AxialUiTheme.uiText("DRAG THE SQUARE OR HUE STRIP."), x + 8, y + 16, -3745550);
         this.drawColorSquare(context, x, squareY);
         this.drawHueStrip(context, hueX, squareY);
         this.drawSelectionMarkers(context, x, squareY, hueX, squareY);
         this.drawPreview(context, x, previewY, width);
         this.drawHexBox(context, x, hexY, width, mouseX, mouseY);
         this.drawButtons(context, mouseX, mouseY, x, buttonsY);
      }

      private boolean mouseClicked(double mouseX, double mouseY, int x, int y) {
         if (!this.isVisible()) {
            return false;
         } else if (this.insideSquare(mouseX, mouseY, x, y)) {
            this.draggingSquare = true;
            this.updateSquare((int)mouseX, (int)mouseY, x, y);
            return true;
         } else if (this.insideHueStrip(mouseX, mouseY, x, y)) {
            this.updateHue((int)mouseY, x, y);
            return true;
         } else {
            int hexY = y + 28 + 96 + 8 + 18 + 4;
            if (this.insideHexBox(mouseX, mouseY, x, hexY)) {
               this.hexFocused = true;
               this.hexInput = this.toHexString(this.currentColor());
               return true;
            } else {
               int doneY = hexY + 18;
               int resetX = x + 90;
               if (this.insideButton(mouseX, mouseY, x, doneY)) {
                  this.donePressedUntilMs = System.currentTimeMillis() + 140L;
                  AxialUiTheme.playButtonClickSound();
                  AxialConfigScreen.this.activeColorEditor = null;
                  AxialConfigManager.save();
                  return true;
               } else if (this.insideButton(mouseX, mouseY, resetX, doneY)) {
                  this.resetPressedUntilMs = System.currentTimeMillis() + 140L;
                  AxialUiTheme.playButtonClickSound();
                  this.setColor(this.initialColor);
                  this.pushColor();
                  return true;
               } else {
                  return false;
               }
            }
         }
      }

      private boolean mouseDragged(double mouseX, double mouseY, int x, int y) {
         if (this.draggingSquare) {
            this.updateSquare((int)mouseX, (int)mouseY, x, y);
            return true;
         } else if (this.insideHueStrip(mouseX, mouseY, x, y)) {
            this.updateHue((int)mouseY, x, y);
            return true;
         } else {
            return false;
         }
      }

      private boolean mouseReleased(int button) {
         if (this.draggingSquare && button == 0) {
            this.draggingSquare = false;
            return true;
         } else {
            return false;
         }
      }

      private boolean keyPressed(int axialKey, int axialScan, int axialMods) { return keyPressed(new KeyInput(axialKey,axialScan,axialMods)); }
    private boolean keyPressed(KeyInput input) {
         if (input.isEscape()) {
            this.hexFocused = false;
            AxialConfigScreen.this.activeColorEditor = null;
            return true;
         } else if (!this.hexFocused) {
            return false;
         } else if (input.isEnter()) {
            this.hexFocused = false;
            this.applyHexInput();
            return true;
         } else if (input.getKeycode() == 259 && !this.hexInput.isEmpty()) {
            this.hexInput = this.hexInput.substring(0, this.hexInput.length() - 1);
            if (!this.hexInput.isEmpty()) {
               this.applyHexInput();
            }

            return true;
         } else if (input.isPaste()) {
            MinecraftClient client = MinecraftClient.getInstance();
            String clipboard;
            String pasted;
            if (client.keyboard != null && (clipboard = client.keyboard.getClipboard()) != null && !(pasted = this.normalizeHex(clipboard)).isEmpty()) {
               this.hexInput = pasted.substring(0, Math.min(6, pasted.length()));
               this.applyHexInput();
            }

            return true;
         } else if (input.isCopy()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.keyboard != null) {
               client.keyboard.setClipboard("#" + this.hexInput);
            }

            return true;
         } else {
            return false;
         }
      }

      private boolean charTyped(char axialChar, int axialMods) { return charTyped(new CharInput(axialChar,axialMods)); }
    private boolean charTyped(CharInput input) {
         if (!this.hexFocused) {
            return false;
         } else {
            String typed = input.asString();
            if (typed != null && typed.length() == 1 && this.isHexChar(typed.charAt(0)) && this.hexInput.length() < 6) {
               this.hexInput = this.hexInput + Character.toUpperCase(typed.charAt(0));
               this.applyHexInput();
               return true;
            } else {
               return false;
            }
         }
      }

      private void drawButtons(DrawContext context, int mouseX, int mouseY, int x, int y) {
         boolean doneHovered = this.insideButton(mouseX, mouseY, x, y);
         boolean resetHovered = this.insideButton(mouseX, mouseY, x + 90, y);
         boolean donePressed = System.currentTimeMillis() < this.donePressedUntilMs;
         boolean resetPressed = System.currentTimeMillis() < this.resetPressedUntilMs;
         AxialUiTheme.drawButton(context, AxialConfigScreen.this.textRenderer, x, y, 80, 16, "Done", "", doneHovered, donePressed, -4625409);
         AxialUiTheme.drawButton(context, AxialConfigScreen.this.textRenderer, x + 90, y, 80, 16, "Reset", "", resetHovered, resetPressed, -36224);
      }

      private void drawHexBox(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
         boolean hovered = this.insideHexBox(mouseX, mouseY, x, y);
         int border = this.hexFocused ? -2493697 : (hovered ? -7489050 : -1334998068);
         context.fill(x, y, x + width, y + 18, -1710155738);
         context.fill(x + 1, y + 1, x + width - 1, y + 2, 889192447);
         context.drawBorder(x, y, width, 18, border);
         String valueText = this.hexInput.isEmpty() ? "#" : "#" + this.hexInput;
         int textColor = this.hexFocused ? -525313 : -3745550;
         int textY = y + 4;
         context.drawTextWithShadow(AxialConfigScreen.this.textRenderer, AxialUiTheme.uiText("HEX"), x + 6, textY, -3745550);
         context.drawTextWithShadow(AxialConfigScreen.this.textRenderer, AxialUiTheme.uiText(valueText), x + 44, textY, textColor);
         if (this.hexFocused) {
            int caretX = x + 44 + AxialConfigScreen.this.textRenderer.getWidth(valueText);
            context.drawTextWithShadow(AxialConfigScreen.this.textRenderer, AxialUiTheme.uiText("_"), caretX, textY, textColor);
         }
      }

      private void updateSquare(int mouseX, int mouseY, int x, int y) {
         int squareY = y + 28;
         float newSaturation = (mouseX - x) / 96.0F;
         float newValue = 1.0F - (mouseY - squareY) / 96.0F;
         this.saturation = MathHelper.clamp(newSaturation, 0.0F, 1.0F);
         this.value = MathHelper.clamp(newValue, 0.0F, 1.0F);
         this.pushColor();
         this.hexInput = this.toHexString(this.currentColor());
      }

      private void updateHue(int mouseY, int x, int y) {
         int hueY = y + 28;
         float newHue = (mouseY - hueY) / 96.0F;
         this.hue = MathHelper.clamp(newHue, 0.0F, 1.0F);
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
         return 0xFF000000 | MathHelper.hsvToRgb(this.hue, this.saturation, this.value);
      }

      private void drawPreview(DrawContext context, int x, int y, int width) {
         int previewColor = this.currentColor();
         context.fill(x, y, x + width, y + 18, -1441786332);
         context.drawBorder(x, y, width, 18, -1871868980);
         context.fill(x + 4, y + 4, x + 22, y + 18, previewColor);
      }

      private void drawColorSquare(DrawContext context, int x, int y) {
         for (int row = 0; row < 96; row++) {
            float rowValue = 1.0F - row / 95.0F;

            for (int col = 0; col < 96; col++) {
               float colSaturation = col / 95.0F;
               int color = 0xFF000000 | MathHelper.hsvToRgb(this.hue, colSaturation, rowValue);
               context.fill(x + col, y + row, x + col + 1, y + row + 1, color);
            }
         }

         context.drawBorder(x, y, 96, 96, -1325925377);
      }

      private void drawHueStrip(DrawContext context, int x, int y) {
         for (int row = 0; row < 96; row++) {
            float rowHue = row / 95.0F;
            int color = 0xFF000000 | MathHelper.hsvToRgb(rowHue, 1.0F, 1.0F);
            context.fill(x, y + row, x + 12, y + row + 1, color);
         }

         context.drawBorder(x, y, 12, 96, -1325925377);
      }

      private void drawSelectionMarkers(DrawContext context, int squareX, int squareY, int hueX, int hueY) {
         int markerX = squareX + Math.round(this.saturation * 95.0F);
         int markerY = squareY + Math.round((1.0F - this.value) * 95.0F);
         context.drawHorizontalLine(markerX - 3, markerX + 3, markerY, -1);
         context.drawVerticalLine(markerX, markerY - 3, markerY + 3, -1);
         int hueMarkerY = hueY + Math.round(this.hue * 95.0F);
         context.drawHorizontalLine(hueX - 2, hueX + 12 + 1, hueMarkerY, -1);
      }

      private boolean insideSquare(double mouseX, double mouseY, int x, int y) {
         int squareY = y + 28;
         return mouseX >= x && mouseX <= x + 96 && mouseY >= squareY && mouseY <= squareY + 96;
      }

      private boolean insideHueStrip(double mouseX, double mouseY, int x, int y) {
         int stripX = x + 96 + 8;
         int stripY = y + 28;
         return mouseX >= stripX && mouseX <= stripX + 12 && mouseY >= stripY && mouseY <= stripY + 96;
      }

      private boolean insideHexBox(double mouseX, double mouseY, int x, int y) {
         return mouseX >= x && mouseX <= x + AxialConfigScreen.this.panelWidth - 36 && mouseY >= y && mouseY <= y + 18;
      }

      private boolean insideButton(double mouseX, double mouseY, int x, int y) {
         return mouseX >= x && mouseX <= x + 80 && mouseY >= y && mouseY <= y + 16;
      }

      private void applyHexInput() {
         String normalized = this.normalizeHex(this.hexInput);
         if (normalized.length() < 6) {
            this.hexInput = normalized;
         } else {
            int color = Integer.parseInt(normalized.substring(0, 6), 16);
            this.setColor(0xFF000000 | color);
            this.pushColor();
         }
      }

      private String normalizeHex(String value) {
         if (value == null) {
            return "";
         } else {
            String normalized = value.trim().toUpperCase();
            if (normalized.startsWith("#")) {
               normalized = normalized.substring(1);
            }

            StringBuilder builder = new StringBuilder();

            for (int index = 0; index < normalized.length(); index++) {
               char chr = normalized.charAt(index);
               if (this.isHexChar(chr) && builder.length() < 6) {
                  builder.append(chr);
               }
            }

            return builder.toString();
         }
      }

      private boolean isHexChar(char chr) {
         return chr >= '0' && chr <= '9' || chr >= 'A' && chr <= 'F' || chr >= 'a' && chr <= 'f';
      }

      private String toHexString(int argb) {
         return String.format("%06X", argb & 16777215);
      }
   }

   @Environment(EnvType.CLIENT)
   private final class MenuTile {
      private final int x;
      private final int y;
      private final int width;
      private final int height;
      private final String label;
      private final AxialConfigScreen.MenuTile.Kind kind;
      private final AxialConfigScreen.BooleanSupplier toggleGetter;
      private final AxialConfigScreen.BooleanConsumer toggleSetter;
      private final Runnable action;
      private final AxialConfigScreen.BooleanSupplier accentGetter;
      private final AxialConfigScreen.ColorGetter colorGetter;
      private final AxialConfigScreen.ColorSetter colorSetter;
      private final AxialConfigScreen.ColorGroup colorGroup;
      private final AxialConfigScreen.ColorTarget colorTarget;
      private long pressedUntilMs;

      private MenuTile(
         int x,
         int y,
         int width,
         int height,
         String label,
         AxialConfigScreen.MenuTile.Kind kind,
         AxialConfigScreen.BooleanSupplier toggleGetter,
         AxialConfigScreen.BooleanConsumer toggleSetter,
         Runnable action,
         AxialConfigScreen.BooleanSupplier accentGetter,
         AxialConfigScreen.ColorGetter colorGetter,
         AxialConfigScreen.ColorSetter colorSetter,
         AxialConfigScreen.ColorGroup colorGroup,
         AxialConfigScreen.ColorTarget colorTarget
      ) {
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
         return drawY + this.height >= viewportTop && drawY <= viewportBottom
            ? mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= drawY && mouseY <= drawY + this.height
            : false;
      }

      void activate() {
         this.pressedUntilMs = System.currentTimeMillis() + 140L;
         AxialUiTheme.playButtonClickSound();
         if (this.kind == AxialConfigScreen.MenuTile.Kind.TOGGLE) {
            this.toggleSetter.accept(!this.toggleGetter.getAsBoolean());
            AxialConfigManager.save();
         } else if (this.kind == AxialConfigScreen.MenuTile.Kind.COLOR) {
            if (AxialConfigScreen.this.activeColorEditor != null
               && AxialConfigScreen.this.activeColorEditor.group == this.colorGroup
               && AxialConfigScreen.this.activeColorEditor.target == this.colorTarget
               && AxialConfigScreen.this.activeColorEditor.isVisible()) {
               AxialConfigScreen.this.activeColorEditor = null;
            } else {
               AxialConfigScreen.this.activeColorEditor = AxialConfigScreen.this.new InlineColorEditor(
                  this.colorGroup, this.colorTarget, this.label, this.colorGetter.get(), this.colorSetter
               );
            }
         } else if (this.action != null) {
            this.action.run();
         }
      }

      void render(DrawContext context, int mouseX, int mouseY, TextRenderer textRenderer, int panelBaseY, int scrollOffset, int viewportHeight) {
         int drawY = panelBaseY + this.y - scrollOffset;
         int viewportTop = panelBaseY + 30;
         int viewportBottom = panelBaseY + viewportHeight - 18;
         if (drawY + this.height >= viewportTop && drawY <= viewportBottom) {
            boolean hovered = this.contains(mouseX, mouseY, panelBaseY, scrollOffset, viewportHeight);
            boolean pressed = System.currentTimeMillis() < this.pressedUntilMs;
            int accent = this.kind == AxialConfigScreen.MenuTile.Kind.TOGGLE
               ? (this.toggleGetter.getAsBoolean() ? -11216998 : -36224)
               : (
                  this.kind == AxialConfigScreen.MenuTile.Kind.COLOR
                     ? -4625409
                     : (this.action == null ? -8355712 : (this.accentGetter != null ? (this.accentGetter.getAsBoolean() ? -11216998 : -36224) : -4625409))
               );
            AxialUiTheme.drawButton(context, textRenderer, this.x, drawY, this.width, this.height, this.label, "", hovered, pressed, accent);
         }
      }

      @Environment(EnvType.CLIENT)
      private static enum Kind {
         TOGGLE,
         ACTION,
         COLOR;
      }
   }

   @Environment(EnvType.CLIENT)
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

   @Environment(EnvType.CLIENT)
   private static enum NavTab {
      MODS,
      OPTIONS,
      MOVE;
   }

   @Environment(EnvType.CLIENT)
   private final class OptionRow {
      private final AxialConfigScreen.OptionRow.Kind kind;
      private final int x;
      private final int y;
      private final int width;
      private final String label;
      private final AxialConfigScreen.BooleanSupplier getter;
      private final AxialConfigScreen.BooleanConsumer setter;
      private final AxialConfigScreen.ColorGetter colorGetter;
      private final AxialConfigScreen.ColorSetter colorSetter;
      private long pressedUntilMs;

      private OptionRow(int x, int y, int width, String label, AxialConfigScreen.BooleanSupplier getter, AxialConfigScreen.BooleanConsumer setter) {
         this.kind = AxialConfigScreen.OptionRow.Kind.TOGGLE;
         this.x = x;
         this.y = y;
         this.width = width;
         this.label = label;
         this.getter = getter;
         this.setter = setter;
         this.colorGetter = null;
         this.colorSetter = null;
      }

      private OptionRow(int x, int y, int width, String label, AxialConfigScreen.ColorGetter colorGetter, AxialConfigScreen.ColorSetter colorSetter) {
         this.kind = AxialConfigScreen.OptionRow.Kind.COLOR;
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
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= drawY && mouseY <= drawY + 20;
      }

      void activate() {
         this.pressedUntilMs = System.currentTimeMillis() + 140L;
         AxialUiTheme.playButtonClickSound();
         if (this.kind == AxialConfigScreen.OptionRow.Kind.TOGGLE) {
            this.setter.accept(!this.getter.getAsBoolean());
            AxialConfigManager.save();
         } else {
            MinecraftClient.getInstance().setScreen(new HudColorPickerScreen(AxialConfigScreen.this, this.label, this.colorGetter.get(), value -> {
               this.colorSetter.set(value);
               AxialConfigManager.save();
            }));
         }
      }

      void render(DrawContext context, int mouseX, int mouseY, TextRenderer textRenderer, int panelBaseY) {
         int drawY = panelBaseY + this.y;
         boolean hovered = this.contains(mouseX, mouseY, panelBaseY);
         boolean pressed = System.currentTimeMillis() < this.pressedUntilMs;
         if (this.kind == AxialConfigScreen.OptionRow.Kind.TOGGLE) {
            int buttonX = this.x;
            int buttonY = drawY + 1;
            int accent = this.getter.getAsBoolean() ? -11216998 : -36224;
            AxialUiTheme.drawIconButton(context, buttonX, buttonY, 16, hovered, pressed, accent);
            int textY = drawY + 6;
            context.drawTextWithShadow(textRenderer, AxialUiTheme.uiText(this.label), this.x + 24, textY, -3745550);
         } else {
            int swatchSize = 18;
            int swatchX = this.x + this.width - swatchSize;
            int swatchY = drawY + 1;
            int accent = -4625409;
            AxialUiTheme.drawIconButton(context, swatchX, swatchY, swatchSize, hovered, pressed, accent);
            context.fill(swatchX + 3, swatchY + 3, swatchX + swatchSize - 3, swatchY + swatchSize - 3, this.colorGetter.get());
            int textY = drawY + 6;
            context.drawTextWithShadow(textRenderer, AxialUiTheme.uiText(this.label), this.x + 24, textY, -3745550);
         }
      }

      @Environment(EnvType.CLIENT)
      private static enum Kind {
         TOGGLE,
         COLOR;
      }
   }
}
