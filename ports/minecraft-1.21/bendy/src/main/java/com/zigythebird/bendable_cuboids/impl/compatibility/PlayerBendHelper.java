package com.zigythebird.bendable_cuboids.impl.compatibility;

import com.zigythebird.bendable_cuboids.api.BendableCube;
import com.zigythebird.bendable_cuboids.impl.BendUtil;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.MatrixStack;

public class PlayerBendHelper {
   public static void resetBend(ModelPart modelPart) {
      bend(modelPart, 0.0F);
   }

   public static void bend(ModelPart modelPart, float rotation) {
      BendableCube cube = ((com.zigythebird.bendable_cuboids.api.BendableModelPart) modelPart).bc$getCuboid(0);
      if (cube != null) {
         cube.applyBend(rotation);
      }
   }

   public static void applyTorsoBendToMatrix(MatrixStack poseStack, float bend) {
      BendUtil.applyBendToMatrix(poseStack, 0.0F, 0.375F, 0.0F, bend);
   }
}
