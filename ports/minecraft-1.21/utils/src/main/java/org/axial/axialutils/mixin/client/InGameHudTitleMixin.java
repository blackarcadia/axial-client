package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
abstract class InGameHudTitleMixin {
   @Shadow
   private int titleRemainTicks;
   @Shadow
   private Text title;
   @Shadow
   private Text subtitle;
   @Shadow
   private int titleFadeInTicks;
   @Shadow
   private int titleStayTicks;
   @Shadow
   private int titleFadeOutTicks;

   @Shadow
   public abstract TextRenderer getTextRenderer();

   @Inject(method = "renderTitleAndSubtitle", at = @At("HEAD"), cancellable = true)
   private void axialutils$renderTitleOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      if (AxialConfigManager.get().titleOverlayEnabled && this.title != null && this.titleRemainTicks > 0) {
         TextRenderer textRenderer = this.getTextRenderer();
         float tickProgress = this.titleRemainTicks - tickCounter.getTickDelta(false);
         int alpha = 255;
         if (this.titleFadeInTicks > 0 && this.titleRemainTicks > this.titleFadeOutTicks + this.titleStayTicks) {
            float fadeInProgress = this.titleFadeInTicks + this.titleStayTicks + this.titleFadeOutTicks - tickProgress;
            alpha = (int)(fadeInProgress * 255.0F / this.titleFadeInTicks);
         }

         if (this.titleFadeOutTicks > 0 && this.titleRemainTicks <= this.titleFadeOutTicks) {
            alpha = (int)(tickProgress * 255.0F / this.titleFadeOutTicks);
         }

         alpha = MathHelper.clamp(alpha, 0, 255);
         if (alpha <= 0) {
            ci.cancel();
         } else {
            float scaleMultiplier = Math.max(0.5F, AxialConfigManager.get().titleOverlayScale);
            float titleScale = 4.0F * scaleMultiplier;
            float subtitleScale = 2.0F * scaleMultiplier;
            int color = ((alpha << 24) | 0xFFFFFF);
            int titleWidth = textRenderer.getWidth(this.title);
            int subtitleWidth = this.subtitle == null ? 0 : textRenderer.getWidth(this.subtitle);
            int centerX = context.getScaledWindowWidth() / 2;
            int anchorX = AxialConfigManager.get().titleOverlayCentered ? centerX : 8;
            int anchorY = context.getScaledWindowHeight() / 2;

            context.getMatrices().push();
            context.getMatrices().translate(anchorX, anchorY,0);
            context.getMatrices().push();
            context.getMatrices().scale(titleScale, titleScale,1);
            context.drawTextWithBackground(
               textRenderer, this.title, AxialConfigManager.get().titleOverlayCentered ? -titleWidth / 2 : 0, -10, titleWidth, color
            );
            context.getMatrices().pop();
            if (this.subtitle != null) {
               context.getMatrices().push();
               context.getMatrices().scale(subtitleScale, subtitleScale,1);
               context.drawTextWithBackground(
                  textRenderer, this.subtitle, AxialConfigManager.get().titleOverlayCentered ? -subtitleWidth / 2 : 0, 5, subtitleWidth, color
               );
               context.getMatrices().pop();
            }

            context.getMatrices().pop();
            ci.cancel();
         }
      } else {
         ci.cancel();
      }
   }
}
