package org.axial.axialutils.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public final class SatchelHudDataTracker {
   private static final Pattern COUNT_PATTERN = Pattern.compile("(?i)(\\d+)\\s*/\\s*(\\d+)");
   private static final Pattern OF_PATTERN = Pattern.compile("(?i)(\\d+)\\s+of\\s+(\\d+)");
   private static final Pattern PERCENT_PATTERN = Pattern.compile("(?i)(\\d+(?:\\.\\d+)?)\\s*%");
   private static final List<String> SATCHEL_KEYWORDS = List.of("satchel", "backpack", "pouch", "sack", "pack");
   private static final List<String> ORE_KEYWORDS = List.of("ore");

   private SatchelHudDataTracker() {
   }

   public static List<SatchelHudDataTracker.SatchelEntry> getSatchels(MinecraftClient client) {
      if (client != null && client.player != null) {
         PlayerInventory inventory = client.player.getInventory();
         ArrayList<SatchelHudDataTracker.SatchelEntry> satchels = new ArrayList<>();

         for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            parseSatchelStack(stack, slot).ifPresent(satchels::add);
         }

         return satchels;
      } else {
         return List.of();
      }
   }

   public static List<SatchelHudDataTracker.SatchelEntry> previewSatchels() {
      return List.of(createPreviewEntry("Redstone Ore Satchel", 0, 92160), createPreviewEntry("Gold Ore Satchel", 0, 46080));
   }

   private static Optional<SatchelHudDataTracker.SatchelEntry> parseSatchelStack(ItemStack stack, int slot) {
      if (stack != null && !stack.isEmpty() && isSatchelLike(stack) && isOreSatchel(stack)) {
         SatchelHudDataTracker.SatchelCapacity capacity = findCapacity(stack);
         if (capacity == null) {
            return Optional.of(
               new SatchelHudDataTracker.SatchelEntry(stack.copy(), buildLabel(stack), -1, -1, slot, accentColorForName(stack.getName().getString()))
            );
         } else {
            int current = Math.max(0, capacity.current());
            int max = Math.max(1, capacity.max());
            return Optional.of(
               new SatchelHudDataTracker.SatchelEntry(stack.copy(), buildLabel(stack), current, max, slot, accentColorForName(stack.getName().getString()))
            );
         }
      } else {
         return Optional.empty();
      }
   }

   private static boolean isSatchelLike(ItemStack stack) {
      String name = normalize(stack.getName().getString());
      String id = normalize(Registries.ITEM.getId(stack.getItem()).getPath());
      String lore = normalize(readLore(stack));

      for (String keyword : SATCHEL_KEYWORDS) {
         if (name.contains(keyword) || id.contains(keyword) || lore.contains(keyword)) {
            return true;
         }
      }

      return hasSatchelCustomData(stack);
   }

   private static boolean isOreSatchel(ItemStack stack) {
      String name = normalize(stack.getName().getString());
      String id = normalize(Registries.ITEM.getId(stack.getItem()).getPath());
      String lore = normalize(readLore(stack));
      String custom = normalize(readCompoundValue(stack, List.of("satchel-type", "satchel-kind", "satchel-name", "type", "kind", "category")));

      for (String keyword : ORE_KEYWORDS) {
         if (name.contains(keyword) || id.contains(keyword) || lore.contains(keyword) || custom.contains(keyword)) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasSatchelCustomData(ItemStack stack) {
      NbtComponent customData = (NbtComponent)stack.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      return customData != null && !customData.isEmpty() ? containsSatchelSignals(customData.copyNbt()) : false;
   }

   private static boolean containsSatchelSignals(NbtCompound compound) {
      for (Entry entry : com.axial.compat.Nbt.entries(compound)) {
         String key = normalize((String)entry.getKey());
         if (key.endsWith("satchel") || key.endsWith("capacity") || key.endsWith("contents") || key.endsWith("inventory") || key.endsWith("stored")) {
            return true;
         }

         NbtElement element = (NbtElement)entry.getValue();
         NbtCompound nested;
         if (element instanceof NbtCompound && containsSatchelSignals(nested = (NbtCompound)element)) {
            return true;
         }
      }

      return false;
   }

   private static SatchelHudDataTracker.SatchelCapacity findCapacity(ItemStack stack) {
      String currentText = readCompoundValue(
         stack,
         List.of(
            "satchel-current",
            "satchel-filled",
            "satchel-used",
            "satchel-amount",
            "satchel-count",
            "stored",
            "filled",
            "used",
            "current",
            "amount",
            "count",
            "occupied"
         )
      );
      String maxText = readCompoundValue(
         stack, List.of("satchel-max", "satchel-capacity", "satchel-size", "capacity", "max", "limit", "size", "slots", "total")
      );
      Integer current = parseFirstInteger(currentText);
      Integer max = parseFirstInteger(maxText);
      if (current != null && max != null && max > 0) {
         return new SatchelHudDataTracker.SatchelCapacity(current, max);
      } else {
         List<String> texts = collectSearchText(stack);

         for (String text : texts) {
            Matcher countMatcher = COUNT_PATTERN.matcher(text);
            if (countMatcher.find()) {
               int parsedCurrent = parseInt(countMatcher.group(1));
               int parsedMax = parseInt(countMatcher.group(2));
               if (parsedMax > 0) {
                  return new SatchelHudDataTracker.SatchelCapacity(parsedCurrent, parsedMax);
               }
            }

            Matcher ofMatcher;
            if ((ofMatcher = OF_PATTERN.matcher(text)).find()) {
               int parsedCurrent = parseInt(ofMatcher.group(1));
               int parsedMax = parseInt(ofMatcher.group(2));
               if (parsedMax > 0) {
                  return new SatchelHudDataTracker.SatchelCapacity(parsedCurrent, parsedMax);
               }
            }
         }

         for (String text : texts) {
            Matcher percentMatcher = PERCENT_PATTERN.matcher(text);
            if (percentMatcher.find()) {
               int percent = Math.min(100, Math.max(0, (int)Math.round(parseDouble(percentMatcher.group(1)))));
               return new SatchelHudDataTracker.SatchelCapacity(percent, 100);
            }
         }

         SatchelHudDataTracker.SatchelCapacity inferred = inferFromListData(stack);
         return inferred != null ? inferred : null;
      }
   }

   private static SatchelHudDataTracker.SatchelCapacity inferFromListData(ItemStack stack) {
      NbtComponent customData = (NbtComponent)stack.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      return customData != null && !customData.isEmpty() ? inferFromListData(customData.copyNbt()) : null;
   }

   private static SatchelHudDataTracker.SatchelCapacity inferFromListData(NbtCompound compound) {
      SatchelHudDataTracker.SatchelCapacity best = null;

      for (Entry entry : com.axial.compat.Nbt.entries(compound)) {
         NbtElement element = (NbtElement)entry.getValue();
         if (element instanceof NbtCompound nested) {
            SatchelHudDataTracker.SatchelCapacity nestedCapacity = inferFromListData(nested);
            if (nestedCapacity != null && (best == null || nestedCapacity.max() > best.max())) {
               best = nestedCapacity;
            }
         } else {
            String key;
            NbtList list;
            if (element instanceof NbtList
               && !(list = (NbtList)element).isEmpty()
               && (
                  (key = normalize((String)entry.getKey())).contains("item")
                     || key.contains("content")
                     || key.contains("inventory")
                     || key.contains("slot")
                     || key.contains("stack")
               )) {
               int occupied = 0;

               for (NbtElement listElement : list) {
                  if (isNonEmptyItemElement(listElement)) {
                     occupied++;
                  }
               }

               if (occupied > 0) {
                  SatchelHudDataTracker.SatchelCapacity inferred = new SatchelHudDataTracker.SatchelCapacity(occupied, list.size());
                  if (best == null || inferred.max() > best.max()) {
                     best = inferred;
                  }
               }
            }
         }
      }

      return best;
   }

   private static boolean isNonEmptyItemElement(NbtElement element) {
      if (element instanceof NbtCompound compound) {
         for (String key : List.of("id", "item", "name", "value")) {
            if (compound.contains(key) && !compound.getString(key).isBlank()) {
               return true;
            }
         }

         if (compound.contains("Count") && compound.getInt("Count") > 0) {
            return true;
         }
      }

      return element != null && !element.toString().equals("{}");
   }

   private static SatchelHudDataTracker.SatchelEntry createPreviewEntry(String name, int current, int max) {
      ItemStack stack = new ItemStack(Items.BUNDLE);
      return new SatchelHudDataTracker.SatchelEntry(stack, name, current, max, 0, accentColorForName(name));
   }

   private static String buildLabel(ItemStack stack) {
      String name = stack.getName().getString().trim();
      if (name.isEmpty()) {
         name = "Satchel";
      }

      return name;
   }

   private static List<String> collectSearchText(ItemStack stack) {
      ArrayList<String> texts = new ArrayList<>();
      texts.add(stack.getName().getString());
      LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
      if (lore != null) {
         for (Text line : lore.lines()) {
            texts.add(line.getString());
         }
      }

      String customDataText;
      if ((customDataText = readCompoundValue(stack, List.of("satchel", "capacity", "contents", "inventory", "stored", "filled", "current", "max"))) != null) {
         texts.add(customDataText);
      }

      return texts;
   }

   private static String readLore(ItemStack stack) {
      LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
      if (lore == null) {
         return "";
      } else {
         StringBuilder builder = new StringBuilder();

         for (Text line : lore.lines()) {
            if (builder.length() > 0) {
               builder.append(' ');
            }

            builder.append(line.getString());
         }

         return builder.toString();
      }
   }

   private static String readCompoundValue(ItemStack stack, List<String> suffixes) {
      NbtComponent customData = (NbtComponent)stack.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      return customData != null && !customData.isEmpty() ? findStringBySuffix(customData.copyNbt(), suffixes) : null;
   }

   private static String findStringBySuffix(NbtCompound compound, List<String> suffixes) {
      for (Entry entry : com.axial.compat.Nbt.entries(compound)) {
         String key = normalize((String)entry.getKey());

         for (String string2 : suffixes) {
            if (key.endsWith(normalize(string2))) {
               return nbtElementToString((NbtElement)entry.getValue());
            }
         }

         Object v = entry.getValue();
         NbtCompound nested;
         String string;
         if (v instanceof NbtCompound && (string = findStringBySuffix(nested = (NbtCompound)v, suffixes)) != null) {
            return string;
         }
      }

      return null;
   }

   private static String nbtElementToString(NbtElement element) {
      NbtCompound compound;
      if (element instanceof NbtCompound && (compound = (NbtCompound)element).contains("value")) {
         return compound.getString("value");
      } else {
         String raw = element.toString();
         return raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"") ? raw.substring(1, raw.length() - 1) : raw;
      }
   }

   private static Integer parseFirstInteger(String raw) {
      if (raw != null && !raw.isBlank()) {
         Matcher matcher = Pattern.compile("([0-9]+)").matcher(raw.replace(",", ""));
         return matcher.find() ? parseInt(matcher.group(1)) : null;
      } else {
         return null;
      }
   }

   private static int accentColorForName(String name) {
      String lower = normalize(name);
      if (lower.contains("redstone")) {
         return -42406;
      } else if (lower.contains("gold")) {
         return -10166;
      } else if (lower.contains("iron")) {
         return -855310;
      } else if (lower.contains("coal")) {
         return -6381922;
      } else if (lower.contains("diamond")) {
         return -11016217;
      } else {
         return lower.contains("emerald") ? -10955158 : -1452982;
      }
   }

   private static String normalize(String value) {
      return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
   }

   private static int parseInt(String raw) {
      try {
         return Integer.parseInt(raw.replace(",", "").trim());
      } catch (NumberFormatException var2) {
         return 0;
      }
   }

   private static double parseDouble(String raw) {
      try {
         return Double.parseDouble(raw.replace(",", "").trim());
      } catch (NumberFormatException var2) {
         return 0.0;
      }
   }

   private static String formatNumber(int value) {
      return String.format(Locale.ROOT, "%,d", value);
   }

   @Environment(EnvType.CLIENT)
   private record SatchelCapacity(int current, int max) {
   }

   @Environment(EnvType.CLIENT)
   public record SatchelEntry(ItemStack stack, String label, int current, int max, int slot, int color) {
      public String countText() {
         return this.current >= 0 && this.max >= 0
            ? SatchelHudDataTracker.formatNumber(this.current) + " / " + SatchelHudDataTracker.formatNumber(this.max)
            : "Unknown";
      }

      public boolean hasKnownCapacity() {
         return this.current >= 0 && this.max >= 0;
      }
   }
}
