package com.axial.cosmetics.mixin;

import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RenderLayer.class)
public interface RenderLayerAccessor {
    @Invoker("of") static RenderLayer.MultiPhase axial$create(String name,VertexFormat format,VertexFormat.DrawMode mode,int size,boolean crumbling,boolean translucent,RenderLayer.MultiPhaseParameters phases){throw new AssertionError();}
}
