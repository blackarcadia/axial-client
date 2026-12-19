package com.axial.cosmetics.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialHudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenInformationHudPreviewMixin {
    @Redirect(
            method = "extractRenderState",
            at = @At(value = "INVOKE", target =
                    "Lorg/axial/axialutils/client/AxialHudRenderer;renderPreview(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/Minecraft;II)V",
                    remap = false),
            remap = false
    )
    private static void axial_cosmetics$renderInformationHudPreviewWhenEnabled(
            GuiGraphicsExtractor context, Minecraft client, int x, int y) {
        if (AxialConfigManager.get().hudEnabled) {
            AxialHudRenderer.renderPreview(context, client, x, y);
        }
    }
}
