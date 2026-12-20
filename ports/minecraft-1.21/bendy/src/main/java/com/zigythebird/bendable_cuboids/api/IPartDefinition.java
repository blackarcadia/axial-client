package com.zigythebird.bendable_cuboids.api;

import it.unimi.dsi.fastutil.Pair;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.math.Direction;

public interface IPartDefinition {
   ModelPart bakeBendablePart(int var1, int var2, Map<String, Pair<Direction, Integer>> var3, Set<String> var4, String var5);
}
