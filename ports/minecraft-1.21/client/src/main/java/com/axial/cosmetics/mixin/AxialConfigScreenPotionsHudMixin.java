package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.PotionsHudSettingsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.axial.axialutils.client.AxialUiTheme;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenPotionsHudMixin {
    private static Field axial_cosmetics$potionsHudModeField;
    private static Field axial_cosmetics$potionsHudTilesField;
    private static Field axial_cosmetics$potionsHudTileLabelField;
    private static Field axial_cosmetics$potionsHudTileXField;
    private static Field axial_cosmetics$potionsHudTileYField;
    private static Method axial$AxialConfigScreenPotionsHudMixin$potionsHudAddActionTileMethod;

    @Inject(method = "rebuildLayout", at = @At("RETURN"), remap = false, order = 970)
    private void axial$AxialConfigScreenPotionsHudMixin$addPotionsHudButton(CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        if (PotionsHudSettingsScreen.isPotions(screen)) {
            PotionsHudSettingsScreen.rebuild(screen);
            return;
        }
        try {
            Object mode = axial$AxialConfigScreenPotionsHudMixin$potionsHudGetMode();
            if (mode == null || !"MAIN".equals(mode.toString())) {
                return;
            }

            Object rawTiles = axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTiles();
            if (!(rawTiles instanceof List<?> tiles)) {
                return;
            }

            Object titleOverlayTile = null;
            for (Object tile : tiles) {
                String label = axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTileLabel(tile);
                if ("POTIONS HUD".equals(label)) {
                    return;
                }
                if ("TITLE OVERLAY".equals(label)) {
                    titleOverlayTile = tile;
                }
            }

            if (titleOverlayTile == null) {
                return;
            }

            int x = axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTileX(titleOverlayTile);
            int y = axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTileY(titleOverlayTile) + 30;
            axial$AxialConfigScreenPotionsHudMixin$potionsHudAddActionTile(x, y, "POTIONS HUD", () -> MinecraftClient.getInstance().setScreen(PotionsHudSettingsScreen.create((Screen) (Object) this)));
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // Leave the upstream menu unchanged if its private layout details change.
        }
    }

    @ModifyArg(method = "drawPanel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawCenteredTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)V",
            remap = true), index = 1, remap = false)
    private Text axial$AxialConfigScreenPotionsHudMixin$potionsTitle(Text original) {
        return PotionsHudSettingsScreen.isPotions((Screen) (Object) this) ? AxialUiTheme.uiText("POTIONS HUD") : original;
    }

    private Object axial$AxialConfigScreenPotionsHudMixin$potionsHudGetMode() throws ReflectiveOperationException {
        if (axial_cosmetics$potionsHudModeField == null) {
            axial_cosmetics$potionsHudModeField = this.getClass().getDeclaredField("mode");
            axial_cosmetics$potionsHudModeField.setAccessible(true);
        }
        return axial_cosmetics$potionsHudModeField.get(this);
    }

    private Object axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTiles() throws ReflectiveOperationException {
        if (axial_cosmetics$potionsHudTilesField == null) {
            axial_cosmetics$potionsHudTilesField = this.getClass().getDeclaredField("tiles");
            axial_cosmetics$potionsHudTilesField.setAccessible(true);
        }
        return axial_cosmetics$potionsHudTilesField.get(this);
    }

    private static String axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTileLabel(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$potionsHudTileLabelField == null) {
            axial_cosmetics$potionsHudTileLabelField = tile.getClass().getDeclaredField("label");
            axial_cosmetics$potionsHudTileLabelField.setAccessible(true);
        }
        return (String) axial_cosmetics$potionsHudTileLabelField.get(tile);
    }

    private static int axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTileX(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$potionsHudTileXField == null) {
            axial_cosmetics$potionsHudTileXField = tile.getClass().getDeclaredField("x");
            axial_cosmetics$potionsHudTileXField.setAccessible(true);
        }
        return axial_cosmetics$potionsHudTileXField.getInt(tile);
    }

    private static int axial$AxialConfigScreenPotionsHudMixin$potionsHudGetTileY(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$potionsHudTileYField == null) {
            axial_cosmetics$potionsHudTileYField = tile.getClass().getDeclaredField("y");
            axial_cosmetics$potionsHudTileYField.setAccessible(true);
        }
        return axial_cosmetics$potionsHudTileYField.getInt(tile);
    }

    private void axial$AxialConfigScreenPotionsHudMixin$potionsHudAddActionTile(int x, int y, String label, Runnable action) throws ReflectiveOperationException {
        if (axial$AxialConfigScreenPotionsHudMixin$potionsHudAddActionTileMethod == null) {
            Class<?> booleanSupplierClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanSupplier");
            axial$AxialConfigScreenPotionsHudMixin$potionsHudAddActionTileMethod = this.getClass().getDeclaredMethod("addActionTile", int.class, int.class, String.class, Runnable.class, booleanSupplierClass);
            axial$AxialConfigScreenPotionsHudMixin$potionsHudAddActionTileMethod.setAccessible(true);
        }
        axial$AxialConfigScreenPotionsHudMixin$potionsHudAddActionTileMethod.invoke(this, x, y, label, action, null);
    }
}
