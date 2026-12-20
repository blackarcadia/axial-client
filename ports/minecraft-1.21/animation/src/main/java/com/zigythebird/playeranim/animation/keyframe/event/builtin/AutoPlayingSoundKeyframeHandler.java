package com.zigythebird.playeranim.animation.keyframe.event.builtin;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.util.ClientUtil;
import com.zigythebird.playeranimcore.animation.AnimationController;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.keyframe.event.CustomKeyFrameEvents;
import com.zigythebird.playeranimcore.animation.keyframe.event.data.SoundKeyframeData;
import com.zigythebird.playeranimcore.event.EventResult;
import java.util.Optional;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class AutoPlayingSoundKeyframeHandler implements CustomKeyFrameEvents.CustomKeyFrameHandler<SoundKeyframeData> {
   public EventResult handle(float animationTick, AnimationController controller, SoundKeyframeData keyFrameData, AnimationData animationData) {
      Vec3d position = controller instanceof PlayerAnimationController player ? player.getAvatar().getPos() : null;
      if (position == null) {
         return EventResult.PASS;
      } else {
         String[] segments = keyFrameData.getSound().split("\\|");
         Identifier rl = Identifier.tryParse(segments[0]);
         if (rl == null) {
            return EventResult.PASS;
         } else {
            Optional<Reference<SoundEvent>> soundEvent = Registries.SOUND_EVENT.getEntry(rl);
            if (soundEvent.isEmpty()) {
               return EventResult.PASS;
            } else {
               float volume = segments.length > 1 ? Float.parseFloat(segments[1]) : 1.0F;
               float pitch = segments.length > 2 ? Float.parseFloat(segments[2]) : 1.0F;
               ClientUtil.getLevel().playSound(null, position.x, position.y, position.z, (RegistryEntry)soundEvent.get(), SoundCategory.PLAYERS, volume, pitch);
               return EventResult.SUCCESS;
            }
         }
      }
   }
}
