package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderLayer.class)
public abstract class RenderLayerEnchantGlintMixin {
    @WrapOperation(method="draw",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/BufferRenderer;drawWithGlobalProgram(Lnet/minecraft/client/render/BuiltBuffer;)V"))
    private void axial$glintColor(BuiltBuffer buffer,Operation<Void> original) {
        var layer=(RenderLayer)(Object)this;
        if(!ShadowArmorGlint.isGlint(layer)){original.call(buffer);return;}
        var saved=RenderSystem.getShaderColor().clone();
        var color=EnchantGlintConfig.resolveModulator(new Vector4f(saved[0],saved[1],saved[2],saved[3]),ShadowArmorGlint.type(layer),EnchantGlintConfig.strength(),EnchantGlintConfig.customColor(),EnchantGlintConfig.color());
        RenderSystem.setShaderColor(color.x(),color.y(),color.z(),color.w());
        try{original.call(buffer);}finally{RenderSystem.setShaderColor(saved[0],saved[1],saved[2],saved[3]);}
    }
}
