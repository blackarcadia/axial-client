package io.github.kosmx.emotes.arch.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zigythebird.playeranim.animation.AvatarAnimManager;
import io.github.kosmx.emotes.arch.screen.utils.UnsafeMannequin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarAnimManager.class)
public class AvatarAnimManagerMixin {
   @Shadow
   @Final
   private AbstractClientPlayerEntity avatar;

   @WrapOperation(method = "handleAnimations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;isPaused()Z"))
   private boolean emotecraft$unpause(MinecraftClient instance, Operation<Boolean> original) {
      return this.avatar instanceof UnsafeMannequin ? false : (Boolean)original.call(new Object[]{instance});
   }
}
