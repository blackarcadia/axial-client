package com.axial.cosmetics.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;

@Mixin(ItemCooldowns.class)
public interface ItemCooldownManagerAccessor {
    @Accessor("cooldowns") Map<Identifier,?> axial$entries();
    @Accessor("tickCount") int axial$tick();
}
