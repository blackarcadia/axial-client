package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CrosshairColorPickerScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.IntConsumer;

@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenColorPickerMixin {
    @Unique
    private static Field axial_cosmetics$activeColorEditorField;

    @Redirect(
            method = "mouseClicked(Lcom/axial/compat/Click;Z)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/AxialConfigScreen$MenuTile;activate()V",
                    remap = false
            ),
            remap = false
    )
    private void axial$AxialConfigScreenColorPickerMixin$openMenuTileColorPicker(@Coerce Object tile) {
        if (axial$AxialConfigScreenColorPickerMixin$tryOpenColorPicker(tile)) {
            return;
        }
        axial$AxialConfigScreenColorPickerMixin$activateTile(tile);
    }

    @Redirect(
            method = "mouseClicked(Lcom/axial/compat/Click;Z)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/AxialConfigScreen$OptionRow;activate()V",
                    remap = false
            ),
            remap = false
    )
    private void axial$AxialConfigScreenColorPickerMixin$openOptionRowColorPicker(@Coerce Object tile) {
        if (axial$AxialConfigScreenColorPickerMixin$tryOpenColorPicker(tile)) {
            return;
        }
        axial$AxialConfigScreenColorPickerMixin$activateTile(tile);
    }

    @Unique
    private boolean axial$AxialConfigScreenColorPickerMixin$tryOpenColorPicker(Object tile) {
        try {
            String label = (String) axial$AxialConfigScreenColorPickerMixin$getLabel(tile);
            Object colorGetter = axial$AxialConfigScreenColorPickerMixin$getColorGetter(tile);
            Object colorSetter = axial$AxialConfigScreenColorPickerMixin$getColorSetter(tile);
            if (colorGetter == null || colorSetter == null) {
                return false;
            }

            int color = axial$AxialConfigScreenColorPickerMixin$getColor(colorGetter);
            Object resolvedColorSetter = colorSetter;
            IntConsumer onChange = value -> axial$AxialConfigScreenColorPickerMixin$setColor(resolvedColorSetter, value);
            axial$AxialConfigScreenColorPickerMixin$clearInlineColorEditor();
            MinecraftClient.getInstance().setScreen(
                    new CrosshairColorPickerScreen((Screen) (Object) this, label, color, onChange, AxialConfigManager::save)
            );
            return true;
        } catch (ReflectiveOperationException | ClassCastException | IllegalArgumentException ignored) {
            return false;
        }
    }

    @Unique
    private static void axial$AxialConfigScreenColorPickerMixin$activateTile(Object tile) {
        try {
            Method method = tile.getClass().getDeclaredMethod("activate");
            method.setAccessible(true);
            method.invoke(tile);
        } catch (ReflectiveOperationException ignored) {
            // Leave the click consumed if axialutils internals change.
        }
    }

    @Unique
    private static Object axial$AxialConfigScreenColorPickerMixin$getLabel(Object tile) throws ReflectiveOperationException {
        return axial$AxialConfigScreenColorPickerMixin$getField(tile, "label");
    }

    @Unique
    private static Object axial$AxialConfigScreenColorPickerMixin$getColorGetter(Object tile) throws ReflectiveOperationException {
        Object colorGetter = axial$AxialConfigScreenColorPickerMixin$getOptionalField(tile, "colorGetter");
        return colorGetter != null || axial$AxialConfigScreenColorPickerMixin$hasField(tile, "colorGetter")
                ? colorGetter
                : axial$AxialConfigScreenColorPickerMixin$getOptionalField(tile, "getter");
    }

    @Unique
    private static Object axial$AxialConfigScreenColorPickerMixin$getColorSetter(Object tile) throws ReflectiveOperationException {
        Object colorSetter = axial$AxialConfigScreenColorPickerMixin$getOptionalField(tile, "colorSetter");
        return colorSetter != null || axial$AxialConfigScreenColorPickerMixin$hasField(tile, "colorSetter")
                ? colorSetter
                : axial$AxialConfigScreenColorPickerMixin$getOptionalField(tile, "setter");
    }

    @Unique
    private static Object axial$AxialConfigScreenColorPickerMixin$getField(Object instance, String name) throws ReflectiveOperationException {
        Field field = instance.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(instance);
    }

    @Unique
    private static Object axial$AxialConfigScreenColorPickerMixin$getOptionalField(Object instance, String name) throws ReflectiveOperationException {
        if (!axial$AxialConfigScreenColorPickerMixin$hasField(instance, name)) {
            return null;
        }
        return axial$AxialConfigScreenColorPickerMixin$getField(instance, name);
    }

    @Unique
    private static boolean axial$AxialConfigScreenColorPickerMixin$hasField(Object instance, String name) {
        try {
            instance.getClass().getDeclaredField(name);
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        }
    }

    @Unique
    private static int axial$AxialConfigScreenColorPickerMixin$getColor(Object colorGetter) throws ReflectiveOperationException {
        Method method = colorGetter.getClass().getDeclaredMethod("get");
        method.setAccessible(true);
        return (Integer) method.invoke(colorGetter);
    }

    @Unique
    private static void axial$AxialConfigScreenColorPickerMixin$setColor(Object colorSetter, int value) {
        try {
            Method method = colorSetter.getClass().getDeclaredMethod("set", int.class);
            method.setAccessible(true);
            method.invoke(colorSetter, value);
            AxialConfigManager.save();
        } catch (ReflectiveOperationException ignored) {
            // Ignore failed live updates rather than crashing the screen.
        }
    }

    @Unique
    private void axial$AxialConfigScreenColorPickerMixin$clearInlineColorEditor() throws ReflectiveOperationException {
        if (axial_cosmetics$activeColorEditorField == null) {
            axial_cosmetics$activeColorEditorField = this.getClass().getDeclaredField("activeColorEditor");
            axial_cosmetics$activeColorEditorField.setAccessible(true);
        }
        axial_cosmetics$activeColorEditorField.set(this, null);
    }
}
