package org.axial.axialutils.mixin.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.*;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
abstract class ArmorFeatureRendererMixin {
    @Inject(method="renderArmor",at=@At("HEAD"),cancellable=true)
    private void axialutils$hideVanillaArmor(MatrixStack matrices,VertexConsumerProvider vertices,LivingEntity entity,
            EquipmentSlot slot,int light,BipedEntityModel<?> model,CallbackInfo ci) {
        if((slot==EquipmentSlot.FEET||slot==EquipmentSlot.HEAD)&&ArmorCosmeticRegistry.find(entity.getEquippedStack(slot),slot).isPresent()) ci.cancel();
    }
}
