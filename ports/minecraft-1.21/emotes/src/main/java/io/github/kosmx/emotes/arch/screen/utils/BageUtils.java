package io.github.kosmx.emotes.arch.screen.utils;

import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import com.axial.compat.ColorHelper;
import org.jetbrains.annotations.Nullable;

public class BageUtils {
   private static final int SPACE = 3;

   public static int drawBadges(DrawContext guiGraphics, TextRenderer font, List<Text> text, int x, int y, int width, boolean right) {
      int bageX = right ? 3 : x;

      for (Text bage : text) {
         int tagWidth = font.getWidth(bage) + 6;
         if (bageX + tagWidth + 3 < width) {
            drawBadge(guiGraphics, font, bage, right ? x - tagWidth - bageX : bageX, y, tagWidth, -1);
            bageX += tagWidth + 3;
         }
      }

      return bageX;
   }

   public static void drawBadge(DrawContext guiGraphics, TextRenderer font, Text text, int x, int y, int color) {
      drawBadge(guiGraphics, font, text, x, y, font.getWidth(text) + 6, color);
   }

   public static void drawBadge(DrawContext guiGraphics, TextRenderer font, Text text, int x, int y, int tagWidth, int color) {
      TextColor textColor = text.getStyle().getColor();
      int outlineColor = getTextColor(textColor, color);
      int fillColor = getShadowColor(text.getStyle(), outlineColor);
      guiGraphics.fill(x + 1, y - 1, x + tagWidth, y, outlineColor);
      guiGraphics.fill(x, y, x + 1, y + 9, outlineColor);
      guiGraphics.fill(x + 1, y + 1 + 9 - 1, x + tagWidth, y + 9 + 1, outlineColor);
      guiGraphics.fill(x + tagWidth, y, x + tagWidth + 1, y + 9, outlineColor);
      guiGraphics.fill(x + 1, y, x + tagWidth, y + 9, fillColor);
      guiGraphics.drawText(font, text, (int)(x + 1 + (tagWidth - font.getWidth(text)) / 2.0F), y + 1, color, false);
   }

   private static int getTextColor(@Nullable TextColor textColor, int color) {
      if (textColor != null) {
         int i = ColorHelper.getAlpha(color);
         int j = textColor.getRgb();
         return ColorHelper.withAlpha(i, j);
      } else {
         return color;
      }
   }

   private static int getShadowColor(Style style, int textColor) {
      Integer integer = null; // 1.21 text styles use the standard derived shadow.
      if (integer != null) {
         float f = ColorHelper.getAlphaFloat(textColor);
         float g = ColorHelper.getAlphaFloat(integer);
         return f != 1.0F ? ColorHelper.withAlpha(ColorHelper.channelFromFloat(f * g), integer) : integer;
      } else {
         return ColorHelper.scaleRgb(textColor, 0.25F);
      }
   }
}
