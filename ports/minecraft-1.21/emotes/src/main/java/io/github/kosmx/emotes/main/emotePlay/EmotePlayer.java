package io.github.kosmx.emotes.main.emotePlay;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import com.zigythebird.playeranimcore.animation.keyframe.event.CustomKeyFrameEvents.CustomKeyFrameHandler;
import com.zigythebird.playeranimcore.animation.keyframe.event.data.KeyFrameData;
import com.zigythebird.playeranimcore.enums.PlayState;
import com.zigythebird.playeranimcore.enums.State;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.screen.utils.UnsafeMannequin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.Text;
import net.raphimc.noteblocklib.model.song.Song;
import org.jetbrains.annotations.Nullable;

public class EmotePlayer extends PlayerAnimationController {
   @Nullable
   private MinecraftNbsPlayer song;
   public boolean perspective = false;
   public boolean muteNbs = false;

   public EmotePlayer(AbstractClientPlayerEntity avatar) {
      super(avatar, (controller, state, animSetter) -> PlayState.STOP);
   }

   protected void setAnimation(RawAnimation rawAnimation, float startAnimFrom) {
      State state = this.getAnimationState();
      super.setAnimation(rawAnimation, startAnimFrom);
      if (this.getCurrentAnimationInstance() != null) {
         this.animationState = state;
      }
   }

   protected void setupNewAnimation() {
      super.setupNewAnimation();
      Animation emote = this.getCurrentAnimationInstance();
      if (this.song != null) {
         this.song.stop();
      }

      if (emote != null && emote.data().has("song")) {
         this.song = new MinecraftNbsPlayer(this, (Song)emote.data().get("song").orElseThrow());
      } else {
         this.song = null;
      }
   }

   public void stop() {
      super.stop();
      this.stopTriggeredAnimation();
      this.animationQueue.clear();
      this.internalStop();
   }

   public void process(AnimationData state) {
      super.process(state);
      if (!this.animationState.isActive()) {
         this.internalStop();
      }
   }

   private void internalStop() {
      Perspective changeTo = (Perspective)PlatformTools.getConfig().cameraType.get();
      if (this.perspective && !changeTo.isFirstPerson() && PlatformTools.getCameraType() == changeTo) {
         MinecraftClient.getInstance().options.setPerspective(Perspective.FIRST_PERSON);
         this.perspective = false;
      }

      if (this.song != null) {
         this.song.stop();
      }
   }

   public static boolean isRunningEmote(@Nullable EmotePlayer emote) {
      return emote != null && emote.isActive();
   }

   protected <T extends KeyFrameData> void handleCustomKeyframe(
      T[] keyframes, @Nullable CustomKeyFrameHandler<T> main, CustomKeyFrameHandler<T> event, float animationTick, AnimationData animationData
   ) {
      if (!(this.avatar instanceof UnsafeMannequin)) {
         super.handleCustomKeyframe(keyframes, main, event, animationTick, animationData);
      }
   }

   protected void applyCustomPivotPoints() {
      if (this.song != null && !this.song.isFirstSongPlayed() && this.isActive() && !this.song.isRunning() && !this.muteNbs) {
         if (PlatformTools.getConfig().displayNowPlaying.get() && !(this.avatar instanceof UnsafeMannequin)) {
            String nowPlaying = this.song.getNowPlaying();
            if (nowPlaying != null) {
               MinecraftClient.getInstance().inGameHud.setRecordPlayingOverlay(Text.literal(nowPlaying));
            }
         }

         this.song.setPaused(this.getAnimationState() == State.PAUSED);
         this.song.start();
      }

      super.applyCustomPivotPoints();
   }

   public void pause() {
      super.pause();
      if (this.song != null) {
         this.song.setPaused(true);
      }
   }

   public void unpause() {
      super.unpause();
      if (this.song != null) {
         this.song.setPaused(false);
      }
   }
}
