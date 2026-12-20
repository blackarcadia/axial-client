package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CrosshairSettingsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenCrosshairMixin {
    private static Field axial_cosmetics$modeField;
    private static Field axial_cosmetics$tilesField;
    private static Field axial_cosmetics$tileLabelField;
    private static Field axial_cosmetics$tileXField;
    private static Field axial_cosmetics$tileYField;
    private static Method axial$AxialConfigScreenCrosshairMixin$addActionTileMethod;

    @Inject(method = "rebuildLayout", at = @At("RETURN"), remap = false, order = 910)
    private void axial$AxialConfigScreenCrosshairMixin$addCrosshairButton(CallbackInfo ci) {
        try {
            Object mode = axial$AxialConfigScreenCrosshairMixin$getMode();
            if (mode == null || !"MAIN".equals(mode.toString())) {
                return;
            }

            Object rawTiles = axial$AxialConfigScreenCrosshairMixin$getTiles();
            if (!(rawTiles instanceof List<?> tiles)) {
                return;
            }

            Object anchorTile = null;
            for (Object tile : tiles) {
                String label = axial$AxialConfigScreenCrosshairMixin$getTileLabel(tile);
                if ("CROSSHAIR".equals(label)) {
                    return;
                }
                if ("ITEM SCALER".equals(label)) {
                    anchorTile = tile;
                }
            }

            if (anchorTile == null) {
                for (Object tile : tiles) {
                    if ("TITLE OVERLAY".equals(axial$AxialConfigScreenCrosshairMixin$getTileLabel(tile))) {
                        anchorTile = tile;
                        break;
                    }
                }
            }

            if (anchorTile == null) {
                return;
            }

            int x = axial$AxialConfigScreenCrosshairMixin$getTileX(anchorTile);
            int y = axial$AxialConfigScreenCrosshairMixin$getTileY(anchorTile) + 30;
            axial$AxialConfigScreenCrosshairMixin$addActionTile(x, y, "CROSSHAIR", () -> MinecraftClient.getInstance().setScreen(new CrosshairSettingsScreen((Screen) (Object) this)));
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // Leave the upstream menu unchanged if its private layout details change.
        }
    }

    private Object axial$AxialConfigScreenCrosshairMixin$getMode() throws ReflectiveOperationException {
        if (axial_cosmetics$modeField == null) {
            axial_cosmetics$modeField = this.getClass().getDeclaredField("mode");
            axial_cosmetics$modeField.setAccessible(true);
        }
        return axial_cosmetics$modeField.get(this);
    }

    private Object axial$AxialConfigScreenCrosshairMixin$getTiles() throws ReflectiveOperationException {
        if (axial_cosmetics$tilesField == null) {
            axial_cosmetics$tilesField = this.getClass().getDeclaredField("tiles");
            axial_cosmetics$tilesField.setAccessible(true);
        }
        return axial_cosmetics$tilesField.get(this);
    }

    private static String axial$AxialConfigScreenCrosshairMixin$getTileLabel(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileLabelField == null) {
            axial_cosmetics$tileLabelField = tile.getClass().getDeclaredField("label");
            axial_cosmetics$tileLabelField.setAccessible(true);
        }
        return (String) axial_cosmetics$tileLabelField.get(tile);
    }

    private static int axial$AxialConfigScreenCrosshairMixin$getTileX(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileXField == null) {
            axial_cosmetics$tileXField = tile.getClass().getDeclaredField("x");
            axial_cosmetics$tileXField.setAccessible(true);
        }
        return axial_cosmetics$tileXField.getInt(tile);
    }

    private static int axial$AxialConfigScreenCrosshairMixin$getTileY(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileYField == null) {
            axial_cosmetics$tileYField = tile.getClass().getDeclaredField("y");
            axial_cosmetics$tileYField.setAccessible(true);
        }
        return axial_cosmetics$tileYField.getInt(tile);
    }

    private void axial$AxialConfigScreenCrosshairMixin$addActionTile(int x, int y, String label, Runnable action) throws ReflectiveOperationException {
        if (axial$AxialConfigScreenCrosshairMixin$addActionTileMethod == null) {
            Class<?> booleanSupplierClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanSupplier");
            axial$AxialConfigScreenCrosshairMixin$addActionTileMethod = this.getClass().getDeclaredMethod("addActionTile", int.class, int.class, String.class, Runnable.class, booleanSupplierClass);
            axial$AxialConfigScreenCrosshairMixin$addActionTileMethod.setAccessible(true);
        }
        axial$AxialConfigScreenCrosshairMixin$addActionTileMethod.invoke(this, x, y, label, action, null);
    }
}
