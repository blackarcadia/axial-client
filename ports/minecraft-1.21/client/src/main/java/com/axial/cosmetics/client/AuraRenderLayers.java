package com.axial.cosmetics.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

/** 1.21's emissive translucent layer supplies unlit, two-sided aura geometry. */
public final class AuraRenderLayers {
    private static RenderLayer layer;
    private AuraRenderLayers() {}
    public static void initialize() {
        layer=RenderLayer.getEntityTranslucentEmissive(Identifier.of("axial_cosmetics","textures/entity/auras/white.png"),false);
    }
    static RenderLayer layer(){if(layer==null)initialize();return layer;}
}
