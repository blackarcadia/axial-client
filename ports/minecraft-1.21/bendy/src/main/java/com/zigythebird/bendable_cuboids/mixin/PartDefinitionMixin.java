package com.zigythebird.bendable_cuboids.mixin;

import com.google.common.collect.ImmutableList;
import com.zigythebird.bendable_cuboids.api.IPartDefinition;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.client.model.ModelCuboidData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.ModelPart.Cuboid;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ModelPartData.class)
public abstract class PartDefinitionMixin implements IPartDefinition {
   @Shadow
   @Final
   private Map<String, ModelPartData> children;
   @Shadow
   @Final
   private List<ModelCuboidData> cuboidData;
   @Shadow
   @Final
   private ModelTransform rotationData;

   @Shadow
   public abstract ModelPart createPart(int var1, int var2);

   @Override
   public ModelPart bakeBendablePart(int texWidth, int texHeight, Map<String, Pair<Direction, Integer>> cuboidDataMap, Set<String> noBends, String name) {
      if (noBends.contains(name)) {
         return this.createPart(texWidth, texHeight);
      } else {
         Pair<Direction, Integer> cuboidData = cuboidDataMap.getOrDefault(name, Pair.of(Direction.UP, -1));
         Object2ObjectArrayMap<String, ModelPart> object2objectarraymap = this.children
            .entrySet()
            .stream()
            .collect(
               Collectors.toMap(
                  Entry::getKey,
                  partDefinitionMap -> ((IPartDefinition)partDefinitionMap.getValue())
                     .bakeBendablePart(texWidth, texHeight, cuboidDataMap, noBends, (String)partDefinitionMap.getKey()),
                  (modelPart, modelPart1) -> modelPart,
                  Object2ObjectArrayMap::new
               )
            );
         List<Cuboid> list = this.cuboidData
            .stream()
            .map(definition -> ((com.zigythebird.bendable_cuboids.api.ICubeDefinition)(Object)definition).bakeBendableCuboid(texWidth, texHeight, (Direction)cuboidData.left(), (Integer)cuboidData.right()))
            .collect(ImmutableList.toImmutableList());
         ModelPart modelpart = new ModelPart(list, object2objectarraymap);
         modelpart.setDefaultTransform(this.rotationData);
         modelpart.setTransform(this.rotationData);
         return modelpart;
      }
   }
}
