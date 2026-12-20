package io.github.kosmx.emotes.main.mixinFunctions;

import com.zigythebird.playeranim.util.ClientUtil;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.Animation.LoopType;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.main.emotePlay.EmotePlayer;
import io.github.kosmx.emotes.main.network.ClientEmotePlay;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.sound.SoundInstance;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface IPlayerEntity {
   default void initEmotePerspective() {
      Perspective changeTo = (Perspective)PlatformTools.getConfig().cameraType.get();
      if (this.isMainAvatar() && !changeTo.isFirstPerson() && PlatformTools.getCameraType().isFirstPerson()) {
         this.emotecraft$getEmote().perspective = true;
         PlatformTools.setCameraType(changeTo);
      }
   }

   default void emotecraft$playEmote(@Nullable Animation emote, float tick, boolean isForced) {
      this.emotecraft$playEmote(emote, LoopType.DEFAULT, tick, isForced);
   }

   @Internal
   default void emotecraft$playEmote(@Nullable Animation emote, LoopType loopType, float tick, boolean isForced) {
      throw new NotImplementedException();
   }

   @NotNull
   default EmotePlayer emotecraft$getEmote() {
      throw new NotImplementedException();
   }

   default boolean isPlayingEmote() {
      return EmotePlayer.isRunningEmote(this.emotecraft$getEmote());
   }

   default boolean isMainAvatar() {
      return ClientUtil.getClientPlayer() == this;
   }

   default void stopEmote() {
      this.emotecraft$getEmote().stop();
   }

   default void stopEmote(UUID emoteID) {
      Animation animation = this.emotecraft$getEmote().getCurrentAnimationInstance();
      if (animation != null && animation.uuid().equals(emoteID)) {
         this.stopEmote();
      }
   }

   default boolean emotecraft$isForcedEmote() {
      throw new NotImplementedException();
   }

   default void emotecraft$playerEntersInvalidPose() {
      if (this.isPlayingEmote() && !this.emotecraft$isForcedEmote()) {
         if (PlatformTools.getConfig().checkPose.get()) {
            ClientEmotePlay.clientStopLocalEmote(this.emotecraft$getEmote().getCurrentAnimationInstance());
         }
      }
   }

   default void emotecraft$playRawSound(SoundInstance instance) {
      MinecraftClient.getInstance().getSoundManager().play(instance);
   }
}
