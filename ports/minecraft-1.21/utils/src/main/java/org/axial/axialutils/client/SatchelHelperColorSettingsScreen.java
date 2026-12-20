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

@Environment(EnvType.CLIENT)
public final class SatchelHelperColorSettingsScreen extends Screen {
   private static final int TILE_WIDTH = 168;
   private static final int TILE_HEIGHT = 20;
   private static final int TILE_GAP = 10;
   private static final int PANEL_PADDING = 18;
   private static final int HEADER_HEIGHT = 30;
   private static final long BUTTON_PRESS_MS = 140L;
   private final Screen parent;
   private final List<SatchelHelperColorSettingsScreen.ColorTile> tiles = new ArrayList<>();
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

   public void close() {
      AxialConfigManager.save();

      assert this.client != null;

      this.client.setScreen(this.parent);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      this.rebuildLayout();
      AxialUiTheme.drawMenuBackdrop(context, this.width, this.height);
      this.drawPanel(context, mouseX, mouseY);
   }

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click click, boolean doubled) {
      if (super.mouseClicked(click.x(),click.y(),click.button())) {
         return true;
      } else if (click.button() != 0) {
         return false;
      } else {
         this.rebuildLayout();

         for (SatchelHelperColorSettingsScreen.ColorTile tile : this.tiles) {
            if (tile.contains(click.x(), click.y())) {
               tile.activate();
               return true;
            }
         }

         int backWidth = 72;
         int backHeight = 20;
         int backX = this.panelX + this.panelWidth - 18 - backWidth;
         int backY = this.panelY + this.panelHeight - 18 - backHeight;
         if (click.x() >= backX && click.x() <= backX + backWidth && click.y() >= backY && click.y() <= backY + backHeight) {
            this.backPressedUntilMs = System.currentTimeMillis() + 140L;
            AxialUiTheme.playButtonClickSound();
            this.close();
            return true;
         } else {
            return false;
         }
      }
   }

   private void rebuildLayout() {
      this.tiles.clear();
      this.panelWidth = 382;
      this.panelHeight = 116;
      this.panelX = (this.width - this.panelWidth) / 2;
      this.panelY = (this.height - this.panelHeight) / 2;
      int startX = this.panelX + 18;
      int startY = this.panelY + 30;
      this.addColorTile(
         startX, startY, "SATCHEL TITLE", () -> AxialConfigManager.get().satchelHudTitleColor, value -> AxialConfigManager.get().satchelHudTitleColor = value
      );
      this.addColorTile(
         startX + 168 + 10,
         startY,
         "SATCHEL COUNT",
         () -> AxialConfigManager.get().satchelHudCountColor,
         value -> AxialConfigManager.get().satchelHudCountColor = value
      );
      this.addColorTile(
         startX,
         startY + 20 + 10,
         "SATCHEL EMPTY",
         () -> AxialConfigManager.get().satchelHudEmptyColor,
         value -> AxialConfigManager.get().satchelHudEmptyColor = value
      );
   }

   private void drawPanel(DrawContext context, int mouseX, int mouseY) {
      AxialUiTheme.drawPanel(context, this.panelX, this.panelY, this.panelWidth, this.panelHeight);
      context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.panelX + this.panelWidth / 2, this.panelY + 10, -525313);
      context.drawCenteredTextWithShadow(
         this.textRenderer,
         AxialUiTheme.uiText("PICK A COLOR, THEN FINE TUNE IT IN THE PICKER."),
         this.panelX + this.panelWidth / 2,
         this.panelY + 22,
         -3745550
      );

      for (SatchelHelperColorSettingsScreen.ColorTile tile : this.tiles) {
         tile.render(context, mouseX, mouseY, this.textRenderer);
      }

      int backWidth = 72;
      int backHeight = 20;
      int backX = this.panelX + this.panelWidth - 18 - backWidth;
      int backY = this.panelY + this.panelHeight - 18 - backHeight;
      boolean hovered = mouseX >= backX && mouseX <= backX + backWidth && mouseY >= backY && mouseY <= backY + backHeight;
      boolean pressed = System.currentTimeMillis() < this.backPressedUntilMs;
      AxialUiTheme.drawButton(context, this.textRenderer, backX, backY, backWidth, backHeight, "BACK", "", hovered, pressed, -4625409);
   }

   private void addColorTile(
      int x, int y, String label, SatchelHelperColorSettingsScreen.ColorGetter getter, SatchelHelperColorSettingsScreen.ColorSetter setter
   ) {
      this.tiles.add(new SatchelHelperColorSettingsScreen.ColorTile(x, y, 168, 20, label, getter, setter));
   }

   @Environment(EnvType.CLIENT)
   private interface ColorGetter {
      int get();
   }

   @Environment(EnvType.CLIENT)
   private interface ColorSetter {
      void set(int var1);
   }

   @Environment(EnvType.CLIENT)
   private final class ColorTile {
      private final int x;
      private final int y;
      private final int width;
      private final int height;
      private final String label;
      private final SatchelHelperColorSettingsScreen.ColorGetter getter;
      private final SatchelHelperColorSettingsScreen.ColorSetter setter;
      private long pressedUntilMs;

      private ColorTile(
         int x,
         int y,
         int width,
         int height,
         String label,
         SatchelHelperColorSettingsScreen.ColorGetter getter,
         SatchelHelperColorSettingsScreen.ColorSetter setter
      ) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
         this.label = label;
         this.getter = getter;
         this.setter = setter;
      }

      boolean contains(double mouseX, double mouseY) {
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
      }

      void activate() {
         this.pressedUntilMs = System.currentTimeMillis() + 140L;
         AxialUiTheme.playButtonClickSound();
         MinecraftClient.getInstance().setScreen(new HudColorPickerScreen(SatchelHelperColorSettingsScreen.this, this.label, this.getter.get(), value -> {
            this.setter.set(value);
            AxialConfigManager.save();
         }));
      }

      void render(DrawContext context, int mouseX, int mouseY, TextRenderer textRenderer) {
         boolean hovered = this.contains(mouseX, mouseY);
         boolean pressed = System.currentTimeMillis() < this.pressedUntilMs;
         AxialUiTheme.drawButton(context, textRenderer, this.x, this.y, this.width, this.height, this.label, "OPEN", hovered, pressed, -11216998);
      }
   }
}
