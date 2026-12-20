package com.axial.compat;

import java.util.*;
import net.minecraft.nbt.*;

/** Accessors for the 1.21 NBT API, which returns values rather than Optional. */
public final class Nbt {
    private Nbt() {}
    public static Set<Map.Entry<String,NbtElement>> entries(NbtCompound compound) {
        var entries=new LinkedHashSet<Map.Entry<String,NbtElement>>();
        for(String key:compound.getKeys()) entries.add(new AbstractMap.SimpleImmutableEntry<>(key,compound.get(key)));
        return entries;
    }
}
