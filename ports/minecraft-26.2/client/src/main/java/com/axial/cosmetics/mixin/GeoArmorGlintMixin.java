package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.GeoArmorRenderer;


@Mixin(
        targets = "com.geckolib.renderer.GeoArmorRenderer",
        remap = false
)
public abstract class GeoArmorGlintMixin {

    @Inject(method = "captureDefaultRenderState(Lnet/minecraft/world/item/Item;Lcom/geckolib/renderer/GeoArmorRenderer$RenderData;Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;F)V",
            at = @At("RETURN"), remap = true)
    private void axial$captureShadow(Item item, GeoArmorRenderer.RenderData data,
            HumanoidRenderState state, float partialTick, CallbackInfo ci) {
        ((GeoRenderState) state).addGeckolibData(ShadowArmorGlint.GEO_TYPE, ShadowArmorGlint.type(data.itemStack()));
    }

    @Redirect(
            method = "submitRenderTasks",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V",
                    remap = true
            ),
            remap = false
    )
    private void axial$submitWithGlint(
            OrderedSubmitNodeCollector queue,
            PoseStack matrices,
            RenderType baseLayer,
            SubmitNodeCollector.CustomGeometryRenderer renderer,
            RenderPassInfo<?> renderPassInfo,
            OrderedSubmitNodeCollector renderTasks,
            RenderType renderType
    ) {
        // Normal GEO render
        queue.submitCustomGeometry(matrices, baseLayer, renderer);

        // Shadow armor always gets its fixed glint; other items use their normal glint flag.
        boolean hasGlint = renderPassInfo.getOrDefaultGeckolibData(
                DataTickets.HAS_GLINT,
                false
        );

        ShadowArmorGlint.GlintType specialType = renderPassInfo.getOrDefaultGeckolibData(ShadowArmorGlint.GEO_TYPE, null);
        if (!hasGlint && specialType == null) {
            return;
        }

        // Match the armor base layer's view offset. The held-item entity glint
        // lacks this offset and fails the equal-depth test on worn armor.
        queue.submitCustomGeometry(matrices, specialType != null ? ShadowArmorGlint.armorLayer(specialType) : RenderTypes.armorEntityGlint(), renderer);
    }
}
