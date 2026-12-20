package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ItemScalerConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HeldItemRenderer.class)
public abstract class ItemInHandRendererItemScalerMixin {
    @WrapOperation(method="renderFirstPersonItem",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void axial$itemScale(HeldItemRenderer renderer,LivingEntity player,ItemStack stack,ModelTransformationMode mode,boolean left,MatrixStack matrices,VertexConsumerProvider vertices,int light,Operation<Void> original) {
        float scale=stack==player.getMainHandStack()?ItemScalerConfig.mainHandScale():ItemScalerConfig.offHandScale();
        matrices.push();
        try{matrices.scale(scale,scale,scale);original.call(renderer,player,stack,mode,left,matrices,vertices,light);}finally{matrices.pop();}
    }
}
