package com.axial.cosmetics.client;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/** Emissive and unlit on both faces; alpha blending still preserves the lifetime fade. */
public final class AuraRenderLayers {
    static final RenderPipeline PIPELINE=RenderPipelines.register(RenderPipeline.builder(RenderPipelines.ENTITY_EMISSIVE_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("axial_cosmetics","pipeline/aura_unlit"))
            .withShaderDefine("NO_CARDINAL_LIGHTING").withShaderDefine("NO_OVERLAY")
            .withColorTargetState(new com.mojang.blaze3d.pipeline.ColorTargetState(BlendFunction.TRANSLUCENT)).withCull(false).withDepthStencilState(new com.mojang.blaze3d.pipeline.DepthStencilState(com.mojang.blaze3d.pipeline.DepthStencilState.DEFAULT.depthTest(),false)).build());
    private static RenderType layer;
    private AuraRenderLayers() {}
    public static void initialize() {} // Register before shader reload, alongside the other client pipelines.
    static RenderType layer(){
        if(layer==null)layer=RenderType.create("axial_aura_unlit",RenderSetup.builder(PIPELINE)
                .withTexture("Sampler0",Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/auras/white.png"))
                .sortOnUpload().bufferSize(1536).createRenderSetup());
        return layer;
    }
}
