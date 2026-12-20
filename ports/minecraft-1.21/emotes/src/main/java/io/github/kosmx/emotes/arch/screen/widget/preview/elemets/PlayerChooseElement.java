package io.github.kosmx.emotes.arch.screen.widget.preview.elemets;

import com.mojang.authlib.GameProfile;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.ExtraAnimationData;
import com.zigythebird.playeranimcore.animation.Animation.LoopType;
import com.zigythebird.playeranimcore.easing.EasingType;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.gui.widgets.PlayerPreview;
import io.github.kosmx.emotes.arch.screen.utils.EmotecraftTexture;
import io.github.kosmx.emotes.arch.screen.utils.WidgetOutliner;
import io.github.kosmx.emotes.arch.screen.widget.AbstractFastChooseWidget;
import io.github.kosmx.emotes.arch.screen.widget.IChooseElement;
import io.github.kosmx.emotes.arch.screen.widget.preview.PreviewFastChooseWidget;
import io.github.kosmx.emotes.main.EmoteHolder;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.time.Duration;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;

import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;

import net.minecraft.client.gui.tooltip.Tooltip;
import com.axial.compat.MouseInput;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.util.Identifier;
import com.axial.compat.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector2f;

public abstract class PlayerChooseElement extends PlayerPreview implements IChooseElement {
   private static final Float2FloatFunction EASING_TRANSFORMER = EasingType.EASE_IN_CIRC.buildTransformer(null);
   protected final AbstractFastChooseWidget parent;
   protected final int id;
   private boolean isAnimFinishing;

   public PlayerChooseElement(AbstractFastChooseWidget parent, GameProfile profile, int id) {
      super(profile, 0, 0, 0, 0, false);
      ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.mannequin).emotecraft$getEmote().muteNbs = true;
      this.parent = parent;
      this.id = id;
      this.tick();
   }

   protected abstract void updateRectangle(float var1);

   protected abstract void getDirectionVector(Vector2f var1);

   @Override
   public void renderWidget(DrawContext guiGraphics, int mouseX, int mouseY, float partialTick) {
      boolean doHoverPart = this.parent.controller.doHoverPart(this);
      float progress = this.parent instanceof PreviewFastChooseWidget widget ? widget.getAnimTime() : 0.0F;
      float easedProgress = 1.0F - EASING_TRANSFORMER.get(progress);
      this.isAnimFinishing = easedProgress > 0.9F;
      this.updateRectangle(easedProgress);
      this.renderBackground(guiGraphics);
      if (this.isSelected() && doHoverPart) {
         this.renderHover(guiGraphics);
      }

      EmoteHolder emoteHolder = this.getEmote();
      if (this.parent.controller.supportsKeyboardNavigation() && emoteHolder != null) {
         this.renderTileId(guiGraphics, easedProgress);
      }

      if (emoteHolder != null && PlatformTools.getConfig().showIconsIfPossible.get() && emoteHolder.getIconIdentifier() != null) {
         com.axial.compat.GuiTextures.draw(guiGraphics,

            emoteHolder.getIconIdentifier(),
            this.getX(),
            this.getY(),
            0.0F,
            0.0F,
            this.getWidth(),
            this.getHeight(),
            256,
            256,
            256,
            256
         );
      } else if (emoteHolder != null || !PlatformTools.getConfig().showIconsIfPossible.get()) {
         super.renderWidget(guiGraphics, this.getX() + this.getWidth() / 2, this.getY() + this.getHeight() / 2, partialTick);
      }

      if (this.isSelected() && emoteHolder != null) {
         this.setTooltip(Tooltip.of(emoteHolder.name));
         this.setTooltipDelay(Duration.ZERO);
      } else {
         this.setTooltip(null);
      }

      if (this.isHovered()) {

      }
   }

   protected void renderBackground(DrawContext guiGraphics) {
      Identifier texture = EmotecraftTexture.MENU_LIST_BACKGROUND.identifier(MinecraftClient.getInstance().world != null);
      com.axial.compat.GuiTextures.draw(guiGraphics,

         texture,
         this.getX() + 1,
         this.getY() + 1,
         this.getRight(),
         this.getBottom(),
         this.getWidth() - 2,
         this.getHeight() - 2,
         32,
         32
      );
      WidgetOutliner.renderOutline(guiGraphics, this, -1);
   }

   protected void renderHover(DrawContext guiGraphics) {
      guiGraphics.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), ColorHelper.getArgb(128, 66, 66, 66));
   }

   protected void renderTileId(DrawContext gg, float easedProgress) {
      Vector2f dir = new Vector2f();
      this.getDirectionVector(dir);
      if (dir.x != 0.0F || dir.y != 0.0F) {
         float inv = MathHelper.inverseSqrt(dir.x * dir.x + dir.y * dir.y);
         float nx = dir.x * inv;
         float ny = dir.y * inv;
         float cx0 = this.getX() + this.getWidth() * 0.5F;
         float cy0 = this.getY() + this.getHeight() * 0.5F;
         float cx1 = this.parent.getX() + this.parent.getWidth() * 0.5F;
         float cy1 = this.parent.getY() + this.parent.getHeight() * 0.5F;
         float t = 1.0F - easedProgress;
         float cx = MathHelper.lerp(t, cx0, cx1);
         float cy = MathHelper.lerp(t, cy0, cy1);
         float halfW = this.getWidth() * 0.5F;
         float halfH = this.getHeight() * 0.5F;
         float edge = Math.min(halfW / Math.abs(nx), halfH / Math.abs(ny));
         float offset = edge + 14.0F + Math.min(this.getWidth(), this.getHeight()) * 0.25F * t;
         float px = cx + nx * offset;
         float py = cy + ny * offset;
         TextRenderer font = MinecraftClient.getInstance().textRenderer;
         String s = Integer.toString(this.id + 1);
         gg.drawTextWithShadow(font, s, Math.round(px - font.getWidth(s) / 2.0F), Math.round(py - 9.0F / 2.0F), -1);
      }
   }

   @Override
   public void removed() {
      ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.mannequin).stopEmote();
   }

   @Override
   public boolean hasEmote() {
      return PlatformTools.getConfig().fastMenuEmotes[this.parent.getCurrentPage()][this.id] != null;
   }

   @Override
   public EmoteHolder getEmote() {
      UUID uuid = PlatformTools.getConfig().fastMenuEmotes[this.parent.getCurrentPage()][this.id];
      if (uuid != null) {
         EmoteHolder emote = EmoteHolder.list.get(uuid);
         if (emote == null && this.parent.controller.doesShowInvalid()) {
            emote = new EmoteHolder.Empty(uuid);
         }

         return emote;
      } else {
         return null;
      }
   }

   @Override
   public void clearEmote() {
      this.setEmote(null);
   }

   @Override
   public void setEmote(EmoteHolder emote) {
      PlatformTools.getConfig().fastMenuEmotes[this.parent.getCurrentPage()][this.id] = emote == null ? null : emote.getUuid();
   }

   @Override
   public void tick() {
      EmoteHolder holder = this.getEmote();
      float previewTick = holder == null ? 1.0F : calculatePreviewTick(holder.getEmote());
      boolean shouldPlayAgain = holder == null || holder.getEmote().loopType().shouldPlayAgain(null, holder.getEmote());
      boolean updated = this.playAnimation(holder == null ? null : holder.getEmote(), shouldPlayAgain ? LoopType.DEFAULT : LoopType.LOOP, true, previewTick);
      super.pause(!updated && !this.isSelected());
      if (updated || this.isSelected()) {
         super.tick();
      }
   }

   protected static float calculatePreviewTick(Animation animation) {
      ExtraAnimationData data = animation.data();
      if (data.has("previewTick")) {
         return (Float)data.getRaw("previewTick");
      } else {
         if (animation.loopType().shouldPlayAgain(null, animation)) {
            float returnToTick = animation.loopType().restartFromTick(null, animation);
            if (returnToTick > 0.0F) {
               return (animation.length() - returnToTick) / 2.0F;
            }
         }

         return animation.length() / 2.0F;
      }
   }

   @Override protected boolean isValidClickButton(int button){return isValidClickButton(new MouseInput(button,0));}

   protected boolean isValidClickButton(MouseInput button) {
      return this.parent.controller.isValidClickButton(button);
   }

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click event, boolean bl) {
      return super.mouseClicked(event.x(),event.y(),event.button()) ? this.parent.controller.onClick(this, event, bl) : false;
   }

   @Override
   public void playDownSound(SoundManager handler) {
      if (this.parent.controller.doHoverPart(this)) {
         handler.play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK,1f));
      }
   }
}
