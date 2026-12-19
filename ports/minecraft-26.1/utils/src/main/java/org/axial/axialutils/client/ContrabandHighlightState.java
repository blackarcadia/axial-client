/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.axial.axialutils.client.AxialConfigManager;

@Environment(value=EnvType.CLIENT)
public final class ContrabandHighlightState {
    private static final int BASIC_COLOR = -2009449926;
    private static final int RARE_COLOR = -2007443862;
    private static final int ELITE_COLOR = -1998073268;
    private static final int LEGENDARY_COLOR = -1997370834;

    private ContrabandHighlightState() {
    }

    public static boolean isContraband(ItemStack stack) {
        if (!Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights)) {
            return false;
        }
        return ContrabandHighlightState.getContrabandOverlayColor(stack) != 0;
    }

    public static int getContrabandOverlayColor(ItemStack stack) {
        if (!Boolean.TRUE.equals(AxialConfigManager.get().showContrabandHighlights)) {
            return 0;
        }
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        String contrabandType = ContrabandHighlightState.findCustomDataString(stack, "contraband-type");
        if (contrabandType == null || contrabandType.isBlank()) {
            return 0;
        }
        String normalized = contrabandType.toUpperCase(Locale.ROOT);
        if ("LEGENDARY".equals(normalized)) {
            return -1997370834;
        }
        if ("ELITE".equals(normalized)) {
            return -1998073268;
        }
        if ("RARE".equals(normalized)) {
            return -2007443862;
        }
        if ("BASIC".equals(normalized)) {
            return -2009449926;
        }
        return 0;
    }

    public static float[] getContrabandOverlayRgb(ItemStack stack) {
        int color = ContrabandHighlightState.getContrabandOverlayColor(stack);
        if (color == 0) {
            return null;
        }
        return new float[]{(float)(color >> 16 & 0xFF) / 255.0f, (float)(color >> 8 & 0xFF) / 255.0f, (float)(color & 0xFF) / 255.0f, (float)(color >>> 24 & 0xFF) / 255.0f};
    }

    private static String findCustomDataString(ItemStack stack, String keySuffix) {
        CustomData customData = (CustomData)stack.getComponents().get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return null;
        }
        return ContrabandHighlightState.findStringBySuffix(customData.copyTag(), keySuffix);
    }

    private static String findStringBySuffix(CompoundTag compound, String keySuffix) {
        for (Map.Entry entry : compound.entrySet()) {
            CompoundTag nestedCompound;
            String nestedValue;
            String key = (String)entry.getKey();
            Tag element = (Tag)entry.getValue();
            if (key.toLowerCase(Locale.ROOT).endsWith(keySuffix)) {
                return ContrabandHighlightState.nbtElementToString(element);
            }
            if (!(element instanceof CompoundTag) || (nestedValue = ContrabandHighlightState.findStringBySuffix(nestedCompound = (CompoundTag)element, keySuffix)) == null) continue;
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
}

