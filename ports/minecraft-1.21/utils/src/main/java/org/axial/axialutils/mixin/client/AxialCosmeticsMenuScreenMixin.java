package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(targets = "com/axial/cosmetics/client/CosmeticMenuScreen")
abstract class AxialCosmeticsMenuScreenMixin {
   @Inject(method = "applyBlur", at = @At("HEAD"), cancellable = true)
   private void axialutils$skipDoubleBlurBackground(DrawContext context, CallbackInfo ci) {
      ci.cancel();
   }
}
