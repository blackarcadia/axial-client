package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.MinimapRenderer;
import com.axial.cosmetics.client.IslandXpPopup;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMinimapMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void axial$InGameHudMinimapMixin$renderMinimap(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        com.axial.cosmetics.client.HitVignette.render(context);
        MinimapRenderer.render(context, tickCounter);
        IslandXpPopup.render(context);
        com.axial.cosmetics.client.FpsHud.render(context);
    }
}
