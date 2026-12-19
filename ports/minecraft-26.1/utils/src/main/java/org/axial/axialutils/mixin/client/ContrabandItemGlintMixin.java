package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.axial.axialutils.client.ContrabandHighlightState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(GuiGraphicsExtractor.class)
abstract class ContrabandItemGlintMixin {
   private static final int ITEM_SIZE = 16;

   @Inject(method = "item", at = @At("RETURN"))
   private void axialutils$renderContrabandGlint(ItemStack stack, int x, int y, CallbackInfo ci) {
      axialutils$fillContrabandOverlay((GuiGraphicsExtractor)(Object)this, stack, x, y);
   }

   @Inject(method = "item", at = @At("RETURN"))
   private void axialutils$renderContrabandGlintWithSeed(ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
      axialutils$fillContrabandOverlay((GuiGraphicsExtractor)(Object)this, stack, x, y);
   }

   @Inject(method = "fakeItem", at = @At("RETURN"))
   private void axialutils$renderContrabandGlintWithoutEntity(ItemStack stack, int x, int y, CallbackInfo ci) {
      axialutils$fillContrabandOverlay((GuiGraphicsExtractor)(Object)this, stack, x, y);
   }

   @Inject(method = "fakeItem", at = @At("RETURN"))
   private void axialutils$renderContrabandGlintWithoutEntityWithSeed(ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
      axialutils$fillContrabandOverlay((GuiGraphicsExtractor)(Object)this, stack, x, y);
   }

   private static void axialutils$fillContrabandOverlay(GuiGraphicsExtractor context, ItemStack stack, int x, int y) {
      int overlayColor = ContrabandHighlightState.getContrabandOverlayColor(stack);
      if (overlayColor != 0) {
         context.fill(x, y, x + 16, y + 16, overlayColor);
      }
   }
}
