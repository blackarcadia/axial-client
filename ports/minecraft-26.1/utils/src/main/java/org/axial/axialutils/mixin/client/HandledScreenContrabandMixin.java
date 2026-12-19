package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.axial.axialutils.client.ContrabandHighlightState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
abstract class HandledScreenContrabandMixin {
   private static final int ITEM_SIZE = 16;

   @Inject(method = "extractFloatingItem", at = @At("RETURN"))
   private void axialutils$renderContrabandGlint(GuiGraphicsExtractor context, ItemStack stack, int x, int y, String amountText, CallbackInfo ci) {
      int overlayColor = ContrabandHighlightState.getContrabandOverlayColor(stack);
      if (overlayColor != 0) {
         context.fill(x, y, x + 16, y + 16, overlayColor);
      }
   }
}
