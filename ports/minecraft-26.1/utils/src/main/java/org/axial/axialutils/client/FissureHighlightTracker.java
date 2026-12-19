/*
 * Decompiled with CFR 0.152.
 */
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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.axial.axialutils.client.AxialConfigManager;

@Environment(value=EnvType.CLIENT)
public final class FissureHighlightTracker {
    private static final Map<String, Set<Block>> ALLOWED_BLOCKS_BY_PICKAXE_TYPE = Map.of("wooden", Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE), "stone", Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE), "iron", Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE), "golden", Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE), "diamond", Set.of(Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE));
    private static final long CLUSTER_WINDOW_MS = 35L;
    private static final long HIGHLIGHT_DURATION_MS = 1000L;
    private static final int MIN_CLUSTER_SIZE = 2;
    private static final int MAX_CLUSTER_DISTANCE = 4;
    private static final Map<BlockPos, Long> HIGHLIGHTS = new HashMap<BlockPos, Long>();
    private static final Deque<PacketEvent> RECENT_EVENTS = new ArrayDeque<PacketEvent>();

    private FissureHighlightTracker() {
    }

    public static void onBlockBreakingProgress(Level world, BlockPos pos, int progress) {
        if (!Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights)) {
            FissureHighlightTracker.clear();
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            FissureHighlightTracker.clear();
            return;
        }
        long now = System.currentTimeMillis();
        FissureHighlightTracker.prune(world, now);
        ItemStack heldStack = client.player.getMainHandItem();
        if (FissureHighlightTracker.getFissureLevel(heldStack) <= 0) {
            return;
        }
        Set<Block> allowedBlocks = FissureHighlightTracker.getAllowedBlocks(heldStack);
        if (allowedBlocks.isEmpty()) {
            return;
        }
        BlockPos immutablePos = pos.immutable();
        if (progress < 0) {
            HIGHLIGHTS.remove(immutablePos);
            return;
        }
        if (!FissureHighlightTracker.isAllowedTarget(world, immutablePos, allowedBlocks)) {
            return;
        }
        RECENT_EVENTS.addLast(new PacketEvent(immutablePos, now));
        LinkedHashSet<BlockPos> cluster = new LinkedHashSet<BlockPos>();
        for (PacketEvent event : RECENT_EVENTS) {
            if (!FissureHighlightTracker.isNearby(immutablePos, event.pos) || !FissureHighlightTracker.isAllowedTarget(world, event.pos, allowedBlocks)) continue;
            cluster.add(event.pos);
        }
        if (cluster.size() < 2) {
            return;
        }
        BlockPos targetedPos = FissureHighlightTracker.getTargetedBlock(client);
        long expiresAt = now + 1000L;
        for (BlockPos clusterPos : cluster) {
            if (clusterPos.equals(immutablePos) || clusterPos.equals(targetedPos)) continue;
            HIGHLIGHTS.put(clusterPos, expiresAt);
        }
    }

    public static List<BlockPos> highlightedPositions(Minecraft client) {
        if (!Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights)) {
            FissureHighlightTracker.clear();
            return List.of();
        }
        if (client.level == null) {
            FissureHighlightTracker.clear();
            return List.of();
        }
        FissureHighlightTracker.prune((Level)client.level, System.currentTimeMillis());
        return List.copyOf(HIGHLIGHTS.keySet());
    }

    public static void clear() {
        HIGHLIGHTS.clear();
        RECENT_EVENTS.clear();
    }

    private static void prune(Level world, long now) {
        while (!RECENT_EVENTS.isEmpty() && now - FissureHighlightTracker.RECENT_EVENTS.peekFirst().timestamp > 35L) {
            RECENT_EVENTS.removeFirst();
        }
        HIGHLIGHTS.entrySet().removeIf(entry -> (Long)entry.getValue() < now || !FissureHighlightTracker.isRenderableTarget(world, (BlockPos)entry.getKey()));
    }

    private static boolean isNearby(BlockPos first, BlockPos second) {
        return Math.abs(first.getX() - second.getX()) <= 4 && Math.abs(first.getY() - second.getY()) <= 4 && Math.abs(first.getZ() - second.getZ()) <= 4;
    }

    private static BlockPos getTargetedBlock(Minecraft client) {
        HitResult hitResult = client.hitResult;
        if (hitResult instanceof BlockHitResult) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                return blockHitResult.getBlockPos();
            }
        }
        return null;
    }

    private static boolean isAllowedTarget(Level world, BlockPos pos, Set<Block> allowedBlocks) {
        BlockState state = world.getBlockState(pos);
        return !state.isAir() && !state.is(Blocks.STONE) && allowedBlocks.contains(state.getBlock());
    }

    private static boolean isRenderableTarget(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return !state.isAir() && !state.is(Blocks.STONE);
    }

    private static int getFissureLevel(ItemStack stack) {
        Map<String, Integer> enchants = FissureHighlightTracker.getEnchantMap(stack);
        Integer fissureLevel = enchants.get("fissure");
        if (fissureLevel != null && fissureLevel > 0) {
            return fissureLevel;
        }
        ItemLore lore = (ItemLore)stack.getComponents().get(DataComponents.LORE);
        if (lore == null) {
            return 0;
        }
        for (Component line : lore.lines()) {
            Integer parsedLevel;
            String plain = line.getString().toLowerCase(Locale.ROOT);
            if (!plain.contains("fissure") || (parsedLevel = FissureHighlightTracker.extractTrailingInteger(plain)) == null || parsedLevel <= 0) continue;
            return parsedLevel;
        }
        return 0;
    }

    private static Set<Block> getAllowedBlocks(ItemStack stack) {
        String pickaxeType = FissureHighlightTracker.findCustomDataString(stack, "pickaxe-type");
        if (pickaxeType == null) {
            return Set.of();
        }
        return ALLOWED_BLOCKS_BY_PICKAXE_TYPE.getOrDefault(pickaxeType.toLowerCase(Locale.ROOT), Set.of());
    }

    private static Map<String, Integer> getEnchantMap(ItemStack stack) {
        String raw = FissureHighlightTracker.findCustomDataString(stack, "pickaxe-enchants");
        if (raw == null || raw.isBlank()) {
            return Map.of();
        }
        HashMap<String, Integer> enchants = new HashMap<String, Integer>();
        for (String part : raw.split(";")) {
            String[] split = part.split(":");
            if (split.length != 2) continue;
            try {
                enchants.put(split[0].trim().toLowerCase(Locale.ROOT), Integer.parseInt(split[1].trim()));
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
        return enchants;
    }

    private static String findCustomDataString(ItemStack stack, String keySuffix) {
        CustomData customData = (CustomData)stack.getComponents().get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return null;
        }
        return FissureHighlightTracker.findStringBySuffix(customData.copyTag(), keySuffix);
    }

    private static String findStringBySuffix(CompoundTag compound, String keySuffix) {
        for (Map.Entry entry : compound.entrySet()) {
            CompoundTag nestedCompound;
            String nestedValue;
            String key = (String)entry.getKey();
            Tag element = (Tag)entry.getValue();
            if (key.toLowerCase(Locale.ROOT).endsWith(keySuffix)) {
                return FissureHighlightTracker.nbtElementToString(element);
            }
            if (!(element instanceof CompoundTag) || (nestedValue = FissureHighlightTracker.findStringBySuffix(nestedCompound = (CompoundTag)element, keySuffix)) == null) continue;
            return nestedValue;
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

    private static Integer extractTrailingInteger(String text) {
        int start;
        ArrayList<Integer> digits = new ArrayList<Integer>();
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            if (!Character.isDigit(c)) continue;
            digits.add(i);
        }
        if (digits.isEmpty()) {
            return null;
        }
        for (start = ((Integer)digits.get(digits.size() - 1)).intValue(); start > 0 && Character.isDigit(text.charAt(start - 1)); --start) {
        }
        try {
            return Integer.parseInt(text.substring(start).trim());
        }
        catch (NumberFormatException ignored) {
            return null;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record PacketEvent(BlockPos pos, long timestamp) {
    }
}

