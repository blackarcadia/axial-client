package com.zigythebird.playeranim.mixin;

import com.zigythebird.playeranim.accessors.IAnimatedAvatar;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ElytraFeatureRenderer.class)
public abstract class ElytraLayerMixin extends FeatureRenderer<LivingEntity,EntityModel<LivingEntity>> {
    protected ElytraLayerMixin(FeatureRendererContext<LivingEntity,EntityModel<LivingEntity>> context){super(context);}
    @Inject(method="render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/model/ElytraEntityModel;setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V"))
    private void playerAnimLib$followBody(MatrixStack matrices,VertexConsumerProvider vertices,int light,LivingEntity player,float a,float b,float delta,float age,float yaw,float pitch,CallbackInfo ci) {
        if(!(player instanceof IAnimatedAvatar animated)||!animated.playerAnimLib$getAnimManager().isActive())return;
        var manager=animated.playerAnimLib$getAnimManager();
        if(getContextModel() instanceof PlayerEntityModel<?> model)model.body.rotate(matrices);
        matrices.translate(0,0,.125);
        var bone=manager.get3DTransform(new PlayerAnimBone("elytra"));bone.applyOtherBone(manager.get3DTransform(new PlayerAnimBone("cape")));bone.positionY*=-1;
        RenderUtil.translateMatrixToBone(matrices,bone);matrices.translate(0,0,-.125);
    }
}
