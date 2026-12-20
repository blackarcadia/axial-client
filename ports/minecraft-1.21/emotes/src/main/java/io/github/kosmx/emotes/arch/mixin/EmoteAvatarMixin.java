package io.github.kosmx.emotes.arch.mixin;

import com.zigythebird.playeranim.accessors.IAnimatedAvatar;
import com.zigythebird.playeranim.util.ClientUtil;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import com.zigythebird.playeranimcore.animation.Animation.LoopType;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.api.events.client.ClientEmoteEvents;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.main.emotePlay.EmotePlayer;
import io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity;
import io.github.kosmx.emotes.main.network.ClientEmotePlay;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class EmoteAvatarMixin extends LivingEntity implements IPlayerEntity {
   @Unique
   private int emotecraft$age = 0;
   @Unique
   private final EmotePlayer emotecraft$container = new EmotePlayer((AbstractClientPlayerEntity)(Object)this);
   @Unique
   private boolean emotecraft$isForced = false;

   protected EmoteAvatarMixin(EntityType<? extends LivingEntity> entityType, World level) {
      super(entityType, level);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void init(CallbackInfo ci) {
      ((IAnimatedAvatar)this).playerAnimLib$getAnimManager().addAnimLayer(1000, this.emotecraft$container);
   }

   @Override
   public void emotecraft$playEmote(@Nullable Animation emote, LoopType loopType, float tick, boolean isForced) {
      this.stopEmote();
      if (emote != null) {
         this.emotecraft$container.triggerAnimation(RawAnimation.begin().then(emote, loopType), tick);
         this.initEmotePerspective();
         if (this.isMainAvatar()) {
            this.emotecraft$isForced = isForced;
         }
      }
   }

   @NotNull
   @Override
   public EmotePlayer emotecraft$getEmote() {
      return this.emotecraft$container;
   }

   @Inject(method = "tick", at = @At("TAIL"))
   public void tick(CallbackInfo ci) {
      if (this.emotecraft$age <= 1 && this.emotecraft$age++ == 1) {
         Pair<Animation, Float> p = ClientEmotePlay.getEmoteForUUID(this.getUuid());
         if (p != null) {
            ((ClientEmoteEvents.EmotePlayEvent)ClientEmoteEvents.EMOTE_PLAY.invoker()).onEmotePlay((Animation)p.left(), (Float)p.right(), this.getUuid());
            this.emotecraft$playEmote((Animation)p.left(), (Float)p.right(), false);
         }

         if (!this.isMainAvatar() && ClientUtil.getClientPlayer() != null && ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)ClientUtil.getClientPlayer()).isPlayingEmote()) {
            IPlayerEntity playerEntity = (IPlayerEntity)ClientUtil.getClientPlayer();
            ClientEmotePlay.clientRepeatLocalEmote(
               ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)playerEntity).emotecraft$getEmote().getCurrentAnimationInstance(), ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)playerEntity).emotecraft$getEmote().getAnimationTicks(), this.getUuid()
            );
         }
      }

      if (this.isPlayingEmote() && this.isMainAvatar()) {
         if (this.emotecraft$getEmote().perspective && PlatformTools.getCameraType() != PlatformTools.getConfig().cameraType.get()) {
            this.emotecraft$getEmote().perspective = false;
         }

         if (!EmoteHolder.canRunEmote((AbstractClientPlayerEntity)(Object)this)) {
            ClientEmotePlay.clientStopLocalEmote(this.emotecraft$getEmote().getCurrentAnimationInstance());
         }
      }
   }

   @Override
   public boolean emotecraft$isForcedEmote() {
      return this.isPlayingEmote() && this.emotecraft$isForced;
   }
}
