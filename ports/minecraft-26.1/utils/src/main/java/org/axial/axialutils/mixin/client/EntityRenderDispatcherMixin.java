/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={ItemEntityRenderer.class})
abstract class EntityRenderDispatcherMixin {
    EntityRenderDispatcherMixin() {
    }

    @Inject(method={"submit"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$hideDroppedItemRendering(ItemEntityRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState, CallbackInfo ci) {
        if (!Boolean.TRUE.equals(AxialConfigManager.get().showEntityRendering)) {
            ci.cancel();
        }
    }
}

