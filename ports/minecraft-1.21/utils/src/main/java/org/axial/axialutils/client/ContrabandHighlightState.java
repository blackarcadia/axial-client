package org.axial.axialutils.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

@Environment(EnvType.CLIENT)
public final class ContrabandHighlightState {
   private static final int CACHE_CAPACITY = 512;
   private static final int BASIC_COLOR = 1149272192;
   private static final int RARE_COLOR = 1140915968;
   private static final int ELITE_COLOR = 1157627648;
   private static final int LEGENDARY_COLOR = 1157597696;
   private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
   private static final String CONTRABAND_KEY = "prisonscore:contraband";
   private static final String CONTRABAND_TIER_KEY = "prisonscore:contraband-tier";
   private static final String CONTRABAND_TIER_LEVEL_KEY = "prisonscore:contraband-tier-level";
   private static final Map<Integer, Integer> CONTRABAND_TIER_COLORS = Map.of(1, 1149272192, 2, 1140915968, 3, 1157627648, 4, 1157597696);
   private static final Map<ContrabandHighlightState.CacheKey, Integer> OVERLAY_COLOR_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<ContrabandHighlightState.CacheKey, Integer>(512, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<ContrabandHighlightState.CacheKey, Integer> eldest) {
            return this.size() > 512;
         }
      }
   );

   private ContrabandHighlightState() {
   }

   public static boolean isContraband(ItemStack stack) {
      return isEnabled() && getContrabandOverlayColor(stack) != 0;
   }

   public static boolean isEnabled() {
      return Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights);
   }

   public static int getContrabandOverlayColor(ItemStack stack) {
      if (!isEnabled()) {
         return 0;
      } else if (stack != null && !stack.isEmpty()) {
         ContrabandHighlightState.CacheKey key = new ContrabandHighlightState.CacheKey(stack);
         Integer cached = OVERLAY_COLOR_CACHE.get(key);
         if (cached != null) {
            return cached;
         } else {
            int computed = computeContrabandOverlayColor(stack);
            OVERLAY_COLOR_CACHE.put(key, computed);
            return computed;
         }
      } else {
         return 0;
      }
   }

   private static int computeContrabandOverlayColor(ItemStack stack) {
      return findContrabandOverlayColor(stack);
   }

   public static float[] getContrabandOverlayRgb(ItemStack stack) {
      int color = getContrabandOverlayColor(stack);
      return color == 0
         ? null
         : new float[]{(color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24 & 0xFF) / 255.0F};
   }

   private static int findContrabandOverlayColor(ItemStack stack) {
      NbtComponent customData = (NbtComponent)stack.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      return customData != null && !customData.isEmpty() ? findContrabandOverlayColor(customData.copyNbt()) : 0;
   }

   private static int findContrabandOverlayColor(NbtCompound compound) {
      Integer tierColor = findTierColor(compound);
      if (tierColor != null) {
         return tierColor;
      } else {
         return containsContraband(compound) ? 1149272192 : 0;
      }
   }

   private static int findContrabandOverlayColor(NbtList list) {
      for (NbtElement element : list) {
         if (element instanceof NbtCompound nestedCompound) {
            int nestedColor = findContrabandOverlayColor(nestedCompound);
            if (nestedColor != 0) {
               return nestedColor;
            }
         }

         if (element instanceof NbtList nestedList) {
            int nestedColor = findContrabandOverlayColor(nestedList);
            if (nestedColor != 0) {
               return nestedColor;
            }
         }
      }

      return 0;
   }

   private static NbtCompound findNestedCompound(NbtCompound compound, String key) {
      for (Entry<String, NbtElement> entry : com.axial.compat.Nbt.entries(compound)) {
         NbtElement element = entry.getValue();
         if (key.equals(entry.getKey()) && element instanceof NbtCompound nestedCompound) {
            return nestedCompound;
         }

         if (element instanceof NbtCompound nestedCompound) {
            NbtCompound found = findNestedCompound(nestedCompound, key);
            if (found != null) {
               return found;
            }
         }

         if (element instanceof NbtList nestedList) {
            NbtCompound found = findNestedCompound(nestedList, key);
            if (found != null) {
               return found;
            }
         }
      }

      return null;
   }

   private static NbtCompound findNestedCompound(NbtList list, String key) {
      for (NbtElement element : list) {
         if (element instanceof NbtCompound nestedCompound) {
            NbtCompound found = findNestedCompound(nestedCompound, key);
            if (found != null) {
               return found;
            }
         }

         if (element instanceof NbtList nestedList) {
            NbtCompound found = findNestedCompound(nestedList, key);
            if (found != null) {
               return found;
            }
         }
      }

      return null;
   }

   private static int readContrabandTierLevel(NbtCompound compound) {
      NbtElement tierLevel = compound.get("prisonscore:contraband-tier-level");
      if (tierLevel != null) {
         return parseTierValue(tierLevel);
      } else {
         NbtElement tier = compound.get("prisonscore:contraband-tier");
         return tier != null ? parseTierValue(tier) : 0;
      }
   }

   private static Integer findTierColor(NbtCompound compound) {
      NbtElement tierLevel = compound.get("prisonscore:contraband-tier-level");
      if (tierLevel != null) {
         int color = colorForTierValue(parseTierValue(tierLevel));
         if (color != 0) {
            return color;
         }
      }

      NbtElement tier = compound.get("prisonscore:contraband-tier");
      if (tier != null) {
         int color = colorForTierValue(parseTierValue(tier));
         if (color != 0) {
            return color;
         }
      }

      for (Entry<String, NbtElement> entry : com.axial.compat.Nbt.entries(compound)) {
         NbtElement element = entry.getValue();
         if (element instanceof NbtCompound nestedCompound) {
            Integer nestedColor = findTierColor(nestedCompound);
            if (nestedColor != null) {
               return nestedColor;
            }
         }

         if (element instanceof NbtList nestedList) {
            Integer nestedColor = findTierColor(nestedList);
            if (nestedColor != null) {
               return nestedColor;
            }
         }
      }

      return null;
   }

   private static Integer findTierColor(NbtList list) {
      for (NbtElement element : list) {
         if (element instanceof NbtCompound nestedCompound) {
            Integer nestedColor = findTierColor(nestedCompound);
            if (nestedColor != null) {
               return nestedColor;
            }
         }

         if (element instanceof NbtList nestedList) {
            Integer nestedColor = findTierColor(nestedList);
            if (nestedColor != null) {
               return nestedColor;
            }
         }
      }

      return null;
   }

   private static int colorForTierValue(int tierLevel) {
      Integer color = CONTRABAND_TIER_COLORS.get(tierLevel);
      return color == null ? 0 : color;
   }

   private static boolean containsContraband(NbtCompound compound) {
      if (compound.contains("prisonscore:contraband")) {
         return true;
      } else {
         for (Entry<String, NbtElement> entry : com.axial.compat.Nbt.entries(compound)) {
            NbtElement element = entry.getValue();
            if (element instanceof NbtCompound nestedCompound && containsContraband(nestedCompound)) {
               return true;
            }

            if (element instanceof NbtList nestedList && containsContraband(nestedList)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean containsContraband(NbtList list) {
      for (NbtElement element : list) {
         if (element instanceof NbtCompound nestedCompound && containsContraband(nestedCompound)) {
            return true;
         }

         if (element instanceof NbtList nestedList && containsContraband(nestedList)) {
            return true;
         }
      }

      return false;
   }

   private static int parseTierValue(NbtElement element) {
      if (element == null) {
         return 0;
      } else {
         int numericValue = (element instanceof net.minecraft.nbt.AbstractNbtNumber number ? number.intValue() : 0);
         if (CONTRABAND_TIER_COLORS.containsKey(numericValue)) {
            return numericValue;
         } else {
            String raw = nbtElementToString(element).trim().toLowerCase(Locale.ROOT);
            if (raw.isEmpty()) {
               return 0;
            } else {
               try {
                  int value = Integer.parseInt(raw);
                  if (CONTRABAND_TIER_COLORS.containsKey(value)) {
                     return value;
                  }
               } catch (NumberFormatException var5) {
               }
               return switch (raw) {
                  case "basic" -> 1;
                  case "rare" -> 2;
                  case "elite" -> 3;
                  case "legendary" -> 4;
                  default -> 0;
               };
            }
         }
      }
   }

   private static String nbtElementToString(NbtElement element) {
      if (element == null) {
         return "";
      } else {
         NbtCompound compound;
         if (element instanceof NbtCompound && (compound = (NbtCompound)element).contains("value")) {
            return compound.getString("value");
         } else {
            String raw = element.toString();
            return raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"") ? raw.substring(1, raw.length() - 1) : raw;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static final class CacheKey {
      private final ItemStack stack;
      private final Object item;
      private final Object components;

      private CacheKey(ItemStack stack) {
         this.stack = stack;
         this.item = stack.getItem();
         this.components = stack.getComponents();
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else {
            return !(obj instanceof ContrabandHighlightState.CacheKey other)
               ? false
               : this.stack == other.stack && this.item == other.item && this.components == other.components;
         }
      }

      @Override
      public int hashCode() {
         int result = System.identityHashCode(this.stack);
         result = 31 * result + System.identityHashCode(this.item);
         return 31 * result + System.identityHashCode(this.components);
      }
   }
}
