package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticItem;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.RenderPassInfo;

@Mixin(
        targets = "org.axial.axialutils.client.cosmetics.ArmorCosmeticGeoRenderer",
        remap = false
)
public abstract class ArmorCosmeticGeoRendererMixin {

    // This renderer replaces captureDefaultRenderState without calling its superclass.
    @Inject(method = "captureDefaultRenderState(Lorg/axial/axialutils/client/cosmetics/ArmorCosmeticItem;Lcom/geckolib/renderer/GeoArmorRenderer$RenderData;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("RETURN"), remap = true)
    private void axial$captureShadow(ArmorCosmeticItem item, GeoArmorRenderer.RenderData data,
            AvatarRenderState state, float partialTick, CallbackInfo ci) {
        ((GeoRenderState) state).addGeckolibData(ShadowArmorGlint.GEO_TYPE, ShadowArmorGlint.type(data.itemStack()));
    }

    /**
     * Full-model cosmetics replace GeoArmorRenderer#submitRenderTasks, so the
     * redirect in GeoArmorGlintMixin is not reached for them.
     */
    @Redirect(
            method = "submitRenderTasks",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V",
                    remap = true
            ),
            remap = false
    )
    private void axial$submitFullModelWithGlint(
            OrderedSubmitNodeCollector queue,
            PoseStack matrices,
            RenderType baseLayer,
            SubmitNodeCollector.CustomGeometryRenderer renderer,
            RenderPassInfo<?> renderPassInfo,
            OrderedSubmitNodeCollector renderTasks,
            RenderType renderType
    ) {
        queue.submitCustomGeometry(matrices, baseLayer, renderer);

        ShadowArmorGlint.GlintType specialType = renderPassInfo.getOrDefaultGeckolibData(ShadowArmorGlint.GEO_TYPE, null);
        if (specialType == null && !renderPassInfo.getOrDefaultGeckolibData(DataTickets.HAS_GLINT, false)) {
            return;
        }

        // Use the same view offset and texture transform as vanilla worn armor.
        queue.submitCustomGeometry(matrices, specialType != null ? ShadowArmorGlint.armorLayer(specialType) : RenderTypes.armorEntityGlint(), renderer);
    }
}
