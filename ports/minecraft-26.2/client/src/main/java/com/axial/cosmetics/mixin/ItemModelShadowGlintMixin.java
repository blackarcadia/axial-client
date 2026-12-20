package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelShadowGlintMixin {
    @WrapOperation(method = "appendItemLayers", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/renderer/item/ItemModel;update(Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/renderer/item/ItemModelResolver;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/world/entity/ItemOwner;I)V"))
    private void axial$markShadowLayers(ItemModel model, ItemStackRenderState state, ItemStack stack,
            ItemModelResolver manager, ItemDisplayContext context, ClientLevel world,
            ItemOwner holder, int seed, Operation<Void> original) {
        ItemRenderStateAccessor access = (ItemRenderStateAccessor) state;
        int firstLayer = access.axial$getLayerCount();
        original.call(model, state, stack, manager, context, world, holder, seed);
        ShadowArmorGlint.GlintType specialType = ShadowArmorGlint.type(stack);
        if (specialType == null) return;
        // Include the override in the GUI item-atlas cache key.
        state.appendModelIdentityElement("axial:special_set_glint_" + specialType.name().toLowerCase());
        for (int i = firstLayer; i < access.axial$getLayerCount(); i++) {
            ItemStackRenderState.LayerRenderState layer = access.axial$getLayers()[i];
            var quads=((ItemLayerRenderStateAccessor) layer).axial$getQuads();
            quads.replaceAll(quad -> {
                var material=quad.materialInfo();
                var marked=new net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo(
                        material.sprite(),material.layer(),ShadowArmorGlint.variant(material.itemRenderType(),specialType),
                        material.tintIndex(),material.shade(),material.lightEmission());
                return new net.minecraft.client.resources.model.geometry.BakedQuad(
                        quad.position0(),quad.position1(),quad.position2(),quad.position3(),
                        quad.packedUV0(),quad.packedUV1(),quad.packedUV2(),quad.packedUV3(),quad.direction(),marked);
            });
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
        }
    }
}
