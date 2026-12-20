package com.axial.cosmetics.mixin;

import com.axial.cosmetics.AxialCosmetics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
public abstract class TitleScreenButtonPressSoundMixin {
    private static final Identifier PRESS_SOUND = AxialCosmetics.id("ui.menu_button_press");

    @Inject(method = "playDownSound", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$playPressSound(SoundManager soundManager, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        Screen currentScreen = client.gui.screen();
        if (currentScreen != null && currentScreen.getClass().getName().startsWith("com.axial.")) {
            return;
        }

        client.getSoundManager().play(new SimpleSoundInstance(
                PRESS_SOUND,
                SoundSource.UI,
                0.5f * com.axial.cosmetics.client.ClientSoundLevels.volume("ui.menu_button_press"),
                1.0f,
                SoundInstance.createUnseededRandom(),
                false,
                0,
                SoundInstance.Attenuation.NONE,
                0.0,
                0.0,
                0.0,
                false
        ));
        ci.cancel();
    }
}
