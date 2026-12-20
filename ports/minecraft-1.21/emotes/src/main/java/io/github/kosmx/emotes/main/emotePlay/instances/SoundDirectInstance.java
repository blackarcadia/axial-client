package io.github.kosmx.emotes.main.emotePlay.instances;

import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.client.sound.Sound.RegistrationType;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.floatprovider.ConstantFloatProvider;
import net.minecraft.util.math.floatprovider.FloatProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SoundDirectInstance implements SoundInstance {
   private static final FloatProvider DEFAULT_FLOAT = ConstantFloatProvider.create(1.0F);
   protected final Sound sound;
   protected final float volume;
   protected final float pitch;
   protected final Vec3d pos;

   public SoundDirectInstance(Identifier sound, float volume, float pitch, Vec3d pos) {
      this(new Sound(sound, DEFAULT_FLOAT, DEFAULT_FLOAT, 1, RegistrationType.FILE, false, false, 16), volume, pitch, pos);
   }

   public SoundDirectInstance(Sound sound, float volume, float pitch, Vec3d pos) {
      this.sound = sound;
      this.volume = volume;
      this.pitch = pitch;
      this.pos = pos;
   }

   @NotNull
   public Identifier getId() {
      return this.sound.getIdentifier();
   }

   @Nullable
   public WeightedSoundSet getSoundSet(SoundManager manager) {
      return new EmotecraftSoundEvents(this.sound);
   }

   @NotNull
   public Sound getSound() {
      return this.sound;
   }

   @NotNull
   public SoundCategory getCategory() {
      return SoundCategory.PLAYERS;
   }

   public boolean isRepeatable() {
      return false;
   }

   public boolean isRelative() {
      return false;
   }

   public int getRepeatDelay() {
      return 0;
   }

   public float getVolume() {
      return this.volume;
   }

   public float getPitch() {
      return this.pitch;
   }

   public double getX() {
      return this.pos.getX() + 0.5;
   }

   public double getY() {
      return this.pos.getY() + 0.5;
   }

   public double getZ() {
      return this.pos.getZ() + 0.5;
   }

   @NotNull
   public AttenuationType getAttenuationType() {
      return AttenuationType.LINEAR;
   }
}
