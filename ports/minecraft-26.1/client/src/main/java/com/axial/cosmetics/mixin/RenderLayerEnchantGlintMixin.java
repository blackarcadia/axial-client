package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.EnchantGlintConfig;
import com.axial.cosmetics.client.ShadowArmorGlint;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(RenderType.class)
public abstract class RenderLayerEnchantGlintMixin {
    @ModifyArg(method = "draw", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"), index = 1)
    private Vector4fc axial_cosmetics$glintModulator(Vector4fc original) {
        if (((RenderType) (Object) this).pipeline() != RenderPipelines.GLINT) return original;
        ShadowArmorGlint.GlintType specialType = ShadowArmorGlint.type((RenderType) (Object) this);
        return EnchantGlintConfig.resolveModulator(original, specialType, EnchantGlintConfig.strength(),
                EnchantGlintConfig.customColor(), EnchantGlintConfig.color());
    }
}
