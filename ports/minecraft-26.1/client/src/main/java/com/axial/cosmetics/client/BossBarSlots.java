package com.axial.cosmetics.client;

import java.util.*;

/** Keep surviving bars in their slot even when a preceding bar is removed or renamed. */
final class BossBarSlots {
    private final Map<UUID,Integer> slots=new HashMap<>();
    Map<UUID,Integer> sync(Collection<UUID> active){
        slots.keySet().retainAll(active);var used=new HashSet<>(slots.values());
        for(var id:active)if(!slots.containsKey(id)){
            int slot=0;while(used.contains(slot))slot++;
            slots.put(id,slot);used.add(slot);
        }
        return Map.copyOf(slots);
    }
}
