package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public final class ArmorHudRenderer {
   private static final int BACKGROUND_COLOR = 2047545628;
   private static final int BORDER_COLOR = -858724097;
   private static final int PADDING = 5;
   private static final int TITLE_HEIGHT = 10;
   private static final int ENTRY_HEIGHT = 18;
   private static final int ICON_SIZE = 16;
   private static final int TEXT_GAP = 5;

   private ArmorHudRenderer() {
   }

   public static void render(DrawContext context, RenderTickCounter tickCounter) {
      MinecraftClient client = MinecraftClient.getInstance();
      AxialConfig config = AxialConfigManager.get();
      if (Boolean.TRUE.equals(config.showArmorHud) && !client.options.hudHidden && client.player != null) {
         renderBox(context, client, config.armorHudX, config.armorHudY, false);
      }
   }

   public static void renderPreview(DrawContext context, MinecraftClient client, int x, int y) {
      renderBox(context, client, x, y, true);
   }

   public static int getWidth(MinecraftClient client) {
      return boxMetrics(client, false).width();
   }

   public static int getHeight(MinecraftClient client) {
      return boxMetrics(client, false).height();
   }

   private static void renderBox(DrawContext context, MinecraftClient client, int x, int y, boolean preview) {
      AxialConfig config = AxialConfigManager.get();
      List<ArmorHudRenderer.Row> rows = rowsFor(client, preview);
      ArmorHudRenderer.BoxMetrics metrics = boxMetrics(client, preview);
      if (!rows.isEmpty()) {
         if (Boolean.TRUE.equals(config.showArmorHudBox)) {
            context.fill(x, y, x + metrics.width(), y + metrics.height(), 2047545628);
            context.drawBorder(x, y, metrics.width(), metrics.height(), -858724097);
         }

         context.drawTextWithShadow(client.textRenderer, titleText(config), x + 5, y + 5, config.armorHudColor);
         int rowY = y + 5 + 10 + 2;

         for (ArmorHudRenderer.Row row : rows) {
            int iconX = x + 5;
            int textX = x + 5 + 16 + 5;
            if (!row.stack().isEmpty()) {
               context.drawItem(row.stack(), iconX, rowY - 1);
            }

            if (!row.nameText().getString().isEmpty()) {
               context.drawTextWithShadow(client.textRenderer, row.nameText(), textX, rowY + 3, config.armorHudColor);
               if (!row.durabilityText().getString().isEmpty()) {
                  int durabilityX = textX + client.textRenderer.getWidth(row.nameText()) + 4;
                  context.drawTextWithShadow(client.textRenderer, row.durabilityText(), durabilityX, rowY + 3, config.armorHudDurabilityColor);
               }
            } else if (!row.durabilityText().getString().isEmpty()) {
               context.drawTextWithShadow(client.textRenderer, row.durabilityText(), textX, rowY + 3, config.armorHudDurabilityColor);
            }

            rowY += 18;
         }
      }
   }

   private static ArmorHudRenderer.BoxMetrics boxMetrics(MinecraftClient client, boolean preview) {
      List<ArmorHudRenderer.Row> rows = rowsFor(client, preview);
      AxialConfig config = AxialConfigManager.get();
      int maxWidth = client.textRenderer.getWidth(titleText(config));

      for (ArmorHudRenderer.Row row : rows) {
         int rowWidth = 16;
         if (!row.nameText().getString().isEmpty()) {
            rowWidth += 5 + client.textRenderer.getWidth(row.nameText());
            if (!row.durabilityText().getString().isEmpty()) {
               rowWidth += 4 + client.textRenderer.getWidth(row.durabilityText());
            }
         } else if (!row.durabilityText().getString().isEmpty()) {
            rowWidth += 5 + client.textRenderer.getWidth(row.durabilityText());
         }

         maxWidth = Math.max(maxWidth, rowWidth);
      }

      int width = maxWidth + 10;
      int height = 22 + rows.size() * 18;
      return new ArmorHudRenderer.BoxMetrics(width, height);
   }

   private static List<ArmorHudRenderer.Row> rowsFor(MinecraftClient client, boolean preview) {
      ArrayList<ArmorHudRenderer.Row> rows = new ArrayList<>();
      if (client != null && client.player != null) {
         AxialConfig config = AxialConfigManager.get();
         addRow(rows, client.player.getEquippedStack(EquipmentSlot.HEAD), Boolean.TRUE.equals(config.armorHudShowHelmet), config);
         addRow(rows, client.player.getEquippedStack(EquipmentSlot.CHEST), Boolean.TRUE.equals(config.armorHudShowChestplate), config);
         addRow(rows, client.player.getEquippedStack(EquipmentSlot.LEGS), Boolean.TRUE.equals(config.armorHudShowLeggings), config);
         addRow(rows, client.player.getEquippedStack(EquipmentSlot.FEET), Boolean.TRUE.equals(config.armorHudShowBoots), config);
         ItemStack heldItem;
         if (Boolean.TRUE.equals(config.armorHudShowHeldItem) && (heldItem = client.player.getMainHandStack()) != null && !heldItem.isEmpty()) {
            rows.add(formatRow(heldItem, config));
         }

         return rows;
      } else {
         return rows;
      }
   }

   private static void addRow(List<ArmorHudRenderer.Row> rows, ItemStack stack, boolean enabled, AxialConfig config) {
      if (enabled && stack != null && !stack.isEmpty()) {
         rows.add(formatRow(stack, config));
      }
   }

   private static ArmorHudRenderer.Row formatRow(ItemStack stack, AxialConfig config) {
      if (!Boolean.TRUE.equals(config.armorHudShowItemNames)) {
         return Boolean.TRUE.equals(config.armorHudShowDurability) && stack.isDamageable()
            ? new ArmorHudRenderer.Row(Text.empty(), Text.literal(durabilityText(stack, Boolean.TRUE.equals(config.armorHudDurabilityPercent))), stack)
            : new ArmorHudRenderer.Row(Text.empty(), Text.empty(), stack);
      } else {
         MutableText nameText = displayNameText(stack);
         MutableText durability = Text.empty();
         if (Boolean.TRUE.equals(config.armorHudShowDurability) && stack.isDamageable()) {
            durability = Text.literal(durabilityText(stack, Boolean.TRUE.equals(config.armorHudDurabilityPercent)));
         }

         return new ArmorHudRenderer.Row(nameText, durability, stack);
      }
   }

   private static MutableText displayNameText(ItemStack stack) {
      Text name = stack.getName();
      String raw = name.getString();
      return raw.indexOf(38) >= 0 ? parseLegacyFormattedText(raw) : name.copy();
   }

   private static MutableText parseLegacyFormattedText(String raw) {
      MutableText result = Text.empty();
      Style style = Style.EMPTY.withItalic(false);
      StringBuilder segment = new StringBuilder();

      for (int index = 0; index < raw.length(); index++) {
         char chr = raw.charAt(index);
         char code;
         if (chr == '&' && index + 1 < raw.length() && isFormattingCode(code = Character.toLowerCase(raw.charAt(index + 1)))) {
            if (segment.length() > 0) {
               result.append(Text.literal(segment.toString()).setStyle(style));
               segment.setLength(0);
            }

            style = applyLegacyCode(style, code);
            index++;
         } else {
            segment.append(chr);
         }
      }

      if (segment.length() > 0) {
         result.append(Text.literal(segment.toString()).setStyle(style));
      }

      return result;
   }

   private static boolean isFormattingCode(char code) {
      return code >= '0' && code <= '9' || code >= 'a' && code <= 'f' || code == 'k' || code == 'l' || code == 'm' || code == 'n' || code == 'o' || code == 'r';
   }

   private static Style applyLegacyCode(Style style, char code) {
      return switch (code) {
         case '0' -> style.withColor(Formatting.BLACK);
         case '1' -> style.withColor(Formatting.DARK_BLUE);
         case '2' -> style.withColor(Formatting.DARK_GREEN);
         case '3' -> style.withColor(Formatting.DARK_AQUA);
         case '4' -> style.withColor(Formatting.DARK_RED);
         case '5' -> style.withColor(Formatting.DARK_PURPLE);
         case '6' -> style.withColor(Formatting.GOLD);
         case '7' -> style.withColor(Formatting.GRAY);
         case '8' -> style.withColor(Formatting.DARK_GRAY);
         case '9' -> style.withColor(Formatting.BLUE);
         default -> style;
         case 'a' -> style.withColor(Formatting.GREEN);
         case 'b' -> style.withColor(Formatting.AQUA);
         case 'c' -> style.withColor(Formatting.RED);
         case 'd' -> style.withColor(Formatting.LIGHT_PURPLE);
         case 'e' -> style.withColor(Formatting.YELLOW);
         case 'f' -> style.withColor(Formatting.WHITE);
         case 'k' -> style.withObfuscated(true);
         case 'l' -> style.withBold(true);
         case 'm' -> style.withStrikethrough(true);
         case 'n' -> style.withUnderline(true);
         case 'o' -> style.withItalic(true);
         case 'r' -> Style.EMPTY.withItalic(false);
      };
   }

   private static String durabilityText(ItemStack stack, boolean percentMode) {
      int maxDamage = stack.getMaxDamage();
      int damage = stack.getDamage();
      if (maxDamage <= 0) {
         return "N/A";
      } else {
         int remaining = Math.max(0, maxDamage - damage);
         if (percentMode) {
            int percent = Math.max(0, Math.min(100, Math.round(remaining * 100.0F / maxDamage)));
            return percent + "%";
         } else {
            return remaining + "/" + maxDamage;
         }
      }
   }

   private static Text titleText(AxialConfig config) {
      return AxialUiTheme.uiBoldText(config.armorHudTitleText == null ? "ARMOR HUD" : config.armorHudTitleText);
   }

   @Environment(EnvType.CLIENT)
   private record BoxMetrics(int width, int height) {
   }

   @Environment(EnvType.CLIENT)
   private record Row(Text nameText, Text durabilityText, ItemStack stack) {
   }
}
