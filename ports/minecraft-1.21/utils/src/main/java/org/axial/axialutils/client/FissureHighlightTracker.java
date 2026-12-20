package org.axial.axialutils.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public final class FissureHighlightTracker {
   private static final Map<String, Set<Block>> ALLOWED_BLOCKS_BY_PICKAXE_TYPE = Map.of(
      "wooden",
      Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE),
      "stone",
      Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE),
      "iron",
      Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE),
      "golden",
      Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE),
      "diamond",
      Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE)
   );
   private static final long CLUSTER_WINDOW_MS = 35L;
   private static final long HIGHLIGHT_DURATION_MS = 1000L;
   private static final int MIN_CLUSTER_SIZE = 2;
   private static final int MAX_CLUSTER_DISTANCE = 4;
   private static final Map<BlockPos, Long> HIGHLIGHTS = new HashMap<>();
   private static final Deque<FissureHighlightTracker.PacketEvent> RECENT_EVENTS = new ArrayDeque<>();

   private FissureHighlightTracker() {
   }

   public static void onBlockBreakingProgress(World world, BlockPos pos, int progress) {
      if (!Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights)) {
         clear();
      } else {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client.player == null) {
            clear();
         } else {
            long now = System.currentTimeMillis();
            prune(world, now);
            ItemStack heldStack = client.player.getMainHandStack();
            if (getFissureLevel(heldStack) > 0) {
               Set<Block> allowedBlocks = getAllowedBlocks(heldStack);
               if (!allowedBlocks.isEmpty()) {
                  BlockPos immutablePos = pos.toImmutable();
                  if (progress < 0) {
                     HIGHLIGHTS.remove(immutablePos);
                  } else if (isAllowedTarget(world, immutablePos, allowedBlocks)) {
                     RECENT_EVENTS.addLast(new FissureHighlightTracker.PacketEvent(immutablePos, now));
                     LinkedHashSet<BlockPos> cluster = new LinkedHashSet<>();

                     for (FissureHighlightTracker.PacketEvent event : RECENT_EVENTS) {
                        if (isNearby(immutablePos, event.pos) && isAllowedTarget(world, event.pos, allowedBlocks)) {
                           cluster.add(event.pos);
                        }
                     }

                     if (cluster.size() >= 2) {
                        BlockPos targetedPos = getTargetedBlock(client);
                        long expiresAt = now + 1000L;

                        for (BlockPos clusterPos : cluster) {
                           if (!clusterPos.equals(immutablePos) && !clusterPos.equals(targetedPos)) {
                              HIGHLIGHTS.put(clusterPos, expiresAt);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static List<BlockPos> highlightedPositions(MinecraftClient client) {
      if (!Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights)) {
         clear();
         return List.of();
      } else if (client.world == null) {
         clear();
         return List.of();
      } else {
         prune(client.world, System.currentTimeMillis());
         return List.copyOf(HIGHLIGHTS.keySet());
      }
   }

   public static void clear() {
      HIGHLIGHTS.clear();
      RECENT_EVENTS.clear();
   }

   private static void prune(World world, long now) {
      while (!RECENT_EVENTS.isEmpty() && now - RECENT_EVENTS.peekFirst().timestamp > 35L) {
         RECENT_EVENTS.removeFirst();
      }

      HIGHLIGHTS.entrySet().removeIf(entry -> entry.getValue() < now || !isRenderableTarget(world, entry.getKey()));
   }

   private static boolean isNearby(BlockPos first, BlockPos second) {
      return Math.abs(first.getX() - second.getX()) <= 4 && Math.abs(first.getY() - second.getY()) <= 4 && Math.abs(first.getZ() - second.getZ()) <= 4;
   }

   private static BlockPos getTargetedBlock(MinecraftClient client) {
      HitResult hitResult = client.crosshairTarget;
      return hitResult instanceof BlockHitResult blockHitResult && hitResult.getType() == Type.BLOCK ? blockHitResult.getBlockPos() : null;
   }

   private static boolean isAllowedTarget(World world, BlockPos pos, Set<Block> allowedBlocks) {
      BlockState state = world.getBlockState(pos);
      return !state.isAir() && !state.isOf(Blocks.STONE) && allowedBlocks.contains(state.getBlock());
   }

   private static boolean isRenderableTarget(World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      return !state.isAir() && !state.isOf(Blocks.STONE);
   }

   private static int getFissureLevel(ItemStack stack) {
      Map<String, Integer> enchants = getEnchantMap(stack);
      Integer fissureLevel = enchants.get("fissure");
      if (fissureLevel != null && fissureLevel > 0) {
         return fissureLevel;
      } else {
         LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
         if (lore == null) {
            return 0;
         } else {
            for (Text line : lore.lines()) {
               String plain = line.getString().toLowerCase(Locale.ROOT);
               Integer parsedLevel;
               if (plain.contains("fissure") && (parsedLevel = extractTrailingInteger(plain)) != null && parsedLevel > 0) {
                  return parsedLevel;
               }
            }

            return 0;
         }
      }
   }

   private static Set<Block> getAllowedBlocks(ItemStack stack) {
      String pickaxeType = findCustomDataString(stack, "pickaxe-type");
      return pickaxeType == null ? Set.of() : ALLOWED_BLOCKS_BY_PICKAXE_TYPE.getOrDefault(pickaxeType.toLowerCase(Locale.ROOT), Set.of());
   }

   private static Map<String, Integer> getEnchantMap(ItemStack stack) {
      String raw = findCustomDataString(stack, "pickaxe-enchants");
      if (raw != null && !raw.isBlank()) {
         HashMap<String, Integer> enchants = new HashMap<>();

         for (String part : raw.split(";")) {
            String[] split = part.split(":");
            if (split.length == 2) {
               try {
                  enchants.put(split[0].trim().toLowerCase(Locale.ROOT), Integer.parseInt(split[1].trim()));
               } catch (NumberFormatException var9) {
               }
            }
         }

         return enchants;
      } else {
         return Map.of();
      }
   }

   private static String findCustomDataString(ItemStack stack, String keySuffix) {
      NbtComponent customData = (NbtComponent)stack.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      return customData != null && !customData.isEmpty() ? findStringBySuffix(customData.copyNbt(), keySuffix) : null;
   }

   private static String findStringBySuffix(NbtCompound compound, String keySuffix) {
      for (Entry entry : com.axial.compat.Nbt.entries(compound)) {
         String key = (String)entry.getKey();
         NbtElement element = (NbtElement)entry.getValue();
         if (key.toLowerCase(Locale.ROOT).endsWith(keySuffix)) {
            return nbtElementToString(element);
         }

         NbtCompound nestedCompound;
         String nestedValue;
         if (element instanceof NbtCompound && (nestedValue = findStringBySuffix(nestedCompound = (NbtCompound)element, keySuffix)) != null) {
            return nestedValue;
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

   private static Integer extractTrailingInteger(String text) {
      ArrayList<Integer> digits = new ArrayList<>();

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (Character.isDigit(c)) {
            digits.add(i);
         }
      }

      if (digits.isEmpty()) {
         return null;
      } else {
         int start = digits.get(digits.size() - 1);

         while (start > 0 && Character.isDigit(text.charAt(start - 1))) {
            start--;
         }

         try {
            return Integer.parseInt(text.substring(start).trim());
         } catch (NumberFormatException var5) {
            return null;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private record PacketEvent(BlockPos pos, long timestamp) {
   }
}
