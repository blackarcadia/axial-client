package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class WaypointSettingsScreen extends Screen {
   private static final int PANEL_WIDTH = 480;
   private static final int PANEL_PADDING = 18;
   private static final int HEADER_HEIGHT = 30;
   private static final int TILE_HEIGHT = 20;
   private static final int ROW_GAP = 6;
   private static final int BACK_BUTTON_WIDTH = 24;
   private static final int BACK_BUTTON_HEIGHT = 18;
   private static final long BUTTON_PRESS_MS = 140L;
   private final Screen parent;
   private final List<WaypointSettingsScreen.WaypointRow> builtInRows = new ArrayList<>();
   private int panelX;
   private int panelY;
   private int panelTargetY;
   private int panelWidth;
   private int panelHeight;
   private int builtInTitleY;
   private float openAnimation = 1.0F;

   public WaypointSettingsScreen(Screen parent) {
      super(AxialUiTheme.uiText("WAYPOINT SETTINGS"));
      this.parent = parent;
      AxialConfigManager.save();
   }

   protected void init() {
      this.openAnimation = 0.0F;
      this.rebuildLayout();
   }

   public void close() {
      AxialConfigManager.save();

      assert this.client != null;

      this.client.setScreen(this.parent);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      this.openAnimation = Math.min(1.0F, this.openAnimation + deltaTicks * 0.22F);
      this.rebuildLayout();
      AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
      int panelBaseY = this.panelY + this.visiblePanelOffset();
      AxialUiTheme.drawPanel(context, this.panelX, panelBaseY, 480, this.panelHeight);
      context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.panelX + 240, panelBaseY + 10, -525313);
      context.drawCenteredTextWithShadow(
         this.textRenderer, AxialUiTheme.uiText("TOGGLE BUILT-IN WAYPOINT VISIBILITY"), this.panelX + 240, panelBaseY + 22, -3745550
      );
      this.drawSection(context, mouseX, mouseY, panelBaseY);
      this.drawHeaderButtons(context, mouseX, mouseY, panelBaseY);
   }

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click click, boolean doubled) {
      if (super.mouseClicked(click.x(),click.y(),click.button())) {
         return true;
      } else if (click.button() != 0) {
         return false;
      } else {
         int panelBaseY = this.panelY + this.visiblePanelOffset();
         this.rebuildLayout();
         if (this.insideBackButton(click.x(), click.y(), panelBaseY)) {
            AxialUiTheme.playButtonClickSound();
            this.close();
            return true;
         } else {
            for (WaypointSettingsScreen.WaypointRow row : this.builtInRows) {
               if (row.contains(click.x(), click.y(), panelBaseY, this.panelTargetY)) {
                  row.toggle();
                  return true;
               }
            }

            return false;
         }
      }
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

      for (int index = 0; index < builtIns.size(); index++) {
         AxialConfig.WarpWaypointEntry entry = builtIns.get(index);
         int rowY = builtInStartY + index * 26;
         this.builtInRows
            .add(
               new WaypointSettingsScreen.WaypointRow(
                  leftX,
                  rowY,
                  rowWidth,
                  20,
                  waypointLabel(entry),
                  () -> WarpWaypointManager.isBuiltInMineWaypointEnabled(entry.warpName, entry.dimensionId),
                  value -> WarpWaypointManager.setBuiltInMineWaypointEnabled(entry.warpName, entry.dimensionId, value),
                  entry
               )
            );
      }
   }

   private void drawHeaderButtons(DrawContext context, int mouseX, int mouseY, int panelBaseY) {
      AxialUiTheme.drawButton(
         context, this.textRenderer, this.panelX + 18, panelBaseY + 6, 24, 18, "<-", "", this.insideBackButton(mouseX, mouseY, panelBaseY), false, -4625409
      );
   }

   private void drawSection(DrawContext context, int mouseX, int mouseY, int panelBaseY) {
      int builtInTitle = panelBaseY + (this.builtInTitleY - this.panelTargetY);
      context.drawTextWithShadow(this.textRenderer, AxialUiTheme.uiText("BUILT-IN WAYPOINTS"), this.panelX + 18, builtInTitle, -3745550);

      for (WaypointSettingsScreen.WaypointRow row : this.builtInRows) {
         row.render(context, mouseX, mouseY, this.textRenderer, panelBaseY, this.panelTargetY);
      }
   }

   private boolean insideBackButton(double mouseX, double mouseY, int panelBaseY) {
      return hit(mouseX, mouseY, this.panelX + 18, panelBaseY + 6, 24, 18);
   }

   private int visiblePanelOffset() {
      return Math.round((1.0F - easeOutCubic(this.openAnimation)) * (this.height - this.panelTargetY));
   }

   private static float easeOutCubic(float value) {
      float inverse = 1.0F - MathHelper.clamp(value, 0.0F, 1.0F);
      return 1.0F - inverse * inverse * inverse;
   }

   private static boolean hit(double mouseX, double mouseY, int x, int y, int width, int height) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   private static String waypointLabel(AxialConfig.WarpWaypointEntry entry) {
      return entry != null && entry.warpName != null && !entry.warpName.isBlank() ? entry.warpName.toUpperCase(Locale.ROOT) : "UNNAMED WAYPOINT";
   }

   private static Boolean entryState(AxialConfig.WarpWaypointEntry entry) {
      return entry != null && entry.enabled != null ? entry.enabled : Boolean.TRUE;
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   private interface BooleanGetter {
      boolean get();
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   private interface BooleanSetter {
      void set(boolean var1);
   }

   @Environment(EnvType.CLIENT)
   private static final class WaypointRow {
      private final int x;
      private final int y;
      private final int width;
      private final int height;
      private final String label;
      private final WaypointSettingsScreen.BooleanGetter getter;
      private final WaypointSettingsScreen.BooleanSetter setter;
      private final AxialConfig.WarpWaypointEntry entry;
      private long pressedUntilMs;

      private WaypointRow(
         int x, int y, int width, int height, String label, WaypointSettingsScreen.BooleanGetter getter, WaypointSettingsScreen.BooleanSetter setter
      ) {
         this(x, y, width, height, label, getter, setter, null);
      }

      private WaypointRow(
         int x,
         int y,
         int width,
         int height,
         String label,
         WaypointSettingsScreen.BooleanGetter getter,
         WaypointSettingsScreen.BooleanSetter setter,
         AxialConfig.WarpWaypointEntry entry
      ) {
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

      void render(DrawContext context, int mouseX, int mouseY, TextRenderer textRenderer, int panelBaseY, int panelTargetY) {
         boolean hovered = this.contains(mouseX, mouseY, panelBaseY, panelTargetY);
         boolean pressed = System.currentTimeMillis() < this.pressedUntilMs;
         boolean enabled = this.getter == null || this.getter.get();
         int accent = enabled ? -11216998 : -36224;
         AxialUiTheme.drawButton(
            context, textRenderer, this.x, panelBaseY + this.y - panelTargetY, this.width, this.height, this.label, "", hovered, pressed, accent
         );
      }
   }
}
