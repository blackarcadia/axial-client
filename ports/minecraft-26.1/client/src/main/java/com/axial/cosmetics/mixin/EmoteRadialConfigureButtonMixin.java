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
import net.minecraft.network.chat.contents.TranslatableContents;

/** Emotes are managed in the wardrobe; the quick wheel needs no library button. */
@Mixin(targets="io.github.kosmx.emotes.arch.screen.ingame.FastMenuScreen",remap=false)
public abstract class EmoteRadialConfigureButtonMixin extends Screen {
    protected EmoteRadialConfigureButtonMixin(){super(Component.empty());}

    @Inject(method={"init","init"},at=@At("TAIL"),remap=false)
    private void axial_cosmetics$removeAllEmotesButton(CallbackInfo ci) {
        for(GuiEventListener element:List.copyOf(children()))if(element instanceof Button button) {
            boolean library=button.getMessage().getContents() instanceof TranslatableContents text&&text.getKey().equals("emotecraft.emotelist");
            if(library||"All Emotes".equalsIgnoreCase(button.getMessage().getString()))removeWidget(button);
        }
    }
}
