package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.AxialEmoteLoadoutScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes Emotecraft's redundant root-path breadcrumb from Axial's loadout. */
@Mixin(targets = "io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget$HeaderEntry", remap = false)
public abstract class EmoteListHeaderVisibilityMixin {
    @Inject(method = "extractContent", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void axial_cosmetics$hideRootBreadcrumb(GuiGraphicsExtractor context, int mouseX, int mouseY,
                                                     boolean hovered, float delta, CallbackInfo ci) {
        if (Minecraft.getInstance().gui.screen() instanceof AxialEmoteLoadoutScreen) {
            ci.cancel();
        }
    }
}
