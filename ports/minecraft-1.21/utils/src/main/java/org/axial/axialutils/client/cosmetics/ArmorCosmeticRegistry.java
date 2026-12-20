package org.axial.axialutils.client.cosmetics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.axial.axialutils.client.cosmetics.ArmorSegment;

@Environment(EnvType.CLIENT)
public final class ArmorCosmeticRegistry {
   private static final Identifier BLANK_ANIMATION = Identifier.of("axialutils", "geckolib/animations/blank.animation.json");
   private static final Map<Integer, ArmorCosmeticDefinition> BY_CMD = new HashMap<>();

   private ArmorCosmeticRegistry() {
   }

   public static ArmorCosmeticDefinition register(int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource) {
      return register(customModelData, slot, modelResource, textureResource, BLANK_ANIMATION, ArmorCosmeticRenderMode.ARMOR_SEGMENTS, defaultSegments(slot));
   }

   public static ArmorCosmeticDefinition register(
      int customModelData,
      EquipmentSlot slot,
      Identifier modelResource,
      Identifier textureResource,
      Identifier animationResource,
      ArmorCosmeticRenderMode renderMode,
      List<ArmorSegment> segments
   ) {
      if (BY_CMD.containsKey(customModelData)) {
         throw new IllegalArgumentException("Duplicate armor cosmetic CMD: " + customModelData);
      } else {
         ArmorCosmeticDefinition definition = new ArmorCosmeticDefinition(
            customModelData, slot, modelResource, textureResource, animationResource, renderMode, segments
         );
         BY_CMD.put(customModelData, definition);
         return definition;
      }
   }

   public static ArmorCosmeticDefinition registerFullModel(int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource) {
      return register(customModelData, slot, modelResource, textureResource, BLANK_ANIMATION, ArmorCosmeticRenderMode.FULL_MODEL, List.of());
   }

   public static ArmorCosmeticDefinition registerFullModel(
      int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource, Identifier animationResource
   ) {
      return register(customModelData, slot, modelResource, textureResource, animationResource, ArmorCosmeticRenderMode.FULL_MODEL, List.of());
   }

   public static Optional<ArmorCosmeticDefinition> find(ItemStack stack, EquipmentSlot slot) {
      if (stack.isEmpty()) {
         return Optional.empty();
      } else {
         var component = stack.get(DataComponentTypes.CUSTOM_MODEL_DATA);
         Integer customModelData = component == null ? null : component.value();
         ArmorCosmeticDefinition definition = customModelData == null ? null : BY_CMD.get(customModelData);
         return definition != null && definition.slot() == slot ? Optional.of(definition) : Optional.empty();
      }
   }

   public static List<ArmorCosmeticDefinition> all() {
      return List.copyOf(BY_CMD.values());
   }

   private static List<ArmorSegment> defaultSegments(EquipmentSlot slot) {
      return switch (slot) {
         case HEAD -> List.of(ArmorSegment.HEAD);
         case CHEST -> List.of(ArmorSegment.CHEST, ArmorSegment.LEFT_ARM, ArmorSegment.RIGHT_ARM);
         case LEGS -> List.of(ArmorSegment.LEFT_LEG, ArmorSegment.RIGHT_LEG);
         case FEET -> List.of(ArmorSegment.LEFT_FOOT, ArmorSegment.RIGHT_FOOT);
         default -> List.of();
      };
   }
}
