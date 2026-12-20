package com.zigythebird.bendable_cuboids.api;

import it.unimi.dsi.fastutil.Pair;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.math.Direction;

public interface ILayerDefinition {
   ModelPart bakeRootWithBends(Map<String, Pair<Direction, Integer>> var1, Set<String> var2);
}
