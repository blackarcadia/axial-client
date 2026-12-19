package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.PerformanceConfig;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherEffectRenderer.class)
public abstract class PerformanceWeatherMixin {
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void axial$skipWeatherGeometry(CallbackInfo ci){if(!PerformanceConfig.weather())ci.cancel();}
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void axial$hideWeather(CallbackInfo ci){if(!PerformanceConfig.weather())ci.cancel();}
    @Inject(method="tickRainParticles",at=@At("HEAD"),cancellable=true)
    private void axial$hideRainSplashes(CallbackInfo ci){if(!PerformanceConfig.weather())ci.cancel();}
}
