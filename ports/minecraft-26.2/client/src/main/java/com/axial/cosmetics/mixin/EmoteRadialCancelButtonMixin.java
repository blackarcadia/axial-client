package com.axial.cosmetics.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Removes the redundant Cancel button from the hold-to-open quick wheel. */
@Mixin(targets = "io.github.kosmx.emotes.arch.screen.ingame.FastMenuScreen", remap = false)
public abstract class EmoteRadialCancelButtonMixin extends Screen {
    protected EmoteRadialCancelButtonMixin() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"), remap = false)
    private void axial_cosmetics$removeCancelButton(CallbackInfo ci) {
        for (GuiEventListener element : List.copyOf(children())) {
            if (element instanceof Button button
                    && "Cancel".equalsIgnoreCase(button.getMessage().getString())) {
                removeWidget(element);
            }
        }
    }
}
