package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ShadowArmorGlint;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.*;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererShadowGlintMixin {
    @WrapMethod(method="renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V")
    private void axial$specialGlint(ItemStack stack,ModelTransformationMode mode,boolean leftHanded,MatrixStack matrices,VertexConsumerProvider vertices,int light,int overlay,BakedModel model,Operation<Void> original) {
        original.call(stack,mode,leftHanded,matrices,ShadowArmorGlint.consumers(vertices,ShadowArmorGlint.type(stack)),light,overlay,model);
    }
    @ModifyExpressionValue(method="renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",at=@At(value="INVOKE",target="Lnet/minecraft/item/ItemStack;hasGlint()Z"))
    private boolean axial$enableSpecialGlint(boolean original,@Local(argsOnly=true) ItemStack stack){return original||ShadowArmorGlint.matches(stack);}
}
