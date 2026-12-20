package io.github.kosmx.emotes.arch.gui.widgets;

import com.mojang.authlib.GameProfile;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.Animation.LoopType;
import com.zigythebird.playeranimcore.easing.EasingType;
import io.github.kosmx.emotes.arch.screen.utils.UnsafeMannequin;
import io.github.kosmx.emotes.arch.screen.utils.WidgetOutliner;
import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.main.emotePlay.EmotePlayer;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.client.gui.DrawContext;


import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.Widget;
import io.github.kosmx.emotes.arch.screen.utils.UnsafeMannequin;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.screen.ScreenTexts;
import com.axial.compat.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

public class PlayerPreview extends ClickableWidget implements Widget {
   private static final Float2FloatFunction EASING_TRANSFORMER = EasingType.EASE_OUT_QUART.buildTransformer(null);
   protected final boolean renderBackround;
   protected UnsafeMannequin mannequin;
   protected float animTime = 1.0F;

   public PlayerPreview(GameProfile profile, int x, int y, int width, int height, boolean renderBackround) {
      super(x, y, width, height, ScreenTexts.EMPTY);
      this.mannequin = new UnsafeMannequin(null, profile);
      this.renderBackround = renderBackround;
      this.setAlpha(0.0F);
   }

   public boolean playAnimation(@Nullable Animation animation, LoopType loopType, boolean check) {
      return this.playAnimation(animation, loopType, check, 0.0F);
   }

   public boolean playAnimation(@Nullable Animation animation, LoopType loopType, boolean check, float tick) {
      if (check && animation != null) {
         EmotePlayer emotePlayer = ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.mannequin).emotecraft$getEmote();
         if (animation.equals(emotePlayer.getCurrentAnimationInstance())) {
            return false;
         }
      }

      ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.mannequin).emotecraft$playEmote(animation, loopType, tick, check);
      return true;
   }

   public void pause(boolean paused) {
      EmotePlayer emotePlayer = ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.mannequin).emotecraft$getEmote();
      if (paused) {
         emotePlayer.pause();
      } else {
         emotePlayer.unpause();
      }
   }

   protected void renderWidget(DrawContext guiGraphics, int mouseX, int mouseY, float partialTick) {
      guiGraphics.getMatrices().push();
      if (this.renderBackround) {
         float alpha = MathHelper.lerp(this.alpha, 0.0F, 0.5F);
         guiGraphics.fill(this.getX() + 1, this.getY() + 1, this.getRight() - 1, this.getBottom() - 1, ColorHelper.fromFloats(alpha, 0.0F, 0.0F, 0.0F));
         WidgetOutliner.renderOutline(guiGraphics, this, ColorHelper.getWhite(alpha));
      }

      guiGraphics.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom());

      try {
         int scale = this.getHeight() / (this.renderBackround ? 3 : 2);
         InventoryScreen.drawEntity(
            guiGraphics,
            this.getX(),
            this.getY(),
            this.getRight(),
            this.getBottom(),
            MathHelper.lerp(this.alpha, 0, scale),
            0.0625F,
            mouseX,
            mouseY,
            this.mannequin
         );
      } catch (Throwable var6) {
         CommonData.LOGGER.warn("Failed to render entity preview!", var6);
      }

      guiGraphics.disableScissor();
      guiGraphics.getMatrices().pop();
      if (this.animTime > 0.0F) {
         this.setAlpha(1.0F - EASING_TRANSFORMER.get(this.animTime));
      }

      if (this.isHovered()) {

      }
   }

   protected void appendClickableNarrations(NarrationMessageBuilder narrationElementOutput) {
      this.appendDefaultNarrations(narrationElementOutput);
   }

   public void tick() {
      if (this.visible && this.mannequin != null && ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.mannequin).isPlayingEmote()) {
         this.animTime = 0.0F;
         this.setAlpha(1.0F);

         try {
            this.mannequin.tick();
         } catch (Throwable var2) {
            CommonData.LOGGER.warn("Failed to tick entity preview!", var2);
         }
      } else {
         this.animTime = Math.min(1.0F, this.animTime + 0.1F);
      }
   }

   public UnsafeMannequin getMannequin() {
      return this.mannequin;
   }

   public void playDownSound(SoundManager handler) {
   }
}
