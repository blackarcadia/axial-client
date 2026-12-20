/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.AxialConfig;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialUiTheme;

@Environment(value=EnvType.CLIENT)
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

    public static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        AxialConfig config = AxialConfigManager.get();
        if (!Boolean.TRUE.equals(config.showArmorHud) || client.gui.hud.isHidden() || client.player == null) {
            return;
        }
        ArmorHudRenderer.renderBox(context, client, config.armorHudX, config.armorHudY, false);
    }

    public static void renderPreview(GuiGraphicsExtractor context, Minecraft client, int x, int y) {
        ArmorHudRenderer.renderBox(context, client, x, y, true);
    }

    public static int getWidth(Minecraft client) {
        return ArmorHudRenderer.boxMetrics(client, false).width();
    }

    public static int getHeight(Minecraft client) {
        return ArmorHudRenderer.boxMetrics(client, false).height();
    }

    private static void renderBox(GuiGraphicsExtractor context, Minecraft client, int x, int y, boolean preview) {
        AxialConfig config = AxialConfigManager.get();
        List<Row> rows = ArmorHudRenderer.rowsFor(client, preview);
        BoxMetrics metrics = ArmorHudRenderer.boxMetrics(client, preview);
        if (rows.isEmpty()) {
            return;
        }
        if (Boolean.TRUE.equals(config.showArmorHudBox)) {
            context.fill(x, y, x + metrics.width(), y + metrics.height(), 2047545628);
            context.outline(x, y, metrics.width(), metrics.height(), -858724097);
        }
        context.text(client.font, ArmorHudRenderer.titleText(config), x + 5, y + 5, config.armorHudColor);
        int rowY = y + 5 + 10 + 2;
        for (Row row : rows) {
            int iconX = x + 5;
            int textX = x + 5 + 16 + 5;
            if (!row.stack().isEmpty()) {
                context.item(row.stack(), iconX, rowY - 1);
            }
            if (!row.nameText().getString().isEmpty()) {
                context.text(client.font, row.nameText(), textX, rowY + 3, config.armorHudColor);
                if (!row.durabilityText().getString().isEmpty()) {
                    int durabilityX = textX + client.font.width((FormattedText)row.nameText()) + 4;
                    context.text(client.font, row.durabilityText(), durabilityX, rowY + 3, config.armorHudDurabilityColor);
                }
            } else if (!row.durabilityText().getString().isEmpty()) {
                context.text(client.font, row.durabilityText(), textX, rowY + 3, config.armorHudDurabilityColor);
            }
            rowY += 18;
        }
    }

    private static BoxMetrics boxMetrics(Minecraft client, boolean preview) {
        List<Row> rows = ArmorHudRenderer.rowsFor(client, preview);
        AxialConfig config = AxialConfigManager.get();
        int maxWidth = client.font.width((FormattedText)ArmorHudRenderer.titleText(config));
        for (Row row : rows) {
            int rowWidth = 16;
            if (!row.nameText().getString().isEmpty()) {
                rowWidth += 5 + client.font.width((FormattedText)row.nameText());
                if (!row.durabilityText().getString().isEmpty()) {
                    rowWidth += 4 + client.font.width((FormattedText)row.durabilityText());
                }
            } else if (!row.durabilityText().getString().isEmpty()) {
                rowWidth += 5 + client.font.width((FormattedText)row.durabilityText());
            }
            maxWidth = Math.max(maxWidth, rowWidth);
        }
        int width = maxWidth + 10;
        int height = 22 + rows.size() * 18;
        return new BoxMetrics(width, height);
    }

    private static List<Row> rowsFor(Minecraft client, boolean preview) {
        ItemStack heldItem;
        ArrayList<Row> rows = new ArrayList<Row>();
        if (client == null || client.player == null) {
            return rows;
        }
        AxialConfig config = AxialConfigManager.get();
        ArmorHudRenderer.addRow(rows, client.player.getItemBySlot(EquipmentSlot.HEAD), Boolean.TRUE.equals(config.armorHudShowHelmet), config);
        ArmorHudRenderer.addRow(rows, client.player.getItemBySlot(EquipmentSlot.CHEST), Boolean.TRUE.equals(config.armorHudShowChestplate), config);
        ArmorHudRenderer.addRow(rows, client.player.getItemBySlot(EquipmentSlot.LEGS), Boolean.TRUE.equals(config.armorHudShowLeggings), config);
        ArmorHudRenderer.addRow(rows, client.player.getItemBySlot(EquipmentSlot.FEET), Boolean.TRUE.equals(config.armorHudShowBoots), config);
        if (Boolean.TRUE.equals(config.armorHudShowHeldItem) && (heldItem = client.player.getMainHandItem()) != null && !heldItem.isEmpty()) {
            rows.add(ArmorHudRenderer.formatRow(heldItem, config));
        }
        return rows;
    }

    private static void addRow(List<Row> rows, ItemStack stack, boolean enabled, AxialConfig config) {
        if (!enabled || stack == null || stack.isEmpty()) {
            return;
        }
        rows.add(ArmorHudRenderer.formatRow(stack, config));
    }

    private static Row formatRow(ItemStack stack, AxialConfig config) {
        if (!Boolean.TRUE.equals(config.armorHudShowItemNames)) {
            if (Boolean.TRUE.equals(config.armorHudShowDurability) && stack.isDamageableItem()) {
                return new Row((Component)Component.empty(), (Component)Component.literal((String)ArmorHudRenderer.durabilityText(stack, Boolean.TRUE.equals(config.armorHudDurabilityPercent))), stack);
            }
            return new Row((Component)Component.empty(), (Component)Component.empty(), stack);
        }
        MutableComponent nameText = ArmorHudRenderer.displayNameText(stack);
        MutableComponent durability = Component.empty();
        if (Boolean.TRUE.equals(config.armorHudShowDurability) && stack.isDamageableItem()) {
            durability = Component.literal((String)ArmorHudRenderer.durabilityText(stack, Boolean.TRUE.equals(config.armorHudDurabilityPercent)));
        }
        return new Row((Component)nameText, (Component)durability, stack);
    }

    private static MutableComponent displayNameText(ItemStack stack) {
        Component name = stack.getHoverName();
        String raw = name.getString();
        if (raw.indexOf(38) >= 0) {
            return ArmorHudRenderer.parseLegacyFormattedText(raw);
        }
        return name.copy();
    }

    private static MutableComponent parseLegacyFormattedText(String raw) {
        MutableComponent result = Component.empty();
        Style style = Style.EMPTY.withItalic(Boolean.valueOf(false));
        StringBuilder segment = new StringBuilder();
        for (int index = 0; index < raw.length(); ++index) {
            char code;
            char chr = raw.charAt(index);
            if (chr == '&' && index + 1 < raw.length() && ArmorHudRenderer.isFormattingCode(code = Character.toLowerCase(raw.charAt(index + 1)))) {
                if (segment.length() > 0) {
                    result.append((Component)Component.literal((String)segment.toString()).setStyle(style));
                    segment.setLength(0);
                }
                style = ArmorHudRenderer.applyLegacyCode(style, code);
                ++index;
                continue;
            }
            segment.append(chr);
        }
        if (segment.length() > 0) {
            result.append((Component)Component.literal((String)segment.toString()).setStyle(style));
        }
        return result;
    }

    private static boolean isFormattingCode(char code) {
        return code >= '0' && code <= '9' || code >= 'a' && code <= 'f' || code == 'k' || code == 'l' || code == 'm' || code == 'n' || code == 'o' || code == 'r';
    }

    private static Style applyLegacyCode(Style style, char code) {
        return switch (code) {
            case '0' -> style.withColor(ChatFormatting.BLACK);
            case '1' -> style.withColor(ChatFormatting.DARK_BLUE);
            case '2' -> style.withColor(ChatFormatting.DARK_GREEN);
            case '3' -> style.withColor(ChatFormatting.DARK_AQUA);
            case '4' -> style.withColor(ChatFormatting.DARK_RED);
            case '5' -> style.withColor(ChatFormatting.DARK_PURPLE);
            case '6' -> style.withColor(ChatFormatting.GOLD);
            case '7' -> style.withColor(ChatFormatting.GRAY);
            case '8' -> style.withColor(ChatFormatting.DARK_GRAY);
            case '9' -> style.withColor(ChatFormatting.BLUE);
            case 'a' -> style.withColor(ChatFormatting.GREEN);
            case 'b' -> style.withColor(ChatFormatting.AQUA);
            case 'c' -> style.withColor(ChatFormatting.RED);
            case 'd' -> style.withColor(ChatFormatting.LIGHT_PURPLE);
            case 'e' -> style.withColor(ChatFormatting.YELLOW);
            case 'f' -> style.withColor(ChatFormatting.WHITE);
            case 'k' -> style.withObfuscated(Boolean.valueOf(true));
            case 'l' -> style.withBold(Boolean.valueOf(true));
            case 'm' -> style.withStrikethrough(Boolean.valueOf(true));
            case 'n' -> style.withUnderlined(Boolean.valueOf(true));
            case 'o' -> style.withItalic(Boolean.valueOf(true));
            case 'r' -> Style.EMPTY.withItalic(Boolean.valueOf(false));
            default -> style;
        };
    }

    private static String durabilityText(ItemStack stack, boolean percentMode) {
        int maxDamage = stack.getMaxDamage();
        int damage = stack.getDamageValue();
        if (maxDamage <= 0) {
            return "N/A";
        }
        int remaining = Math.max(0, maxDamage - damage);
        if (percentMode) {
            int percent = Math.max(0, Math.min(100, Math.round((float)remaining * 100.0f / (float)maxDamage)));
            return percent + "%";
        }
        return remaining + "/" + maxDamage;
    }

    private static Component titleText(AxialConfig config) {
        return AxialUiTheme.uiBoldText(config.armorHudTitleText == null ? "ARMOR HUD" : config.armorHudTitleText);
    }

    @Environment(value=EnvType.CLIENT)
    private record BoxMetrics(int width, int height) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Row(Component nameText, Component durabilityText, ItemStack stack) {
    }
}
