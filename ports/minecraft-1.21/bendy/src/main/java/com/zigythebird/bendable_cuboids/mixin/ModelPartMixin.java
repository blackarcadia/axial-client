package com.zigythebird.bendable_cuboids.mixin;

import com.zigythebird.bendable_cuboids.api.BendableCube;
import com.zigythebird.bendable_cuboids.api.BendableModelPart;
import com.zigythebird.bendable_cuboids.api.SodiumHelper;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPart.Cuboid;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ModelPart.class)
public class ModelPartMixin implements BendableModelPart, SodiumHelper {
   @Shadow
   @Final
   public List<Cuboid> cuboids;
   @Shadow
   @Final
   public Map<String, ModelPart> children;

   @Nullable
   @Override
   public BendableCube bc$getCuboid(int index) {
      if (index < this.cuboids.size() && index >= 0) {
         return this.cuboids.get(index) instanceof BendableCube bendableCube ? bendableCube : null;
      } else {
         return null;
      }
   }

   @Override
   public void bc$useSodiumRendering(boolean use) {
      for (Cuboid cube : this.cuboids) {
         if (cube instanceof SodiumHelper helper) {
            helper.bc$useSodiumRendering(use);
         }
      }

      for (ModelPart child : this.children.values()) {
         ((SodiumHelper)child).bc$useSodiumRendering(use);
      }
   }
}
