package io.github.kosmx.emotes.arch.screen.utils;

import net.minecraft.client.MinecraftClient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.util.Identifier;

public class WidgetOutliner {
   public static void renderOutline(DrawContext guiGraphics, Widget element, int color) {
      Identifier headerSeparator = EmotecraftTexture.HEADER_SEPARATOR.identifier(MinecraftClient.getInstance().world != null);
      com.axial.compat.GuiTextures.draw(guiGraphics,
          headerSeparator, element.getX(), element.getY() - 1, 0.0F, 0.0F, element.getWidth(), 2, 32, 2, color
      );
      drawSeparatorRotated(guiGraphics, headerSeparator, element.getX() - 1, element.getY(), element.getHeight(), -90.0F, color);
      drawSeparatorRotated(guiGraphics, headerSeparator, element.getX() + element.getWidth() + 1, element.getY(), element.getHeight(), 90.0F, color);
      Identifier footerSeparator = EmotecraftTexture.FOOTER_SEPARATOR.identifier(MinecraftClient.getInstance().world != null);
      com.axial.compat.GuiTextures.draw(guiGraphics,

         footerSeparator,
         element.getX(),
         element.getY() + element.getHeight() - 1,
         0.0F,
         0.0F,
         element.getWidth(),
         2,
         32,
         2,
         color
      );
   }

   protected static void drawSeparatorRotated(DrawContext guiGraphics, Identifier separator, int x, int y, int size, float angle, int color) {
      guiGraphics.getMatrices().push();
      guiGraphics.getMatrices().translate(x, y + size / 2.0F,0);
      guiGraphics.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation((float)Math.toRadians(angle)));
      guiGraphics.getMatrices().translate(-size / 2.0F, 0.0F,0);
      com.axial.compat.GuiTextures.draw(guiGraphics, separator, 0, 0, 0.0F, 0.0F, size, 2, 32, 2, color);
      guiGraphics.getMatrices().pop();
   }
}
