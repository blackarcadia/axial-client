package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.PerformanceConfig;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class PerformanceWeatherMixin {
    @Inject(method="renderWeather",at=@At("HEAD"),cancellable=true)
    private void axial$hideWeather(CallbackInfo ci){if(!PerformanceConfig.weather())ci.cancel();}
    @Inject(method="tickRainSplashing",at=@At("HEAD"),cancellable=true)
    private void axial$hideRainSplashes(CallbackInfo ci){if(!PerformanceConfig.weather())ci.cancel();}
}
