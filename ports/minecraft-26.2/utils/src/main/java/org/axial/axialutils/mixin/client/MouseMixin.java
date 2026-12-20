/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.axial.axialutils.client.CpsTracker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={MouseHandler.class})
abstract class MouseMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    MouseMixin() {
    }

    @Inject(method={"onButton"}, at={@At(value="TAIL")})
    private void axialutils$trackClicks(long window, MouseButtonInfo mouseInput, int action, CallbackInfo ci) {
        if (action == 1 && mouseInput.button() == 0 && this.minecraft != null && this.minecraft.gui.screen() == null && this.minecraft.player != null) {
            CpsTracker.recordClick();
        }
    }
}
