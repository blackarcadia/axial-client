/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(targets={"com/axial/cosmetics/client/CosmeticMenuScreen"})
abstract class AxialCosmeticsMenuScreenMixin {
    AxialCosmeticsMenuScreenMixin() {
    }

    @Inject(method={"renderBlurredBackground"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$skipDoubleBlurBackground(GuiGraphicsExtractor context, CallbackInfo ci) {
        ci.cancel();
    }
}

