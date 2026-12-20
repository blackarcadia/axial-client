package com.axial.cosmetics.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftClientDebugHudEntryListAccessor {
    @Accessor("debugEntries")
    DebugScreenEntryList axial_cosmetics$getDebugHudEntryList();
}
