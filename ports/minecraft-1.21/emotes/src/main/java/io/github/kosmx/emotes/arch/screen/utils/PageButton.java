package io.github.kosmx.emotes.arch.screen.utils;
import com.axial.compat.AbstractInput;

import java.util.function.Consumer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;

import net.minecraft.screen.ScreenTexts;
import com.axial.compat.ColorHelper;

public class PageButton extends PressableWidget {
   public static final int PAGE_BUTTON_WIDTH = 12;
   public static final int PAGE_BUTTON_HEIGHT = 17;
   protected final ButtonTextures sprites;
   protected final boolean drawBackground;
   protected final Consumer<PageButton> onPress;

   public PageButton(ButtonTextures sprites, boolean background, Consumer<PageButton> onPress) {
      this(12, 17, sprites, background, onPress);
   }

   public PageButton(int width, int height, ButtonTextures sprites, boolean background, Consumer<PageButton> onPress) {
      this(0, 0, width, height, sprites, background, onPress);
   }

   public PageButton(int x, int y, int width, int height, ButtonTextures sprites, boolean background, Consumer<PageButton> onPress) {
      super(x, y, width, height, ScreenTexts.EMPTY);
      this.sprites = sprites;
      this.drawBackground = background;
      this.onPress = onPress;
   }

   protected void renderWidget(DrawContext guiGraphics, int mouseX, int mouseY, float partialTick) {
      if (this.drawBackground) {
         super.renderWidget(guiGraphics,mouseX,mouseY,partialTick);
      }

      int width = this.drawBackground ? 12 : this.getWidth();
      int height = this.drawBackground ? 17 : this.getHeight();
      int x = this.getX();
      int y = this.getY();
      if (this.drawBackground) {
         x += (this.getWidth() - width) / 2;
         y += (this.getHeight() - height) / 2;
      }

      guiGraphics.drawGuiTexture(
          this.sprites.get(this.active, this.active && this.isSelected()), x, y, width, height, ColorHelper.getWhite(this.alpha)
      );
   }

   public void onPress() {
      this.onPress.accept(this);
   }

   protected void appendClickableNarrations(NarrationMessageBuilder narrationElementOutput) {
      this.appendDefaultNarrations(narrationElementOutput);
   }
}
