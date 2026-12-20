package com.zigythebird.playeranim.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.zigythebird.playeranim.accessors.IAnimatedAvatar;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemFeatureRenderer.class)
public class ItemInHandLayerMixin {
    @Inject(method="renderItem",at=@At(value="INVOKE",target="Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V",ordinal=0))
    private void playerAnimLib$position(LivingEntity player,ItemStack stack,ModelTransformationMode mode,Arm arm,MatrixStack matrices,VertexConsumerProvider vertices,int light,CallbackInfo ci,@Share("pal$item") LocalRef<PlayerAnimBone> selected) {
        if(player instanceof IAnimatedAvatar animated&&animated.playerAnimLib$getAnimManager().isActive()) {
            var bone=animated.playerAnimLib$getAnimManager().get3DTransform(new PlayerAnimBone(arm==Arm.LEFT?"left_item":"right_item"));selected.set(bone);
            matrices.translate(bone.getPosX()/16f,-bone.getPosY()/16f,bone.getPosZ()/16f);
        }
    }
    @Inject(method="renderItem",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void playerAnimLib$rotation(LivingEntity player,ItemStack stack,ModelTransformationMode mode,Arm arm,MatrixStack matrices,VertexConsumerProvider vertices,int light,CallbackInfo ci,@Share("pal$item") LocalRef<PlayerAnimBone> selected) {
        var bone=selected.get();if(bone==null)return;
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(-bone.getRotY()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(-bone.getRotZ()));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(-bone.getRotX()));
        matrices.scale(bone.getScaleX(),bone.getScaleY(),bone.getScaleZ());
    }
}
