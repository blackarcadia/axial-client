package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ChunkBordersSettingsScreen;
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
public abstract class AxialConfigScreenChunkBordersMixin {
    private static Field axial_cosmetics$modeField;
    private static Field axial_cosmetics$tilesField;
    private static Field axial_cosmetics$tileLabelField;
    private static Field axial_cosmetics$tileXField;
    private static Field axial_cosmetics$tileYField;
    private static Method axial$AxialConfigScreenChunkBordersMixin$addActionTileMethod;

    @Inject(method = "rebuildLayout", at = @At("RETURN"), remap = false, order = 920)
    private void axial$AxialConfigScreenChunkBordersMixin$addChunkBordersButton(CallbackInfo ci) {
        try {
            Object mode = axial$AxialConfigScreenChunkBordersMixin$getMode();
            if (mode == null || !"MAIN".equals(mode.toString())) {
                return;
            }

            Object rawTiles = axial$AxialConfigScreenChunkBordersMixin$getTiles();
            if (!(rawTiles instanceof List<?> tiles)) {
                return;
            }

            Object scoreBoardTile = null;
            Object worldBorderTile = null;
            for (Object tile : tiles) {
                String label = axial$AxialConfigScreenChunkBordersMixin$getTileLabel(tile);
                if ("CHUNK BORDERS".equals(label)) {
                    return;
                }
                if ("SCOREBOARD".equals(label)) {
                    scoreBoardTile = tile;
                } else if ("WORLD BORDER".equals(label)) {
                    worldBorderTile = tile;
                }
            }

            Object anchorTile = scoreBoardTile != null ? scoreBoardTile : worldBorderTile;
            if (anchorTile == null) {
                return;
            }

            int x = scoreBoardTile != null ? axial$AxialConfigScreenChunkBordersMixin$getTileX(scoreBoardTile) + 308 : axial$AxialConfigScreenChunkBordersMixin$getTileX(worldBorderTile) + 154;
            int y = axial$AxialConfigScreenChunkBordersMixin$getTileY(anchorTile);
            axial$AxialConfigScreenChunkBordersMixin$addActionTile(x, y, "CHUNK BORDERS", () -> MinecraftClient.getInstance().setScreen(new ChunkBordersSettingsScreen((Screen) (Object) this)));
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // Leave the upstream menu unchanged if its private layout details change.
        }
    }

    private Object axial$AxialConfigScreenChunkBordersMixin$getMode() throws ReflectiveOperationException {
        if (axial_cosmetics$modeField == null) {
            axial_cosmetics$modeField = this.getClass().getDeclaredField("mode");
            axial_cosmetics$modeField.setAccessible(true);
        }
        return axial_cosmetics$modeField.get(this);
    }

    private Object axial$AxialConfigScreenChunkBordersMixin$getTiles() throws ReflectiveOperationException {
        if (axial_cosmetics$tilesField == null) {
            axial_cosmetics$tilesField = this.getClass().getDeclaredField("tiles");
            axial_cosmetics$tilesField.setAccessible(true);
        }
        return axial_cosmetics$tilesField.get(this);
    }

    private static String axial$AxialConfigScreenChunkBordersMixin$getTileLabel(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileLabelField == null) {
            axial_cosmetics$tileLabelField = tile.getClass().getDeclaredField("label");
            axial_cosmetics$tileLabelField.setAccessible(true);
        }
        return (String) axial_cosmetics$tileLabelField.get(tile);
    }

    private static int axial$AxialConfigScreenChunkBordersMixin$getTileX(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileXField == null) {
            axial_cosmetics$tileXField = tile.getClass().getDeclaredField("x");
            axial_cosmetics$tileXField.setAccessible(true);
        }
        return axial_cosmetics$tileXField.getInt(tile);
    }

    private static int axial$AxialConfigScreenChunkBordersMixin$getTileY(Object tile) throws ReflectiveOperationException {
        if (axial_cosmetics$tileYField == null) {
            axial_cosmetics$tileYField = tile.getClass().getDeclaredField("y");
            axial_cosmetics$tileYField.setAccessible(true);
        }
        return axial_cosmetics$tileYField.getInt(tile);
    }

    private void axial$AxialConfigScreenChunkBordersMixin$addActionTile(int x, int y, String label, Runnable action) throws ReflectiveOperationException {
        if (axial$AxialConfigScreenChunkBordersMixin$addActionTileMethod == null) {
            Class<?> booleanSupplierClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanSupplier");
            axial$AxialConfigScreenChunkBordersMixin$addActionTileMethod = this.getClass().getDeclaredMethod("addActionTile", int.class, int.class, String.class, Runnable.class, booleanSupplierClass);
            axial$AxialConfigScreenChunkBordersMixin$addActionTileMethod.setAccessible(true);
        }
        axial$AxialConfigScreenChunkBordersMixin$addActionTileMethod.invoke(this, x, y, label, action, null);
    }
}
