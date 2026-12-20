package com.zigythebird.bendable_cuboids.mixin;

import com.zigythebird.bendable_cuboids.api.ICubeDefinition;
import com.zigythebird.bendable_cuboids.impl.BendableCuboid;
import java.util.Set;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelCuboidData;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.util.math.Direction;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ModelCuboidData.class)
public class CubeDefinitionMixin implements ICubeDefinition {
   @Shadow
   @Final
   private Vector2f textureUV;
   @Shadow
   @Final
   private Vector3f offset;
   @Shadow
   @Final
   private Vector3f dimensions;
   @Shadow
   @Final
   private Dilation extraSize;
   @Shadow
   @Final
   private boolean mirror;
   @Shadow
   @Final
   private Vector2f textureScale;
   @Shadow
   @Final
   private Set<Direction> directions;

   @Override
   public BendableCuboid bakeBendableCuboid(int texWidth, int texHeight, Direction direction, int pivot) {
      return new BendableCuboid(
         (int)this.textureUV.getX(),
         (int)this.textureUV.getY(),
         this.offset.x(),
         this.offset.y(),
         this.offset.z(),
         this.dimensions.x(),
         this.dimensions.y(),
         this.dimensions.z(),
         this.extraSize.radiusX,
         this.extraSize.radiusY,
         this.extraSize.radiusZ,
         this.mirror,
         texWidth * this.textureScale.getX(),
         texHeight * this.textureScale.getY(),
         this.directions,
         direction,
         pivot
      );
   }
}
