package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.BlockOutlineLines;
import com.axial.cosmetics.client.BlockOutlinerConfig;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class BlockOutlinerMixin {
    @ModifyVariable(method="drawBlockOutline",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private VertexConsumer axial$outlineBuffer(VertexConsumer vanilla){return BlockOutlineLines.consumer(vanilla);}
    @ModifyArgs(method="drawBlockOutline",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/WorldRenderer;drawCuboidShapeOutline(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V"))
    private void axial$outlineColor(Args args){
        if(!BlockOutlinerConfig.enabled())return;
        int color=BlockOutlinerConfig.renderColor(0);
        args.set(6,((color>>>16)&255)/255f);args.set(7,((color>>>8)&255)/255f);args.set(8,(color&255)/255f);args.set(9,((color>>>24)&255)/255f);
    }
    @Inject(method="drawBlockOutline",at=@At("TAIL"))
    private void axial$finishOutline(CallbackInfo ci){if(BlockOutlinerConfig.enabled())BlockOutlineLines.flush();}
}
