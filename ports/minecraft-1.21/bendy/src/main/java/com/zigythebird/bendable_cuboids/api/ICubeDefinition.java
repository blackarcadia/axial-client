package com.zigythebird.bendable_cuboids.api;

import com.zigythebird.bendable_cuboids.impl.BendableCuboid;
import net.minecraft.util.math.Direction;

public interface ICubeDefinition {
   BendableCuboid bakeBendableCuboid(int var1, int var2, Direction var3, int var4);
}
