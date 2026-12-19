/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.world.phys.Vec3;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={WorldBorderRenderer.class})
abstract class WorldBorderRenderingMixin {
    WorldBorderRenderingMixin() {
    }

    @Inject(method={"render"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$hideVanillaWorldBorder(WorldBorderRenderState state, Vec3 cameraPos, double viewDistanceBlocks, double farPlaneDistance, CallbackInfo ci) {
        if (Boolean.TRUE.equals(AxialConfigManager.get().showWorldBorderOverlay)) {
            ci.cancel();
        }
    }
}

