package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.axial.axialutils.client.ContrabandHighlightState;
import org.axial.axialutils.client.InvasionZoneTracker;
import org.axial.axialutils.client.MiningHudDataTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
abstract class InGameHudMixin {
   @Inject(method = "setOverlayMessage", at = @At("TAIL"))
   private void axialutils$captureOverlayMessage(Text message, boolean tinted, CallbackInfo ci) {
      MiningHudDataTracker.onOverlayMessage(message);
      InvasionZoneTracker.onOverlayMessage(message == null ? null : message.getString());
   }

   @Inject(method = "renderHotbarItem", at = @At("RETURN"))
   private void axialutils$renderContrabandHotbarItem(
      DrawContext context, int x, int y, RenderTickCounter tickCounter, PlayerEntity player, ItemStack stack, int seed, CallbackInfo ci
   ) {
      int overlayColor = ContrabandHighlightState.getContrabandOverlayColor(stack);
      if (overlayColor != 0) {
         context.fill(x, y, x + 16, y + 16, overlayColor);
      }
   }
}
