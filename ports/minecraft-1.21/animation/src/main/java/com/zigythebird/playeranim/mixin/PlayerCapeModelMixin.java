package com.zigythebird.playeranim.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zigythebird.playeranim.accessors.ICapeLayer;
import com.zigythebird.playeranim.compat.RenderContext;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.*;

@Mixin(PlayerEntityModel.class)
public class PlayerCapeModelMixin implements ICapeLayer {
    @Shadow @Final private ModelPart cloak;
    @WrapMethod(method="renderCape")
    private void playerAnimLib$animateCape(MatrixStack matrices,VertexConsumer vertices,int light,int overlay,Operation<Void> original) {
        var state=RenderContext.current();var pose=cloak.getTransform();
        float sx=cloak.xScale,sy=cloak.yScale,sz=cloak.zScale;
        try {
            if(state!=null&&state.playerAnimLib$getAnimManager()!=null&&state.playerAnimLib$getAnimManager().isActive()) {
                var manager=state.playerAnimLib$getAnimManager();var bone=RenderUtil.copyVanillaPart(cloak,new PlayerAnimBone("cape"));
                bone=manager.get3DTransform(bone);RenderUtil.translatePartToCape(cloak,bone,cloak.getDefaultTransform());
                applyBend(manager,bone.getBend());
            }else resetBend();
            original.call(matrices,vertices,light,overlay);
        }finally{cloak.setTransform(pose);cloak.xScale=sx;cloak.yScale=sy;cloak.zScale=sz;}
    }
}
