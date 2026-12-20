package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import org.axial.axialutils.client.AxialUtilsClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(Frustum.class)
abstract class FrustumMixin {
   @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
   private void axialutils$hideBoxesOutsideWorldBorder(Box box, CallbackInfoReturnable<Boolean> cir) {
      if (!AxialUtilsClient.shouldRenderInsideAxialBorder(MinecraftClient.getInstance(), box)) {
         cir.setReturnValue(false);
      }
   }
}
