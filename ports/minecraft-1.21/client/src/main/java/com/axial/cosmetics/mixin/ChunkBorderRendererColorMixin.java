package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ChromaColor;

import com.axial.cosmetics.client.ChunkBordersConfig;
import net.minecraft.client.render.debug.ChunkBorderDebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Replaces vanilla's three fixed chunk-border line colours with the selected colour. */
@Mixin(ChunkBorderDebugRenderer.class)
public abstract class ChunkBorderRendererColorMixin {
    @Redirect(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/debug/ChunkBorderDebugRenderer;DARK_CYAN:I"))
    private int axial$ChunkBorderRendererColorMixin$colorCellBorders() {
        return ChromaColor.resolve(ChunkBordersConfig.color());
    }

    @Redirect(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/debug/ChunkBorderDebugRenderer;YELLOW:I"))
    private int axial$ChunkBorderRendererColorMixin$colorThinLines() {
        return ChromaColor.resolve(ChunkBordersConfig.color());
    }

    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="render", at=@At(value="INVOKE",target="Lnet/minecraft/client/render/VertexConsumer;color(FFFF)Lnet/minecraft/client/render/VertexConsumer;"))
    private net.minecraft.client.render.VertexConsumer axial$colorLines(net.minecraft.client.render.VertexConsumer vertices,float r,float g,float b,float alpha,com.llamalad7.mixinextras.injector.wrapoperation.Operation<net.minecraft.client.render.VertexConsumer> original) {
        int color=ChromaColor.resolve(ChunkBordersConfig.color());
        return original.call(vertices,((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,alpha);
    }
}
