package com.zigythebird.playeranim.mixin.firstPerson;

import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemFeatureRenderer.class)
public class ItemInHandLayerMixin {
    @Inject(method="renderItem",at=@At("HEAD"),cancellable=true)
    private void playerAnimLib$hideDisabledItem(LivingEntity player,ItemStack stack,ModelTransformationMode mode,Arm arm,MatrixStack matrices,VertexConsumerProvider vertices,int light,CallbackInfo ci) {
        if(player instanceof IAvatarAnimationState state&&state.playerAnimLib$isFirstPersonPass()) {
            var config=state.playerAnimLib$getAnimManager().getFirstPersonConfiguration();
            if(arm==Arm.LEFT?!config.isShowLeftItem():!config.isShowRightItem())ci.cancel();
        }
    }
}
