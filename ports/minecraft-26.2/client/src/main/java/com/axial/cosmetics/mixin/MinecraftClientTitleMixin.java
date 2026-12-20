package com.axial.cosmetics.mixin;

import com.axial.client.AxialVersion;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftClientTitleMixin {

    @Inject(method = "createTitle", at = @At("RETURN"), cancellable = true)
    private void axial_cosmetics$replaceWindowTitle(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(AxialVersion.getTitle());
    }
}
