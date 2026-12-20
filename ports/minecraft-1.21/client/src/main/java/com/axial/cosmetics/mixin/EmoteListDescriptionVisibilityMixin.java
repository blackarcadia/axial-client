package com.axial.cosmetics.mixin;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keeps picker rows focused on the emote name and icon. */
@Mixin(targets = "io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget$ListEntry", remap = false)
public abstract class EmoteListDescriptionVisibilityMixin {
    @Redirect(
            method = {"method_25343", "render"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)I", remap = true),
            remap = false
    )
    private int axial$EmoteListDescriptionVisibilityMixin$hideDescription(DrawContext context, TextRenderer textRenderer, Text description,
                                                  int x, int y, int color) {
        return 0;
        // Metadata remains available to Emotecraft for search and playback;
        // only its secondary line is omitted from the picker row.
    }
}
