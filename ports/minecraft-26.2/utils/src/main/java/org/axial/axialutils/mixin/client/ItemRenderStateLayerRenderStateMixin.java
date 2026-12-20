/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.ContrabandHighlightState;
import org.axial.axialutils.client.ContrabandStackCarrier;
import org.axial.axialutils.client.ItemRenderStateAccessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(ItemStackRenderState.LayerRenderState.class)
abstract class ItemRenderStateLayerRenderStateMixin {
    @Shadow
    @Final
    private List<BakedQuad> quads;
    @Shadow
    private ItemStackRenderState.FoilType foilType;
    @Shadow
    private ItemStackRenderState this$0;

    ItemRenderStateLayerRenderStateMixin() {
    }

    @Inject(method={"setFoilType"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$forceContrabandGlint(ItemStackRenderState.FoilType glint, CallbackInfo ci) {
        ItemStack stack = ((ContrabandStackCarrier)this.this$0).axialutils$getContrabandStack();
        if (!ContrabandHighlightState.isContraband(stack) || glint != ItemStackRenderState.FoilType.NONE) {
            return;
        }
        this.foilType = ItemStackRenderState.FoilType.STANDARD;
        ci.cancel();
    }

    @Inject(method={"submit"}, at={@At(value="TAIL")})
    private void axialutils$renderContrabandOverlay(PoseStack matrices, SubmitNodeCollector queue, int light, int overlay, int unused, CallbackInfo ci) {
        ItemStack stack = ((ContrabandStackCarrier)this.this$0).axialutils$getContrabandStack();
        int overlayColor = ContrabandHighlightState.getContrabandOverlayColor(stack);
        if (overlayColor == 0 || this.quads.isEmpty()) {
            return;
        }
        ItemRenderStateAccessor accessor = (ItemRenderStateAccessor)this.this$0;
        int strongOverlayColor = overlayColor & 0xFFFFFF | 0xE0000000;
        int softOverlayColor = overlayColor & 0xFFFFFF | 0xAA000000;
        ArrayList<BakedQuad> overlayQuads = new ArrayList<BakedQuad>(this.quads.size());
        for (BakedQuad quad : this.quads) {
            overlayQuads.add(ItemRenderStateLayerRenderStateMixin.axialutils$copyWithTintIndex(quad, 0));
        }
        int[] strongOverlayTints = new int[]{strongOverlayColor};
        int[] softOverlayTints = new int[]{softOverlayColor};
        matrices.pushPose();
        matrices.scale(1.1f, 1.1f, 1.1f);
        queue.submitItem(matrices, accessor.axialutils$getDisplayContext(), light, overlay, 0, strongOverlayTints, overlayQuads, ItemStackRenderState.FoilType.STANDARD);
        matrices.scale(0.965f, 0.965f, 0.965f);
        queue.submitItem(matrices, accessor.axialutils$getDisplayContext(), light, overlay, 0, softOverlayTints, overlayQuads, ItemStackRenderState.FoilType.STANDARD);
        matrices.popPose();
    }

    private static BakedQuad axialutils$copyWithTintIndex(BakedQuad quad, int tintIndex) {
        var material = quad.materialInfo();
        var overlayMaterial = new BakedQuad.MaterialInfo(material.sprite(), material.layer(),
                RenderTypes.glintTranslucent(), tintIndex, material.shade(), material.lightEmission());
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                quad.direction(), overlayMaterial);
    }
}
