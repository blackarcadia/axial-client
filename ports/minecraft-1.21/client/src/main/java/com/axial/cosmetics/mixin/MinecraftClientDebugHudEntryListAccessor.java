package com.axial.cosmetics.mixin;

import net.minecraft.client.render.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DebugRenderer.class)
public interface MinecraftClientDebugHudEntryListAccessor {
    @Accessor("showChunkBorder") boolean axial$getChunkBorder();
    @Accessor("showChunkBorder") void axial$setChunkBorder(boolean value);
}
