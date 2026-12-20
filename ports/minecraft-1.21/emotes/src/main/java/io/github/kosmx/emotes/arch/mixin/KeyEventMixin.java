package io.github.kosmx.emotes.arch.mixin;

import io.github.kosmx.emotes.main.EmoteHolder;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Key;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KeyBinding.class, priority = 2000)
public class KeyEventMixin {
   @Inject(method = "onKeyPressed", at = @At("HEAD"))
   private static void keyPressCallback(Key key, CallbackInfo ci) {
      EmoteHolder.handleKeyPress(key);
   }
}
