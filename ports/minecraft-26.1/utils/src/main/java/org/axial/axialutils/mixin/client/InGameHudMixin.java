/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import org.axial.axialutils.client.MiningHudDataTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={Gui.class})
abstract class InGameHudMixin {
    InGameHudMixin() {
    }

    @Inject(method={"setOverlayMessage"}, at={@At(value="TAIL")})
    private void axialutils$captureOverlayMessage(Component message, boolean tinted, CallbackInfo ci) {
        MiningHudDataTracker.onOverlayMessage(message);
    }
}

