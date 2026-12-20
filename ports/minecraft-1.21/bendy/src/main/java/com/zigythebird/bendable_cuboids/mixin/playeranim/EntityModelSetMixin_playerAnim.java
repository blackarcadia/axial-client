package com.zigythebird.bendable_cuboids.mixin.playeranim;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.Pair;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityModelLoader.class)
public class EntityModelSetMixin_playerAnim {
   @WrapOperation(
      method = "getModelPart",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/TexturedModelData;createModel()Lnet/minecraft/client/model/ModelPart;")
   )
   private ModelPart bakeLayerWithBendsForPlayer(
      TexturedModelData instance,
      Operation<ModelPart> original,
      @Local TexturedModelData layerDefinition,
      @Local(argsOnly = true) EntityModelLayer modelLayerLocation
   ) {
      if (!"minecraft".equals(modelLayerLocation.getId().getNamespace())
         || !"player".equals(modelLayerLocation.getId().getPath()) && !"player_slim".equals(modelLayerLocation.getId().getPath())) {
         return (ModelPart)original.call(new Object[]{instance});
      } else {
         Map<String, Pair<Direction, Integer>> cuboidDataMap = new HashMap<>();
         cuboidDataMap.put("cloak", Pair.of(Direction.UP, 6));
         cuboidDataMap.put("body", Pair.of(Direction.DOWN, -1));
         cuboidDataMap.put("jacket", Pair.of(Direction.DOWN, -1));
         return ((com.zigythebird.bendable_cuboids.api.ILayerDefinition)layerDefinition).bakeRootWithBends(cuboidDataMap, Collections.singleton("head"));
      }
   }
}
