/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client.cosmetics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticDefinition;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRenderMode;
import com.geckolib.renderer.GeoArmorRenderer;

@Environment(value=EnvType.CLIENT)
public final class ArmorCosmeticRegistry {
    private static final Identifier BLANK_ANIMATION = Identifier.fromNamespaceAndPath((String)"axialutils", (String)"geckolib/animations/blank.animation.json");
    private static final Map<Integer, ArmorCosmeticDefinition> BY_CMD = new HashMap<Integer, ArmorCosmeticDefinition>();

    private ArmorCosmeticRegistry() {
    }

    public static ArmorCosmeticDefinition register(int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource) {
        return ArmorCosmeticRegistry.register(customModelData, slot, modelResource, textureResource, BLANK_ANIMATION, ArmorCosmeticRenderMode.ARMOR_SEGMENTS, ArmorCosmeticRegistry.defaultSegments(slot));
    }

    public static ArmorCosmeticDefinition register(int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource, Identifier animationResource, ArmorCosmeticRenderMode renderMode, List<GeoArmorRenderer.ArmorSegment> segments) {
        if (BY_CMD.containsKey(customModelData)) {
            throw new IllegalArgumentException("Duplicate armor cosmetic CMD: " + customModelData);
        }
        ArmorCosmeticDefinition definition = new ArmorCosmeticDefinition(customModelData, slot, modelResource, textureResource, animationResource, renderMode, segments);
        BY_CMD.put(customModelData, definition);
        return definition;
    }

    public static ArmorCosmeticDefinition registerFullModel(int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource) {
        return ArmorCosmeticRegistry.register(customModelData, slot, modelResource, textureResource, BLANK_ANIMATION, ArmorCosmeticRenderMode.FULL_MODEL, List.of());
    }

    public static ArmorCosmeticDefinition registerFullModel(int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource, Identifier animationResource) {
        return ArmorCosmeticRegistry.register(customModelData, slot, modelResource, textureResource, animationResource, ArmorCosmeticRenderMode.FULL_MODEL, List.of());
    }

    public static Optional<ArmorCosmeticDefinition> find(ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        CustomModelData customModelData = (CustomModelData)stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (customModelData == null) {
            return Optional.empty();
        }
        Float value = customModelData.getFloat(0);
        if (value == null) {
            return Optional.empty();
        }
        ArmorCosmeticDefinition definition = BY_CMD.get(Math.round(value.floatValue()));
        if (definition == null || definition.slot() != slot) {
            return Optional.empty();
        }
        return Optional.of(definition);
    }

    public static List<ArmorCosmeticDefinition> all() {
        return List.copyOf(BY_CMD.values());
    }

    private static List<GeoArmorRenderer.ArmorSegment> defaultSegments(EquipmentSlot slot) {
        return switch (slot) {
            case EquipmentSlot.HEAD -> List.of(GeoArmorRenderer.ArmorSegment.HEAD);
            case EquipmentSlot.CHEST -> List.of(GeoArmorRenderer.ArmorSegment.CHEST, GeoArmorRenderer.ArmorSegment.LEFT_ARM, GeoArmorRenderer.ArmorSegment.RIGHT_ARM);
            case EquipmentSlot.LEGS -> List.of(GeoArmorRenderer.ArmorSegment.LEFT_LEG, GeoArmorRenderer.ArmorSegment.RIGHT_LEG);
            case EquipmentSlot.FEET -> List.of(GeoArmorRenderer.ArmorSegment.LEFT_FOOT, GeoArmorRenderer.ArmorSegment.RIGHT_FOOT);
            default -> List.of();
        };
    }
}

