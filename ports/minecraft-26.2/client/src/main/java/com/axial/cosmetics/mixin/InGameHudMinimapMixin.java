package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.MinimapRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.axial.cosmetics.client.IslandXpPopup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class InGameHudMinimapMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void axial_cosmetics$renderMinimap(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        com.axial.cosmetics.client.HitVignette.render(context);
        MinimapRenderer.render(context, tickCounter);
        IslandXpPopup.render(context);
        com.axial.cosmetics.client.FpsHud.render(context);
    }
}
