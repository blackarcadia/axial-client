package io.github.kosmx.emotes.main.emotePlay.instances;

import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.NotNull;

public class SoundEventInstance extends AbstractSoundInstance {
   private static final Random RANDOM_SOURCE = Random.createThreadSafe();

   public SoundEventInstance(SoundEvent soundEvent, float volume, float pitch, Vec3d pos) {
      super(soundEvent, SoundCategory.PLAYERS, RANDOM_SOURCE);
      this.volume = volume;
      this.pitch = pitch;
      this.x = pos.getX();
      this.y = pos.getY();
      this.z = pos.getZ();
   }

   @NotNull
   public WeightedSoundSet getSoundSet(SoundManager manager) {
      super.getSoundSet(manager);
      return new EmotecraftSoundEvents(this.sound);
   }
}
