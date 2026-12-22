package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.DuckHandsFeatureRenderer;
import com.axial.cosmetics.client.BunnyHandsFeatureRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reuse vanilla's first-person arm positioning, including swing and map transforms. */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererDuckHandsMixin {
    @Inject(method="renderRightArm",at=@At("TAIL"))
    private void axial$rightDuckHand(MatrixStack matrices,VertexConsumerProvider commands,int light,
            net.minecraft.client.network.AbstractClientPlayerEntity player,CallbackInfo ci){
        var model=(PlayerEntityModel)((PlayerEntityRenderer)(Object)this).getModel();
        DuckHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,Arm.RIGHT,model.rightArm);
        BunnyHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,Arm.RIGHT,model.rightArm);
    }

    @Inject(method="renderLeftArm",at=@At("TAIL"))
    private void axial$leftDuckHand(MatrixStack matrices,VertexConsumerProvider commands,int light,
            net.minecraft.client.network.AbstractClientPlayerEntity player,CallbackInfo ci){
        var model=(PlayerEntityModel)((PlayerEntityRenderer)(Object)this).getModel();
        DuckHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,Arm.LEFT,model.leftArm);
        BunnyHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,Arm.LEFT,model.leftArm);
    }
}
