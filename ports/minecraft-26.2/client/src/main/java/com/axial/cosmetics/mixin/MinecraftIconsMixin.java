package com.axial.cosmetics.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mojang.blaze3d.platform.IconSet;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;

@Mixin(IconSet.class)
public abstract class MinecraftIconsMixin {
    private static final String AXIAL_ICON_ROOT = "/assets/axial_cosmetics/icons/";

    @Inject(method = "getFile", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$useAxialIcon(PackResources resourcePack, String fileName, CallbackInfoReturnable<IoSupplier<InputStream>> cir) {
        String resourcePath = AXIAL_ICON_ROOT + fileName;
        cir.setReturnValue(() -> {
            InputStream stream = MinecraftIconsMixin.class.getResourceAsStream(resourcePath);
            if (stream == null) {
                throw new FileNotFoundException(resourcePath);
            }
            return stream;
        });
    }
}
