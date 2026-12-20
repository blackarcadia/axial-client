package org.axial.axialutils.client.cosmetics;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.*;

/** The 1.21 renderer passes the entity directly rather than a detached render state. */
public final class ArmorCosmeticFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    public ArmorCosmeticFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) { super(context); }
    @Override public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light, AbstractClientPlayerEntity player,
            float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if(player.isInvisible()) return;
        for(EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}) {
            var stack=player.getEquippedStack(slot);
            ArmorCosmeticRegistry.find(stack,slot).ifPresent(definition -> definition.renderer().render(matrices,vertices,light,player,tickDelta,getContextModel(),stack));
        }
    }
    public static void register(EntityType<? extends LivingEntity> type, LivingEntityRenderer<?,?> renderer, RegistrationHelper helper, EntityRendererFactory.Context context) {
        if(type==EntityType.PLAYER && renderer instanceof PlayerEntityRenderer player) helper.register(new ArmorCosmeticFeatureRenderer(player));
    }
}
