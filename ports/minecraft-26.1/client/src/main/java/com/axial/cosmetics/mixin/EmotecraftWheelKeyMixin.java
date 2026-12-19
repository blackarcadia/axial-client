package com.axial.cosmetics.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Sets Emotecraft's wheel binding to V for fresh installs. */
@Mixin(targets = "io.github.kosmx.emotes.arch.EmotecraftClientMod", remap = false)
public abstract class EmotecraftWheelKeyMixin {
    @Redirect(
            method = "<clinit>",
            at = @At(value = "NEW", target = "net/minecraft/client/KeyMapping", remap = false),
            remap = false
    )
    private static KeyMapping axial_cosmetics$useVForEmoteWheel(
            String translationKey, InputConstants.Type type, int keyCode, KeyMapping.Category category) {
        int defaultKey = "key.emotecraft.fastchoose".equals(translationKey) ? GLFW.GLFW_KEY_V : keyCode;
        return new KeyMapping(translationKey, type, defaultKey, category);
    }
}
