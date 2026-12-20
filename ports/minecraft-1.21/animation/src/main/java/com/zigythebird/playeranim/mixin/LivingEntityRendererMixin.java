package com.zigythebird.playeranim.mixin;

import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method="render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/LivingEntityRenderer;scale(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/util/math/MatrixStack;F)V"))
    private void playerAnimLib$bodyTransform(LivingEntity entity,float yaw,float tickDelta,MatrixStack matrices,VertexConsumerProvider vertices,int light,CallbackInfo ci) {
        if(!(entity instanceof IAvatarAnimationState state))return;
        var animation=state.playerAnimLib$getAnimManager();if(animation==null||!animation.isActive())return;
        animation.handleAnimations(tickDelta,false,state.playerAnimLib$isFirstPersonPass());
        matrices.scale(-1,-1,1);
        if(state.playerAnimLib$isFirstPersonPass()) {
            float eye=entity.getStandingEyeHeight();matrices.translate(0,eye,0);
            if(animation.isFirstPersonFollowsCamera()) {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.wrapDegrees(entity.headYaw-entity.bodyYaw)));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-entity.getPitch(tickDelta)));
            }
            matrices.translate(0,-eye,0);
        }
        var body=animation.get3DTransform(new PlayerAnimBone("body"));
        matrices.translate(-body.getPosX()/16f,body.getPosY()/16f+.75,body.getPosZ()/16f);
        body.rotX*=-1;body.rotY*=-1;RenderUtil.rotateMatrixAroundBone(matrices,body);
        matrices.scale(body.getScaleX(),body.getScaleY(),body.getScaleZ());
        matrices.translate(0,-.75,0);matrices.scale(-1,-1,1);
    }
}
