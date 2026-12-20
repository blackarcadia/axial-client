package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CompassConfig;
import com.axial.cosmetics.client.CompassSettingsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenCompassMixin {
    private static Field axial_cosmetics$modeField;
    private static Field axial_cosmetics$tilesField;
    private static Field axial_cosmetics$tileLabelField;
    private static Field axial_cosmetics$tileXField;
    private static Field axial_cosmetics$tileYField;
    private static Method axial$AxialConfigScreenCompassMixin$addActionTileMethod;

    @Inject(method = "rebuildLayout", at = @At("RETURN"), remap = false, order = 930)
    private void axial$AxialConfigScreenCompassMixin$addCompassButton(CallbackInfo ci) {
        try {
            Object mode = axial$AxialConfigScreenCompassMixin$getMode();
            if (mode == null || !"MAIN".equals(mode.toString())) {
                return;
            }

            Object rawTiles = axial$AxialConfigScreenCompassMixin$getTiles();
            if (!(rawTiles instanceof List<?> tiles)) {
                return;
            }

            Object chunkBordersTile = null;
            Object titleOverlayTile = null;
            for (Object tile : tiles) {
                String label = axial$AxialConfigScreenCompassMixin$getTileLabel(tile);
                if ("COMPASS".equals(label)) {
                    return;
                }
                if ("CHUNK BORDERS".equals(label)) {
                    chunkBordersTile = tile;
                } else if ("TITLE OVERLAY".equals(label)) {
                    titleOverlayTile = tile;
                }
            }

            Object anchorTile = titleOverlayTile != null ? titleOverlayTile : chunkBordersTile;
            if (anchorTile == null) {
                return;
            }

            axial$AxialConfigScreenCompassMixin$addActionTile(
                    axial$AxialConfigScreenCompassMixin$getTileX(anchorTile),
                    axial$AxialConfigScreenCompassMixin$getTileY(anchorTile) + 30,
                    "COMPASS",
                    () -> MinecraftClient.getInstance().setScreen(new CompassSettingsScreen((Screen) (Object) this)),
                    axial$AxialConfigScreenCompassMixin$compassAccentGetter()
            );
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // Leave the upstream menu unchanged if its private layout details change.
        }
    }

    private Object axial$AxialConfigScreenCompassMixin$getMode() throws ReflectiveOperationException {
        if (axial_cosmetics$modeField == null) {
            axial_cosmetics$modeField = this.getClass().getDeclaredField("mode");
            axial_cosmetics$modeField.setAccessible(true);
        }
        return axial_cosmetics$modeField.get(this);
    }

    private Object axial$AxialConfigScreenCompassMixin$getTiles() throws ReflectiveOperationException {
        if (axial_cosmetics$tilesField == null) {
            axial_cosmetics$tilesField = this.getClass().getDeclaredField("tiles");
            axial_cosmetics$tilesField.setAccessible(true);
        }
        return axial_cosmetics$tilesField.get(this);
    }

    private static String axial$AxialConfigScreenCompassMixin$getTileLabel(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileLabelField == null) {
            axial_cosmetics$tileLabelField = tile.getClass().getDeclaredField("label");
            axial_cosmetics$tileLabelField.setAccessible(true);
        }
        return (String) axial_cosmetics$tileLabelField.get(tile);
    }

    private static int axial$AxialConfigScreenCompassMixin$getTileX(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileXField == null) {
            axial_cosmetics$tileXField = tile.getClass().getDeclaredField("x");
            axial_cosmetics$tileXField.setAccessible(true);
        }
        return axial_cosmetics$tileXField.getInt(tile);
    }

    private static int axial$AxialConfigScreenCompassMixin$getTileY(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileYField == null) {
            axial_cosmetics$tileYField = tile.getClass().getDeclaredField("y");
            axial_cosmetics$tileYField.setAccessible(true);
        }
        return axial_cosmetics$tileYField.getInt(tile);
    }

    private void axial$AxialConfigScreenCompassMixin$addActionTile(int x, int y, String label, Runnable action, Object accentGetter) throws ReflectiveOperationException {
        if (axial$AxialConfigScreenCompassMixin$addActionTileMethod == null) {
            Class<?> booleanSupplierClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanSupplier");
            axial$AxialConfigScreenCompassMixin$addActionTileMethod = this.getClass().getDeclaredMethod("addActionTile", int.class, int.class, String.class, Runnable.class, booleanSupplierClass);
            axial$AxialConfigScreenCompassMixin$addActionTileMethod.setAccessible(true);
        }
        axial$AxialConfigScreenCompassMixin$addActionTileMethod.invoke(this, x, y, label, action, accentGetter);
    }

    private Object axial$AxialConfigScreenCompassMixin$compassAccentGetter() throws ClassNotFoundException {
        Class<?> booleanSupplierClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanSupplier");
        return Proxy.newProxyInstance(
                booleanSupplierClass.getClassLoader(),
                new Class<?>[]{booleanSupplierClass},
                (proxy, method, args) -> "getAsBoolean".equals(method.getName()) && CompassConfig.isEnabled()
        );
    }
}
