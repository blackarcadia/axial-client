package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;

import org.axial.axialutils.client.CpsTracker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Mouse.class)
abstract class MouseMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(method = "onMouseButton", at = @At("TAIL"))
   private void axialutils$trackClicks(long window, int button, int action, int modifiers, CallbackInfo ci) {
      if (action == 1 && button == 0 && this.client != null && this.client.currentScreen == null && this.client.player != null) {
         CpsTracker.recordClick();
      }
   }
}
