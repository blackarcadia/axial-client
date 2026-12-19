package com.axial.cosmetics.mixin;

import com.axial.cosmetics.AxialCosmetics;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
public abstract class LevelLoadingScreenBackgroundMixin {
    private static final Identifier AXIAL_LOADING_BACKGROUND = AxialCosmetics.id("textures/gui/title/sub_menu_background.png");
    private static final int AXIAL_LOADING_BACKGROUND_WIDTH = 1717;
    private static final int AXIAL_LOADING_BACKGROUND_HEIGHT = 916;

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$renderLoadingBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        LevelLoadingScreen screen = (LevelLoadingScreen) (Object) this;
        context.blit(
                RenderPipelines.GUI_TEXTURED,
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
