package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.EnchantGlintConfig;
import com.axial.cosmetics.client.ShadowArmorGlint;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import org.joml.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderType.class)
public abstract class RenderLayerEnchantGlintMixin {
    @Redirect(method="writeDynamicTransforms",at=@At(value="INVOKE",target=
            "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
    private GpuBufferSlice axial$glintModulator(DynamicUniforms uniforms,Matrix4f modelView,Matrix4f texture) {
        var layer=(RenderType)(Object)this;
        if(layer.pipeline()!=RenderPipelines.GLINT)return uniforms.writeTransform(modelView,texture);
        var color=EnchantGlintConfig.resolveModulator(new Vector4f(1),ShadowArmorGlint.type(layer),
                EnchantGlintConfig.strength(),EnchantGlintConfig.customColor(),EnchantGlintConfig.color());
        return uniforms.writeTransform(modelView,new Vector4f(color),new Vector3f(),texture);
    }
}
