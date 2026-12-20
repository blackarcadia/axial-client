package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
abstract class InGameHudScoreboardMixin {
   @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
   private void axialutils$moveScoreboard(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      if (!Boolean.TRUE.equals(AxialConfigManager.get().showScoreboard)) {
         ci.cancel();
      }
   }
}
