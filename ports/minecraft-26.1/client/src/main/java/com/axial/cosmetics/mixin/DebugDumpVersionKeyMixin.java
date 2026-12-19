package com.axial.cosmetics.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Leaves the debug dump-version action unbound on fresh installs. */
@Mixin(net.minecraft.client.Options.class)
public abstract class DebugDumpVersionKeyMixin {
    @Redirect(
            method = "<init>",
            at = @At(value = "NEW", target = "net/minecraft/client/KeyMapping")
    )
    private KeyMapping axial_cosmetics$unbindDumpVersion(
            String translationKey, InputConstants.Type type, int keyCode, KeyMapping.Category category) {
        int defaultKey = "key.debug.dumpVersion".equals(translationKey) ? GLFW.GLFW_KEY_UNKNOWN : keyCode;
        return new KeyMapping(translationKey, type, defaultKey, category);
    }
}
