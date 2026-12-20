/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry;

@Environment(value=EnvType.CLIENT)
public final class ArmorCosmeticFeatureRenderer
extends RenderLayer<AvatarRenderState, PlayerModel> {
    public ArmorCosmeticFeatureRenderer(RenderLayerParent<AvatarRenderState, PlayerModel> context) {
        super(context);
    }

    public void submit(PoseStack matrices, SubmitNodeCollector queue, int light, AvatarRenderState state, float limbAngle, float limbDistance) {
        float partialTick = state.getPartialTick();
        this.renderSlot(matrices, queue, light, state, partialTick, EquipmentSlot.HEAD, state.headEquipment);
        this.renderSlot(matrices, queue, light, state, partialTick, EquipmentSlot.CHEST, state.chestEquipment);
        this.renderSlot(matrices, queue, light, state, partialTick, EquipmentSlot.LEGS, state.legsEquipment);
        this.renderSlot(matrices, queue, light, state, partialTick, EquipmentSlot.FEET, state.feetEquipment);
    }

    public static void register(EntityType<? extends LivingEntity> entityType, LivingEntityRenderer<?, ?, ?> entityRenderer, LivingEntityRenderLayerRegistrationCallback.RegistrationHelper registrationHelper, EntityRendererProvider.Context context) {
        if (entityType != net.minecraft.world.entity.EntityTypes.PLAYER || !(entityRenderer instanceof AvatarRenderer)) {
            return;
        }
        AvatarRenderer playerRenderer = (AvatarRenderer)entityRenderer;
        registrationHelper.register((RenderLayer)new ArmorCosmeticFeatureRenderer((RenderLayerParent<AvatarRenderState, PlayerModel>)playerRenderer));
    }

    private void renderSlot(PoseStack matrices, SubmitNodeCollector queue, int light, AvatarRenderState state, float partialTick, EquipmentSlot slot, ItemStack stack) {
        ArmorCosmeticRegistry.find(stack, slot).ifPresent(definition -> definition.renderer().render(matrices, queue, light, state, partialTick, (PlayerModel)this.getParentModel(), stack));
    }
}
