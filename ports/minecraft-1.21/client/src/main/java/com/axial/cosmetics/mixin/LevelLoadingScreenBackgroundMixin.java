package com.axial.cosmetics.mixin;

import com.axial.cosmetics.AxialCosmetics;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.screen.Screen.class)
public abstract class LevelLoadingScreenBackgroundMixin {
    private static final Identifier AXIAL_LOADING_BACKGROUND = AxialCosmetics.id("textures/gui/title/sub_menu_background.png");
    private static final int AXIAL_LOADING_BACKGROUND_WIDTH = 1717;
    private static final int AXIAL_LOADING_BACKGROUND_HEIGHT = 916;

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void axial$LevelLoadingScreenBackgroundMixin$renderLoadingBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!((Object)this instanceof LevelLoadingScreen screen)) return;
        com.axial.compat.GuiTextures.draw(context,

                AXIAL_LOADING_BACKGROUND,
                0,
                0,
                0.0f,
                0.0f,
                screen.width,
                screen.height,
                AXIAL_LOADING_BACKGROUND_WIDTH,
                AXIAL_LOADING_BACKGROUND_HEIGHT,
                AXIAL_LOADING_BACKGROUND_WIDTH,
                AXIAL_LOADING_BACKGROUND_HEIGHT
        );
        ci.cancel();
    }
}
