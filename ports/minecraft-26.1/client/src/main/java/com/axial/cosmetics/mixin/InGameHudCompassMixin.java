package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CompassHudRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InGameHudCompassMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void axial_cosmetics$renderCompass(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        CompassHudRenderer.render(context, tickCounter);
    }
}
