package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.PotionsHudRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.axial.cosmetics.client.PotionsHudConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InGameHudPotionsHudMixin {
    @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$hideVanillaPotionIcons(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (PotionsHudConfig.isEnabled()) ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void axial_cosmetics$renderPotionsHud(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        PotionsHudRenderer.render(context);
    }
}
