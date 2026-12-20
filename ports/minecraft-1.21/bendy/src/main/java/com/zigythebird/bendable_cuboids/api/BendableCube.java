package com.zigythebird.bendable_cuboids.api;

import com.zigythebird.bendable_cuboids.impl.Plane;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.AxisDirection;
import org.jetbrains.annotations.Nullable;

public interface BendableCube extends Bendable {
   void applyBend(float var1);

   default void applyBendDegrees(float bendValue) {
      this.applyBend(bendValue * (float) (Math.PI / 180.0));
   }

   @Nullable
   Direction getBendDirection();

   int getBendPivot();

   float getBendX();

   float getBendY();

   float getBendZ();

   float getExtentZ();

   Plane getBasePlane();

   Plane getOtherPlane();

   float bendHeight();

   default boolean isBendInverted() {
      Direction direction = this.getBendDirection();
      return direction == null ? false : direction.getDirection() == AxisDirection.POSITIVE;
   }

   default void bc$copyState(BendableCube other) {
      if (this.getBendDirection() != null) {
         this.applyBend(other.getBend());
      }
   }
}
