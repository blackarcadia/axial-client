package org.axial.axialutils.client.cosmetics;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;
import org.axial.axialutils.client.cosmetics.ArmorSegment;

@Environment(EnvType.CLIENT)
public final class ArmorCosmeticDefinition {
   private final int customModelData;
   private final EquipmentSlot slot;
   private final Identifier modelResource;
   private final Identifier textureResource;
   private final Identifier animationResource;
   private final ArmorCosmeticRenderMode renderMode;
   private final List<ArmorSegment> segments;
   private ArmorCosmeticGeoRenderer renderer;

   public ArmorCosmeticDefinition(
      int customModelData,
      EquipmentSlot slot,
      Identifier modelResource,
      Identifier textureResource,
      Identifier animationResource,
      ArmorCosmeticRenderMode renderMode,
      List<ArmorSegment> segments
   ) {
      this.customModelData = customModelData;
      this.slot = slot;
      this.modelResource = modelResource;
      this.textureResource = textureResource;
      this.animationResource = animationResource;
      this.renderMode = renderMode;
      this.segments = List.copyOf(segments);
   }

   public int customModelData() {
      return this.customModelData;
   }

   public EquipmentSlot slot() {
      return this.slot;
   }

   public Identifier modelResource() {
      return this.modelResource;
   }

   public Identifier textureResource() {
      return this.textureResource;
   }

   public Identifier animationResource() {
      return this.animationResource;
   }

   public ArmorCosmeticRenderMode renderMode() {
      return this.renderMode;
   }

   public List<ArmorSegment> segments() {
      return this.segments;
   }

   public ArmorCosmeticItem animatable() {
      return ArmorCosmeticItem.INSTANCE;
   }

   public ArmorCosmeticGeoRenderer renderer() {
      if (this.renderer == null) this.renderer = new ArmorCosmeticGeoRenderer(this);
      return this.renderer;
   }
}
