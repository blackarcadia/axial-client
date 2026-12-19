/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.ContrabandHighlightState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={GuiGraphicsExtractor.class})
abstract class ContrabandItemOverlayMixin {
    private static final int OVERLAY_SIZE = 16;

    ContrabandItemOverlayMixin() {
    }

    @Inject(method={"item"}, at={@At(value="RETURN")})
    private void axialutils$overlayContrabandItem(ItemStack stack, int x, int y, CallbackInfo ci) {
        int overlayColor = ContrabandHighlightState.getContrabandOverlayColor(stack);
        if (overlayColor == 0) {
            return;
        }
        ((GuiGraphicsExtractor)(Object)this).fill(x, y, x + 16, y + 16, overlayColor);
    }
}
