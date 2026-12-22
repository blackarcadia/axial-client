package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.DuckHandsFeatureRenderer;
import com.axial.cosmetics.client.BunnyHandsFeatureRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reuse vanilla's first-person arm positioning, including swing and map transforms. */
@Mixin(AvatarRenderer.class)
public abstract class PlayerEntityRendererDuckHandsMixin {
    @Inject(method="renderRightHand",at=@At("TAIL"))
    private void axial$rightDuckHand(PoseStack matrices,SubmitNodeCollector commands,int light,
            Identifier skin,boolean sleeve,CallbackInfo ci){
        var model=(PlayerModel)((AvatarRenderer)(Object)this).getModel();
        DuckHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,HumanoidArm.RIGHT,model.rightArm);
        BunnyHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,HumanoidArm.RIGHT,model.rightArm);
    }

    @Inject(method="renderLeftHand",at=@At("TAIL"))
    private void axial$leftDuckHand(PoseStack matrices,SubmitNodeCollector commands,int light,
            Identifier skin,boolean sleeve,CallbackInfo ci){
        var model=(PlayerModel)((AvatarRenderer)(Object)this).getModel();
        DuckHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,HumanoidArm.LEFT,model.leftArm);
        BunnyHandsFeatureRenderer.renderFirstPerson(matrices,commands,light,HumanoidArm.LEFT,model.leftArm);
    }
}
