package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ArmorFeatureRenderer.class)
public abstract class EquipmentShadowGlintMixin {
    @WrapMethod(method="renderArmor")
    private void axial$armorGlint(MatrixStack matrices,VertexConsumerProvider vertices,LivingEntity player,EquipmentSlot slot,int light,BipedEntityModel<?> model,Operation<Void> original) {
        original.call(matrices,ShadowArmorGlint.consumers(vertices,ShadowArmorGlint.type(player.getEquippedStack(slot))),player,slot,light,model);
    }
    @ModifyExpressionValue(method="renderArmor",at=@At(value="INVOKE",target="Lnet/minecraft/item/ItemStack;hasGlint()Z"))
    private boolean axial$enableSpecialGlint(boolean original,@Local(argsOnly=true) LivingEntity player,@Local(argsOnly=true) EquipmentSlot slot){return original||ShadowArmorGlint.matches(player.getEquippedStack(slot));}
}
