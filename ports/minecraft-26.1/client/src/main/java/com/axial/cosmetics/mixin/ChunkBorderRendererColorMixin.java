package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ChromaColor;

import com.axial.cosmetics.client.ChunkBordersConfig;
import net.minecraft.client.renderer.debug.ChunkBorderRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Replaces vanilla's three fixed chunk-border line colours with the selected colour. */
@Mixin(ChunkBorderRenderer.class)
public abstract class ChunkBorderRendererColorMixin {
    @Redirect(method = "emitGizmos", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/debug/ChunkBorderRenderer;CELL_BORDER:I"))
    private int axial_cosmetics$colorCellBorders() {
        return ChromaColor.resolve(ChunkBordersConfig.color());
    }

    @Redirect(method = "emitGizmos", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/debug/ChunkBorderRenderer;YELLOW:I"))
    private int axial_cosmetics$colorThinLines() {
        return ChromaColor.resolve(ChunkBordersConfig.color());
    }

    @Redirect(method = "emitGizmos", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/debug/ChunkBorderRenderer;MAJOR_LINES:I"))
    private int axial_cosmetics$colorMajorLines() {
        return ChromaColor.resolve(ChunkBordersConfig.color());
    }
}
