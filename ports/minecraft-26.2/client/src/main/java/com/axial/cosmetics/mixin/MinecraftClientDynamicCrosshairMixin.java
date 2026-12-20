package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CrosshairConfigManager;
import com.axial.cosmetics.client.CrosshairDynamicState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftClientDynamicCrosshairMixin {
    @Inject(method = "startAttack", at = @At("HEAD"))
    private void axial_cosmetics$triggerDynamicCrosshairOnAttack(CallbackInfoReturnable<Boolean> cir) {
        axial_cosmetics$triggerDynamicCrosshair();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void axial_cosmetics$triggerDynamicCrosshairOnUse(CallbackInfo ci) {
        axial_cosmetics$triggerDynamicCrosshair();
    }

    private void axial_cosmetics$triggerDynamicCrosshair() {
        Minecraft client = (Minecraft) (Object) this;
        if (client.player == null || client.gui.screen() != null) {
            return;
        }

        if (CrosshairConfigManager.get().enabled && CrosshairConfigManager.get().dynamicEnabled) {
            CrosshairDynamicState.triggerPulse();
        }
    }
}
