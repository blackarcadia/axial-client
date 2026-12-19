package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.client.DeltaTracker;
import net.minecraft.util.ARGB;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Gui.class)
abstract class InGameHudTitleMixin {
   @Shadow
   private int titleTime;
   @Shadow
   private Component title;
   @Shadow
   private Component subtitle;
   @Shadow
   private int titleFadeInTime;
   @Shadow
   private int titleStayTime;
   @Shadow
   private int titleFadeOutTime;

   @Shadow
   public abstract Font getFont();

   @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
   private void axialutils$renderTitleOverlay(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
      if (AxialConfigManager.get().titleOverlayEnabled && this.title != null && this.titleTime > 0) {
         Font textRenderer = this.getFont();
         float tickProgress = this.titleTime - tickCounter.getGameTimeDeltaPartialTick(false);
         int alpha = 255;
         if (this.titleFadeInTime > 0 && this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
            float fadeInProgress = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime - tickProgress;
            alpha = (int)(fadeInProgress * 255.0F / this.titleFadeInTime);
         }

         if (this.titleFadeOutTime > 0 && this.titleTime <= this.titleFadeOutTime) {
            alpha = (int)(tickProgress * 255.0F / this.titleFadeOutTime);
         }

         alpha = Mth.clamp(alpha, 0, 255);
         if (alpha <= 0) {
            ci.cancel();
         } else {
            float scaleMultiplier = Math.max(0.5F, AxialConfigManager.get().titleOverlayScale);
            float titleScale = 4.0F * scaleMultiplier;
            float subtitleScale = 2.0F * scaleMultiplier;
            int color = ARGB.white(alpha);
            int titleWidth = textRenderer.width(this.title);
            int subtitleWidth = this.subtitle == null ? 0 : textRenderer.width(this.subtitle);
            int centerX = context.guiWidth() / 2;
            int anchorX = AxialConfigManager.get().titleOverlayCentered ? centerX : 8;
            int anchorY = context.guiHeight() / 2;
            context.nextStratum();
            context.pose().pushMatrix();
            context.pose().translate(anchorX, anchorY);
            context.pose().pushMatrix();
            context.pose().scale(titleScale, titleScale);
            context.textWithBackdrop(textRenderer, this.title, AxialConfigManager.get().titleOverlayCentered ? -titleWidth / 2 : 0, -10, titleWidth, color);
            context.pose().popMatrix();
            if (this.subtitle != null) {
               context.pose().pushMatrix();
               context.pose().scale(subtitleScale, subtitleScale);
               context.textWithBackdrop(
                  textRenderer, this.subtitle, AxialConfigManager.get().titleOverlayCentered ? -subtitleWidth / 2 : 0, 5, subtitleWidth, color
               );
               context.pose().popMatrix();
            }

            context.pose().popMatrix();
            ci.cancel();
         }
      } else {
         ci.cancel();
      }
   }
}
