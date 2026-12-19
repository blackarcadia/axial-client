package com.axial.cosmetics.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Hides Emotecraft's author line while retaining the picker icon and emote name. */
@Mixin(targets = "io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget$EmoteEntry", remap = false)
public abstract class EmoteListAuthorVisibilityMixin {
    @Redirect(
            method = "extractAdditionalContent",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"),
            remap = false
    )
    private void axial_cosmetics$hideAuthor(GuiGraphicsExtractor context, Font textRenderer, Component author,
                                             int x, int y, int color) {
        // The subsequent icon render still runs normally.
    }
}
