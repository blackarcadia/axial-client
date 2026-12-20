package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CrosshairConfigManager;
import com.axial.cosmetics.client.CrosshairDynamicState;
import com.axial.cosmetics.client.CrosshairRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class TitleOverlayCrosshairMixin {
    @Inject(method="extractCrosshair",at=@At("HEAD"),cancellable=true)
    private void axial_cosmetics$hideCrosshairInTitleOverlay(GuiGraphicsExtractor context,DeltaTracker tickCounter,CallbackInfo ci){
        Screen screen=Minecraft.getInstance().gui.screen();
        if(screen!=null&&"org.axial.axialutils.client.TitleOverlaySettingsScreen".equals(screen.getClass().getName()))ci.cancel();
    }
    // Replace only the crosshair sprite, preserving vanilla spectator/debug rules and attack indicators.
    @WrapOperation(method="extractCrosshair",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",ordinal=0))
    private void axial_cosmetics$renderCustomCrosshair(GuiGraphicsExtractor context,RenderPipeline pipeline,Identifier sprite,int x,int y,int w,int h,Operation<Void> original){
        var config=CrosshairConfigManager.get();
        if(!config.enabled){original.call(context,pipeline,sprite,x,y,w,h);return;}
        var window=Minecraft.getInstance().getWindow();
        CrosshairRenderer.render(context,window.getGuiScaledWidth()/2,window.getGuiScaledHeight()/2,config,config.dynamicEnabled?CrosshairDynamicState.scaleMultiplier():1);
    }
}
