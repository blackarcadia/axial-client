package com.axial.cosmetics.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Hides Emotecraft's author line while retaining the picker icon and emote name. */
@Mixin(targets = "io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget$ListEntry", remap = false)
public abstract class EmoteListAuthorVisibilityMixin {
    @org.spongepowered.asm.mixin.injection.Inject(method="extractAuthor",at=@At("HEAD"),cancellable=true,remap=false)
    private void axial_cosmetics$hideAuthor(GuiGraphicsExtractor context,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        ci.cancel();
    }
}
