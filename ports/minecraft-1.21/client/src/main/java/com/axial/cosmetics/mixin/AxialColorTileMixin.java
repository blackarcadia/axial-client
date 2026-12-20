package com.axial.cosmetics.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.IntConsumer;

@Mixin(
        targets = {
                "org.axial.axialutils.client.AxialConfigScreen$OptionRow",
                "org.axial.axialutils.client.HudColorSettingsScreen$ColorTile",
                "org.axial.axialutils.client.SatchelHelperColorSettingsScreen$ColorTile"
        },
        remap = false
)
public abstract class AxialColorTileMixin {

    @Inject(method = "activate", at = @At("HEAD"), cancellable = true, remap = false)
    private void axial$AxialColorTileMixin$openColorPickerScreen(CallbackInfo ci) {
        try {
            Object colorGetter = axial$AxialColorTileMixin$getOptionalField("colorGetter");
            Object colorSetter = axial$AxialColorTileMixin$getOptionalField("colorSetter");
            if (colorGetter == null && !axial$AxialColorTileMixin$hasField("colorGetter")) {
                colorGetter = axial$AxialColorTileMixin$getOptionalField("getter");
            }
            if (colorSetter == null && !axial$AxialColorTileMixin$hasField("colorSetter")) {
                colorSetter = axial$AxialColorTileMixin$getOptionalField("setter");
            }
            if (colorGetter == null || colorSetter == null) {
                return;
            }

            Object screen = axial$AxialColorTileMixin$getField("this$0");
            if (!(screen instanceof Screen parent)) {
                return;
            }

            String label = (String) axial$AxialColorTileMixin$getField("label");
            int color = axial$AxialColorTileMixin$getColor(colorGetter);
            Object resolvedColorSetter = colorSetter;
            IntConsumer onChange = value -> axial$AxialColorTileMixin$setColor(resolvedColorSetter, value);
            MinecraftClient.getInstance().setScreen(new com.axial.cosmetics.client.CrosshairColorPickerScreen(parent, label, color, onChange, AxialConfigManager::save));
            ci.cancel();
        } catch (ReflectiveOperationException | ClassCastException | IllegalArgumentException ignored) {
            // Keep the base behavior if axialutils internals change.
        }
    }

    @Unique
    private Object axial$AxialColorTileMixin$getField(String name) throws ReflectiveOperationException {
        Field field = this.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(this);
    }

    @Unique
    private Object axial$AxialColorTileMixin$getOptionalField(String name) throws ReflectiveOperationException {
        if (!axial$AxialColorTileMixin$hasField(name)) {
            return null;
        }
        return axial$AxialColorTileMixin$getField(name);
    }

    @Unique
    private boolean axial$AxialColorTileMixin$hasField(String name) {
        try {
            this.getClass().getDeclaredField(name);
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        }
    }

    @Unique
    private int axial$AxialColorTileMixin$getColor(Object colorGetter) throws ReflectiveOperationException {
        Method method = colorGetter.getClass().getDeclaredMethod("get");
        method.setAccessible(true);
        return (Integer) method.invoke(colorGetter);
    }

    @Unique
    private static void axial$AxialColorTileMixin$setColor(Object colorSetter, int value) {
        try {
            Method method = colorSetter.getClass().getDeclaredMethod("set", int.class);
            method.setAccessible(true);
            method.invoke(colorSetter, value);
            AxialConfigManager.save();
        } catch (ReflectiveOperationException ignored) {
            // Ignore failed live updates rather than crashing the screen.
        }
    }
}
