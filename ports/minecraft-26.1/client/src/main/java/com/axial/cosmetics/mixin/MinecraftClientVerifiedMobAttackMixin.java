package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.VerifiedMobAttack;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftClientVerifiedMobAttackMixin {
    @Inject(method = "startAttack", at = @At("TAIL"))
    private void axial_cosmetics$startVerifiedMobAttack(CallbackInfoReturnable<Boolean> cir) {
        VerifiedMobAttack.recordManualAttack((Minecraft) (Object) this, cir.getReturnValue());
    }
}
