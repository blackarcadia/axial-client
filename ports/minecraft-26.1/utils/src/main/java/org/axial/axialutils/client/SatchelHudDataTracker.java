/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.ItemLike;

@Environment(value=EnvType.CLIENT)
public final class SatchelHudDataTracker {
    private static final Pattern COUNT_PATTERN = Pattern.compile("(?i)(\\d+)\\s*/\\s*(\\d+)");
    private static final Pattern OF_PATTERN = Pattern.compile("(?i)(\\d+)\\s+of\\s+(\\d+)");
    private static final Pattern PERCENT_PATTERN = Pattern.compile("(?i)(\\d+(?:\\.\\d+)?)\\s*%");
    private static final List<String> SATCHEL_KEYWORDS = List.of("satchel", "backpack", "pouch", "sack", "pack");
    private static final List<String> ORE_KEYWORDS = List.of("ore");

    private SatchelHudDataTracker() {
    }

    public static List<SatchelEntry> getSatchels(Minecraft client) {
        if (client == null || client.player == null) {
            return List.of();
        }
        Inventory inventory = client.player.getInventory();
        ArrayList<SatchelEntry> satchels = new ArrayList<SatchelEntry>();
        for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
            ItemStack stack = inventory.getItem(slot);
            SatchelHudDataTracker.parseSatchelStack(stack, slot).ifPresent(satchels::add);
        }
        return satchels;
    }

    public static List<SatchelEntry> previewSatchels() {
        return List.of(SatchelHudDataTracker.createPreviewEntry("Redstone Ore Satchel", 0, 92160), SatchelHudDataTracker.createPreviewEntry("Gold Ore Satchel", 0, 46080));
    }

    private static Optional<SatchelEntry> parseSatchelStack(ItemStack stack, int slot) {
        if (stack == null || stack.isEmpty() || !SatchelHudDataTracker.isSatchelLike(stack) || !SatchelHudDataTracker.isOreSatchel(stack)) {
            return Optional.empty();
        }
        SatchelCapacity capacity = SatchelHudDataTracker.findCapacity(stack);
        if (capacity == null) {
            return Optional.of(new SatchelEntry(stack.copy(), SatchelHudDataTracker.buildLabel(stack), -1, -1, slot, SatchelHudDataTracker.accentColorForName(stack.getHoverName().getString())));
        }
        int current = Math.max(0, capacity.current());
        int max = Math.max(1, capacity.max());
        return Optional.of(new SatchelEntry(stack.copy(), SatchelHudDataTracker.buildLabel(stack), current, max, slot, SatchelHudDataTracker.accentColorForName(stack.getHoverName().getString())));
    }

    private static boolean isSatchelLike(ItemStack stack) {
        String name = SatchelHudDataTracker.normalize(stack.getHoverName().getString());
        String id = SatchelHudDataTracker.normalize(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
        String lore = SatchelHudDataTracker.normalize(SatchelHudDataTracker.readLore(stack));
        for (String keyword : SATCHEL_KEYWORDS) {
            if (!name.contains(keyword) && !id.contains(keyword) && !lore.contains(keyword)) continue;
            return true;
        }
        return SatchelHudDataTracker.hasSatchelCustomData(stack);
    }

    private static boolean isOreSatchel(ItemStack stack) {
        String name = SatchelHudDataTracker.normalize(stack.getHoverName().getString());
        String id = SatchelHudDataTracker.normalize(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
        String lore = SatchelHudDataTracker.normalize(SatchelHudDataTracker.readLore(stack));
        String custom = SatchelHudDataTracker.normalize(SatchelHudDataTracker.readCompoundValue(stack, List.of("satchel-type", "satchel-kind", "satchel-name", "type", "kind", "category")));
        for (String keyword : ORE_KEYWORDS) {
            if (!name.contains(keyword) && !id.contains(keyword) && !lore.contains(keyword) && !custom.contains(keyword)) continue;
            return true;
        }
        return false;
    }

    private static boolean hasSatchelCustomData(ItemStack stack) {
        CustomData customData = (CustomData)stack.getComponents().get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return false;
        }
        return SatchelHudDataTracker.containsSatchelSignals(customData.copyTag());
    }

    private static boolean containsSatchelSignals(CompoundTag compound) {
        for (Map.Entry entry : compound.entrySet()) {
            CompoundTag nested;
            String key = SatchelHudDataTracker.normalize((String)entry.getKey());
            if (key.endsWith("satchel") || key.endsWith("capacity") || key.endsWith("contents") || key.endsWith("inventory") || key.endsWith("stored")) {
                return true;
            }
            Tag element = (Tag)entry.getValue();
            if (!(element instanceof CompoundTag) || !SatchelHudDataTracker.containsSatchelSignals(nested = (CompoundTag)element)) continue;
            return true;
        }
        return false;
    }

    private static SatchelCapacity findCapacity(ItemStack stack) {
        String currentText = SatchelHudDataTracker.readCompoundValue(stack, List.of("satchel-current", "satchel-filled", "satchel-used", "satchel-amount", "satchel-count", "stored", "filled", "used", "current", "amount", "count", "occupied"));
        String maxText = SatchelHudDataTracker.readCompoundValue(stack, List.of("satchel-max", "satchel-capacity", "satchel-size", "capacity", "max", "limit", "size", "slots", "total"));
        Integer current = SatchelHudDataTracker.parseFirstInteger(currentText);
        Integer max = SatchelHudDataTracker.parseFirstInteger(maxText);
        if (current != null && max != null && max > 0) {
            return new SatchelCapacity(current, max);
        }
        List<String> texts = SatchelHudDataTracker.collectSearchText(stack);
        for (String text : texts) {
            Matcher ofMatcher;
            Matcher countMatcher = COUNT_PATTERN.matcher(text);
            if (countMatcher.find()) {
                int parsedCurrent = SatchelHudDataTracker.parseInt(countMatcher.group(1));
                int parsedMax = SatchelHudDataTracker.parseInt(countMatcher.group(2));
                if (parsedMax > 0) {
                    return new SatchelCapacity(parsedCurrent, parsedMax);
                }
            }
            if (!(ofMatcher = OF_PATTERN.matcher(text)).find()) continue;
            int parsedCurrent = SatchelHudDataTracker.parseInt(ofMatcher.group(1));
            int parsedMax = SatchelHudDataTracker.parseInt(ofMatcher.group(2));
            if (parsedMax <= 0) continue;
            return new SatchelCapacity(parsedCurrent, parsedMax);
        }
        for (String text : texts) {
            Matcher percentMatcher = PERCENT_PATTERN.matcher(text);
            if (!percentMatcher.find()) continue;
            int percent = Math.min(100, Math.max(0, (int)Math.round(SatchelHudDataTracker.parseDouble(percentMatcher.group(1)))));
            return new SatchelCapacity(percent, 100);
        }
        SatchelCapacity inferred = SatchelHudDataTracker.inferFromListData(stack);
        if (inferred != null) {
            return inferred;
        }
        return null;
    }

    private static SatchelCapacity inferFromListData(ItemStack stack) {
        CustomData customData = (CustomData)stack.getComponents().get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return null;
        }
        return SatchelHudDataTracker.inferFromListData(customData.copyTag());
    }

    private static SatchelCapacity inferFromListData(CompoundTag compound) {
        SatchelCapacity best = null;
        for (Map.Entry entry : compound.entrySet()) {
            String key;
            ListTag list;
            Tag element = (Tag)entry.getValue();
            if (element instanceof CompoundTag) {
                CompoundTag nested = (CompoundTag)element;
                SatchelCapacity nestedCapacity = SatchelHudDataTracker.inferFromListData(nested);
                if (nestedCapacity == null || best != null && nestedCapacity.max() <= best.max()) continue;
                best = nestedCapacity;
                continue;
            }
            if (!(element instanceof ListTag) || (list = (ListTag)element).isEmpty() || !(key = SatchelHudDataTracker.normalize((String)entry.getKey())).contains("item") && !key.contains("content") && !key.contains("inventory") && !key.contains("slot") && !key.contains("stack")) continue;
            int occupied = 0;
            for (Tag listElement : list) {
                if (!SatchelHudDataTracker.isNonEmptyItemElement(listElement)) continue;
                ++occupied;
            }
            if (occupied <= 0) continue;
            SatchelCapacity inferred = new SatchelCapacity(occupied, list.size());
            if (best != null && inferred.max() <= best.max()) continue;
            best = inferred;
        }
        return best;
    }

    private static boolean isNonEmptyItemElement(Tag element) {
        if (element instanceof CompoundTag) {
            CompoundTag compound = (CompoundTag)element;
            for (String key : List.of("id", "item", "name", "value")) {
                if (!compound.contains(key) || compound.getString(key).orElse("").isBlank()) continue;
                return true;
            }
            if (compound.contains("Count") && compound.getInt("Count").orElse(0) > 0) {
                return true;
            }
        }
        return element != null && !element.toString().equals("{}");
    }

    private static SatchelEntry createPreviewEntry(String name, int current, int max) {
        ItemStack stack = new ItemStack((ItemLike)Items.BUNDLE);
        return new SatchelEntry(stack, name, current, max, 0, SatchelHudDataTracker.accentColorForName(name));
    }

    private static String buildLabel(ItemStack stack) {
        String name = stack.getHoverName().getString().trim();
        if (name.isEmpty()) {
            name = "Satchel";
        }
        return name;
    }

    private static List<String> collectSearchText(ItemStack stack) {
        String customDataText;
        ArrayList<String> texts = new ArrayList<String>();
        texts.add(stack.getHoverName().getString());
        ItemLore lore = (ItemLore)stack.getComponents().get(DataComponents.LORE);
        if (lore != null) {
            for (Component line : lore.lines()) {
                texts.add(line.getString());
            }
        }
        if ((customDataText = SatchelHudDataTracker.readCompoundValue(stack, List.of("satchel", "capacity", "contents", "inventory", "stored", "filled", "current", "max"))) != null) {
            texts.add(customDataText);
        }
        return texts;
    }

    private static String readLore(ItemStack stack) {
        ItemLore lore = (ItemLore)stack.getComponents().get(DataComponents.LORE);
        if (lore == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (Component line : lore.lines()) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(line.getString());
        }
        return builder.toString();
    }

    private static String readCompoundValue(ItemStack stack, List<String> suffixes) {
        CustomData customData = (CustomData)stack.getComponents().get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return null;
        }
        return SatchelHudDataTracker.findStringBySuffix(customData.copyTag(), suffixes);
    }

    private static String findStringBySuffix(CompoundTag compound, List<String> suffixes) {
        for (Map.Entry entry : compound.entrySet()) {
            CompoundTag nested;
            String string;
            String key = SatchelHudDataTracker.normalize((String)entry.getKey());
            for (String string2 : suffixes) {
                if (!key.endsWith(SatchelHudDataTracker.normalize(string2))) continue;
                return SatchelHudDataTracker.nbtElementToString((Tag)entry.getValue());
            }
            Object v = entry.getValue();
            if (!(v instanceof CompoundTag) || (string = SatchelHudDataTracker.findStringBySuffix(nested = (CompoundTag)v, suffixes)) == null) continue;
            return string;
        }
        return null;
    }

    private static String nbtElementToString(Tag element) {
        CompoundTag compound;
        if (element instanceof CompoundTag && (compound = (CompoundTag)element).contains("value")) {
            return compound.getStringOr("value", "");
        }
        String raw = element.toString();
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            return raw.substring(1, raw.length() - 1);
        }
        return raw;
    }

    private static Integer parseFirstInteger(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        Matcher matcher = Pattern.compile("([0-9]+)").matcher(raw.replace(",", ""));
        if (matcher.find()) {
            return SatchelHudDataTracker.parseInt(matcher.group(1));
        }
        return null;
    }

    private static int accentColorForName(String name) {
        String lower = SatchelHudDataTracker.normalize(name);
        if (lower.contains("redstone")) {
            return -42406;
        }
        if (lower.contains("gold")) {
            return -10166;
        }
        if (lower.contains("iron")) {
            return -855310;
        }
        if (lower.contains("coal")) {
            return -6381922;
        }
        if (lower.contains("diamond")) {
            return -11016217;
        }
        if (lower.contains("emerald")) {
            return -10955158;
        }
        return -1452982;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
    }

    private static int parseInt(String raw) {
        try {
            return Integer.parseInt(raw.replace(",", "").trim());
        }
        catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static double parseDouble(String raw) {
        try {
            return Double.parseDouble(raw.replace(",", "").trim());
        }
        catch (NumberFormatException ignored) {
            return 0.0;
        }
    }

    private static String formatNumber(int value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    @Environment(value=EnvType.CLIENT)
    public record SatchelEntry(ItemStack stack, String label, int current, int max, int slot, int color) {
        public String countText() {
            if (this.current < 0 || this.max < 0) {
                return "Unknown";
            }
            return SatchelHudDataTracker.formatNumber(this.current) + " / " + SatchelHudDataTracker.formatNumber(this.max);
        }

        public boolean hasKnownCapacity() {
            return this.current >= 0 && this.max >= 0;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record SatchelCapacity(int current, int max) {
    }
}

