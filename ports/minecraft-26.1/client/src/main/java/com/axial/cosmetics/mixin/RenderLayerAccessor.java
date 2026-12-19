package com.axial.cosmetics.mixin;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RenderType.class)
public interface RenderLayerAccessor {
    @Accessor("state")
    RenderSetup axial$getRenderSetup();

    @Invoker("create")
    static RenderType axial$create(String name, RenderSetup setup) {
        throw new AssertionError();
    }
}
