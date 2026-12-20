package org.axial.axialutils.mixin.client;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WorldRenderer;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class WorldBorderRenderingMixin {
    @Inject(method="renderWorldBorder",at=@At("HEAD"),cancellable=true)
    private void axialutils$hideVanillaWorldBorder(Camera camera,CallbackInfo ci) {
        if(Boolean.TRUE.equals(AxialConfigManager.get().showWorldBorderOverlay)) ci.cancel();
    }
}
