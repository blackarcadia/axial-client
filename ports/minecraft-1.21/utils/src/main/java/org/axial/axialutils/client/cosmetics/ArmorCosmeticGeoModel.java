package org.axial.axialutils.client.cosmetics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;


@Environment(EnvType.CLIENT)
public final class ArmorCosmeticGeoModel extends GeoModel<ArmorCosmeticItem> {
   private final ArmorCosmeticDefinition definition;

   public ArmorCosmeticGeoModel(ArmorCosmeticDefinition definition) {
      this.definition = definition;
   }

   public Identifier getModelResource(ArmorCosmeticItem animatable) {
      return this.definition.modelResource().withPath(path -> path.replace("geckolib/models/", "geo/"));
   }

   public Identifier getTextureResource(ArmorCosmeticItem animatable) {
      return this.definition.textureResource();
   }

   public Identifier getAnimationResource(ArmorCosmeticItem animatable) {
      return this.definition.animationResource().withPath(path -> path.replace("geckolib/animations/", "animations/"));
   }

   public Identifier[] getAnimationResourceFallbacks(ArmorCosmeticItem animatable) {
      return new Identifier[0];
   }
}
