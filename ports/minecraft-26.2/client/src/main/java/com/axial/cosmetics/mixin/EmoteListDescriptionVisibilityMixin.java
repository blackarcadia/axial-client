package com.axial.cosmetics.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keeps picker rows focused on the emote name and icon. */
@Mixin(targets = "io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget$ListEntry", remap = false)
public abstract class EmoteListDescriptionVisibilityMixin {
    @Redirect(
            method = "extractContent",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"),
            remap = false
    )
    private void axial_cosmetics$hideDescription(GuiGraphicsExtractor context, Font textRenderer, Component description,
                                                  int x, int y, int color) {
        // Metadata remains available to Emotecraft for search and playback;
        // only its secondary line is omitted from the picker row.
    }
}
