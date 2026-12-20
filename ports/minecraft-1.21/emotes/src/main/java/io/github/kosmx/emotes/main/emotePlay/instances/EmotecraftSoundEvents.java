package io.github.kosmx.emotes.main.emotePlay.instances;

import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundContainer;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.NotNull;

public class EmotecraftSoundEvents extends WeightedSoundSet {
   protected final Sound sound;

   public EmotecraftSoundEvents(Sound sound) {
      super(sound.getIdentifier(), "Emotecraft");
      this.sound = sound;
   }

   @NotNull
   public Sound getSound(Random randomSource) {
      return this.sound;
   }

   public int getWeight() {
      return this.sound.getWeight();
   }

   public void add(SoundContainer<Sound> accessor) {
   }

   public void preload(SoundSystem engine) {
   }
}
