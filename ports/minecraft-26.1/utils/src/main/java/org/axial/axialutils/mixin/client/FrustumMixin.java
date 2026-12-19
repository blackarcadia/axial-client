/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import org.axial.axialutils.client.AxialUtilsClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={Frustum.class})
abstract class FrustumMixin {
    FrustumMixin() {
    }

    @Inject(method={"isVisible"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$hideBoxesOutsideWorldBorder(AABB box, CallbackInfoReturnable<Boolean> cir) {
        if (!AxialUtilsClient.shouldRenderInsideAxialBorder(Minecraft.getInstance(), box)) {
            cir.setReturnValue(false);
        }
    }
}

