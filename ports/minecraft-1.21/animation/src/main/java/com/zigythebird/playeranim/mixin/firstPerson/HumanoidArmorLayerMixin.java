package com.zigythebird.playeranim.mixin.firstPerson;

import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
public class HumanoidArmorLayerMixin {
    @Inject(method="renderArmor",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/feature/ArmorFeatureRenderer;renderArmorParts(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/model/BipedEntityModel;ILnet/minecraft/util/Identifier;)V"),cancellable=true)
    private void playerAnimLib$firstPersonArmor(MatrixStack matrices,VertexConsumerProvider vertices,LivingEntity player,EquipmentSlot slot,int light,BipedEntityModel<?> model,CallbackInfo ci) {
        if(player instanceof IAvatarAnimationState state&&state.playerAnimLib$isFirstPersonPass()) {
            var config=state.playerAnimLib$getAnimManager().getFirstPersonConfiguration();
            model.head.visible=false;model.hat.visible=false;model.body.visible=false;model.leftLeg.visible=false;model.rightLeg.visible=false;
            if(slot==EquipmentSlot.CHEST&&config.isShowArmor()){model.rightArm.visible=config.isShowRightArm();model.leftArm.visible=config.isShowLeftArm();}
            else ci.cancel();
        }
    }
}
