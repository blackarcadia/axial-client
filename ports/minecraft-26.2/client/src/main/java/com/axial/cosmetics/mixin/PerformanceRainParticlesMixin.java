package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.PerformanceConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class PerformanceRainParticlesMixin {
    @Inject(method="tickWeatherEffects",at=@At("HEAD"),cancellable=true)
    private void axial$hideRainSplashes(CallbackInfo ci) {if(!PerformanceConfig.weather())ci.cancel();}
}
