package com.zigythebird.bendable_cuboids.mixin;

import com.zigythebird.bendable_cuboids.api.ILayerDefinition;
import it.unimi.dsi.fastutil.Pair;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TextureDimensions;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(TexturedModelData.class)
public class LayerDefinitionMixin implements ILayerDefinition {
   @Shadow
   @Final
   private ModelData data;
   @Shadow
   @Final
   private TextureDimensions dimensions;

   @Override
   public ModelPart bakeRootWithBends(Map<String, Pair<Direction, Integer>> cuboidDataMap, Set<String> noBends) {
      return ((com.zigythebird.bendable_cuboids.api.IPartDefinition)this.data.getRoot()).bakeBendablePart(this.dimensions.width, this.dimensions.height, cuboidDataMap, noBends, "root");
   }
}
