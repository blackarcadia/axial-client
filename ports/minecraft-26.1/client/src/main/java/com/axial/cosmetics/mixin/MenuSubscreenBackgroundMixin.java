package com.axial.cosmetics.mixin;

import com.axial.cosmetics.AxialCosmetics;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsResetWorldScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.CreateBuffetWorldScreen;
import net.minecraft.client.gui.screens.CreateFlatWorldScreen;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ManageServerScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.PresetFlatWorldScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.RecoverWorldDataScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerReconfigScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.ChatOptionsScreen;
import net.minecraft.client.gui.screens.options.FontOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.MouseSettingsScreen;
import net.minecraft.client.gui.screens.options.OnlineOptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationGameRulesScreen;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.client.gui.screens.worldselection.ExperimentsScreen;
import net.minecraft.client.gui.screens.worldselection.OptimizeWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Screen.class, GenericMessageScreen.class})
public abstract class MenuSubscreenBackgroundMixin {
    private static final Identifier AXIAL_MENU_BACKGROUND = AxialCosmetics.id("textures/gui/title/sub_menu_background.png");
    private static final int AXIAL_MENU_BACKGROUND_WIDTH = 1717;
    private static final int AXIAL_MENU_BACKGROUND_HEIGHT = 916;

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$renderCustomSubmenuBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        if (!axial_cosmetics$shouldUseCustomBackground(screen)) {
            return;
        }

        context.blit(
                RenderPipelines.GUI_TEXTURED,
                AXIAL_MENU_BACKGROUND,
                0,
                0,
                0.0f,
                0.0f,
                screen.width,
                screen.height,
                AXIAL_MENU_BACKGROUND_WIDTH,
                AXIAL_MENU_BACKGROUND_HEIGHT,
                AXIAL_MENU_BACKGROUND_WIDTH,
                AXIAL_MENU_BACKGROUND_HEIGHT
        );
        ci.cancel();
    }

    private static boolean axial_cosmetics$shouldUseCustomBackground(Screen screen) {
        // These screens also appear after the client world has been assigned.
        if (screen instanceof ServerReconfigScreen
                || screen instanceof WinScreen
                || screen instanceof CreditsAndAttributionScreen
                || screen.getClass().getName().equals("net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen")) {
            return true;
        }

        if (screen instanceof GenericMessageScreen
                && screen.getTitle().getContents() instanceof TranslatableContents text) {
            return text.getKey().equals("selectWorld.data_read")
                    || text.getKey().equals("selectWorld.resource_load")
                    || text.getKey().equals("createWorld.preparing")
                    || text.getKey().equals("menu.savingLevel");
        }

        if (Minecraft.getInstance().level != null) {
            return false;
        }

        return screen instanceof SelectWorldScreen
                || screen instanceof JoinMultiplayerScreen
                || screen instanceof OptionsScreen
                || screen instanceof CreateWorldScreen
                || screen instanceof CreateFlatWorldScreen
                || screen instanceof CreateBuffetWorldScreen
                || screen instanceof PresetFlatWorldScreen
                || screen instanceof WorldCreationGameRulesScreen
                || screen instanceof ExperimentsScreen
                || screen instanceof OptimizeWorldScreen
                || screen instanceof RecoverWorldDataScreen
                || screen instanceof BackupConfirmScreen
                || screen instanceof NoticeWithLinkScreen
                || screen instanceof DatapackLoadFailureScreen
                || screen instanceof EditWorldScreen
                || screen instanceof LevelLoadingScreen
                || screen instanceof ProgressScreen
                || screen instanceof ManageServerScreen
                || screen instanceof ConnectScreen
                || screen instanceof DirectJoinServerScreen
                || screen instanceof DisconnectedScreen
                || screen instanceof SafetyScreen
                || screen instanceof PackSelectionScreen
                || screen instanceof OptionsSubScreen
                || screen instanceof VideoSettingsScreen
                || screen instanceof SoundOptionsScreen
                || screen instanceof ControlsScreen
                || screen instanceof ChatOptionsScreen
                || screen instanceof AccessibilityOptionsScreen
                || screen instanceof LanguageSelectScreen
                || screen instanceof SkinCustomizationScreen
                || screen instanceof MouseSettingsScreen
                || screen instanceof OnlineOptionsScreen
                || screen instanceof FontOptionsScreen
                || screen instanceof RealmsScreen
                || screen instanceof RealmsResetWorldScreen
                || screen instanceof RealmsLongRunningMcoTaskScreen;
    }
}
