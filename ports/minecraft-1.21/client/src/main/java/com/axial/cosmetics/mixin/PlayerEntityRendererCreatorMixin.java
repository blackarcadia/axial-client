package com.axial.cosmetics.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Capes are supplied at the texture lookup used by 1.21's native cape renderer. */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class PlayerEntityRendererCreatorMixin {
    @Inject(method="getSkinTextures",at=@At("RETURN"),cancellable=true)
    private void axial$selectedCape(CallbackInfoReturnable<SkinTextures> cir) {
        var player=(AbstractClientPlayerEntity)(Object)this;
        com.axial.cosmetics.client.CosmeticReplay.beforeRender();
        cir.setReturnValue(com.axial.cosmetics.client.WardrobePreferences.applyCape(player.getUuid(),cir.getReturnValue(),player.age));
    }
}
