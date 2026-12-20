package io.github.kosmx.emotes.arch.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.kosmx.emotes.main.emotePlay.instances.SoundDirectInstance;
import io.github.kosmx.emotes.main.emotePlay.instances.SoundEventInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SoundSystem.class)
public class SoundEngineMixin {
   @WrapOperation(method = "getAdjustedPitch", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;clamp(FFF)F"))
   private float emotecraft$extendOctaves(float value, float min, float max, Operation<Float> original, @Local(argsOnly = true) SoundInstance sound) {
      return !(sound instanceof SoundEventInstance) && !(sound instanceof SoundDirectInstance) ? (Float)original.call(new Object[]{value, min, max}) : value;
   }
}
