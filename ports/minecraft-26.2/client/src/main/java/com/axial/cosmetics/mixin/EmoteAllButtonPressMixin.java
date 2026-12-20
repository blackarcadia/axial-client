package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.TitleScreenAccountsDropdown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import com.axial.cosmetics.client.AxialEmoteLoadoutScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Makes the original quick-wheel button open emote-slot configuration. */
@Mixin(Button.class)
public abstract class EmoteAllButtonPressMixin {
    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$openEmoteConfiguration(CallbackInfo ci) {
        Button button = (Button) (Object) this;
        Minecraft client = Minecraft.getInstance();
        Screen screen = client.gui.screen();
        if (screen instanceof TitleScreen
                && "accounts".equalsIgnoreCase(button.getMessage().getString())) {
            TitleScreenAccountsDropdown.toggle();
            ci.cancel();
            return;
        }
        if (screen != null
                && "io.github.kosmx.emotes.arch.screen.ingame.FastMenuScreen".equals(screen.getClass().getName())
                && "All Emotes".equalsIgnoreCase(button.getMessage().getString())) {
            client.gui.setScreen(new AxialEmoteLoadoutScreen(screen));
            ci.cancel();
        }
    }
}
