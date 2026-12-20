package com.axial.cosmetics.mixin;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Hides Emotecraft's author line while retaining the picker icon and emote name. */
@Mixin(targets = "io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget$EmoteEntry", remap = false)
public abstract class EmoteListAuthorVisibilityMixin {
    @Redirect(
            method = "renderAdditional",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)I", remap = true),
            remap = false
    )
    private int axial$EmoteListAuthorVisibilityMixin$hideAuthor(DrawContext context, TextRenderer textRenderer, Text author,
                                             int x, int y, int color) {
        return 0;
        // The subsequent icon render still runs normally.
    }
}
