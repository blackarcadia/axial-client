package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.WaypointSettingsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/** Adds the Waypoints entry to AxialUtils' main feature menu. */
@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenWaypointsMixin {
    private static Field axial_cosmetics$modeField;
    private static Field axial_cosmetics$tilesField;
    private static Field axial_cosmetics$tileLabelField;
    private static Field axial_cosmetics$tileXField;
    private static Field axial_cosmetics$tileYField;
    private static Method axial$AxialConfigScreenWaypointsMixin$addActionTileMethod;

    @Inject(method = "rebuildLayout", at = @At("RETURN"), remap = false, order = 930)
    private void axial$AxialConfigScreenWaypointsMixin$addWaypointsButton(CallbackInfo ci) {
        try {
            Object mode = axial$AxialConfigScreenWaypointsMixin$getMode();
            if (mode == null || !"MAIN".equals(mode.toString())) {
                return;
            }

            Object rawTiles = axial$AxialConfigScreenWaypointsMixin$getTiles();
            if (!(rawTiles instanceof List<?> tiles)) {
                return;
            }

            Object anchorTile = null;
            for (Object tile : tiles) {
                String label = axial$AxialConfigScreenWaypointsMixin$getTileLabel(tile);
                if ("WAYPOINTS".equals(label)) {
                    return;
                }
                if ("CROSSHAIR".equals(label)) {
                    anchorTile = tile;
                }
            }

            if (anchorTile == null) {
                for (Object tile : tiles) {
                    if ("TITLE OVERLAY".equals(axial$AxialConfigScreenWaypointsMixin$getTileLabel(tile))) {
                        anchorTile = tile;
                        break;
                    }
                }
            }

            if (anchorTile == null) {
                return;
            }

            axial$AxialConfigScreenWaypointsMixin$addActionTile(
                    axial$AxialConfigScreenWaypointsMixin$getTileX(anchorTile),
                    axial$AxialConfigScreenWaypointsMixin$getTileY(anchorTile) + 30,
                    "WAYPOINTS",
                    () -> MinecraftClient.getInstance().setScreen(new WaypointSettingsScreen((Screen) (Object) this))
            );
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // Keep the base menu usable if AxialUtils changes its private layout API.
        }
    }

    private Object axial$AxialConfigScreenWaypointsMixin$getMode() throws ReflectiveOperationException {
        if (axial_cosmetics$modeField == null) {
            axial_cosmetics$modeField = this.getClass().getDeclaredField("mode");
            axial_cosmetics$modeField.setAccessible(true);
        }
        return axial_cosmetics$modeField.get(this);
    }

    private Object axial$AxialConfigScreenWaypointsMixin$getTiles() throws ReflectiveOperationException {
        if (axial_cosmetics$tilesField == null) {
            axial_cosmetics$tilesField = this.getClass().getDeclaredField("tiles");
            axial_cosmetics$tilesField.setAccessible(true);
        }
        return axial_cosmetics$tilesField.get(this);
    }

    private static String axial$AxialConfigScreenWaypointsMixin$getTileLabel(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileLabelField == null) {
            axial_cosmetics$tileLabelField = tile.getClass().getDeclaredField("label");
            axial_cosmetics$tileLabelField.setAccessible(true);
        }
        return (String) axial_cosmetics$tileLabelField.get(tile);
    }

    private static int axial$AxialConfigScreenWaypointsMixin$getTileX(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileXField == null) {
            axial_cosmetics$tileXField = tile.getClass().getDeclaredField("x");
            axial_cosmetics$tileXField.setAccessible(true);
        }
        return axial_cosmetics$tileXField.getInt(tile);
    }

    private static int axial$AxialConfigScreenWaypointsMixin$getTileY(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileYField == null) {
            axial_cosmetics$tileYField = tile.getClass().getDeclaredField("y");
            axial_cosmetics$tileYField.setAccessible(true);
        }
        return axial_cosmetics$tileYField.getInt(tile);
    }

    private void axial$AxialConfigScreenWaypointsMixin$addActionTile(int x, int y, String label, Runnable action) throws ReflectiveOperationException {
        if (axial$AxialConfigScreenWaypointsMixin$addActionTileMethod == null) {
            Class<?> booleanSupplierClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanSupplier");
            axial$AxialConfigScreenWaypointsMixin$addActionTileMethod = this.getClass().getDeclaredMethod(
                    "addActionTile", int.class, int.class, String.class, Runnable.class, booleanSupplierClass
            );
            axial$AxialConfigScreenWaypointsMixin$addActionTileMethod.setAccessible(true);
        }
        axial$AxialConfigScreenWaypointsMixin$addActionTileMethod.invoke(this, x, y, label, action, null);
    }
}
