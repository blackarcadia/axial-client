/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={GuiRenderState.class})
abstract class GuiRenderStateMixin {
    GuiRenderStateMixin() {
    }

    @Inject(method={"blurBeforeThisStratum"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$ignoreDuplicateBlurCalls(CallbackInfo ci) {
        ci.cancel();
    }
}

