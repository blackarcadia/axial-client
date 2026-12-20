package org.axial.axialutils.mixin.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.axial.axialutils.client.CardNoteBlockTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 26.2 resolves terrain models directly at tessellation, without BlockRenderDispatcher. */
@Mixin(ModelBlockRenderer.class)
abstract class BlockRenderManagerMixin {
    @ModifyVariable(method="tesselateBlock",at=@At("HEAD"),argsOnly=true)
    private BlockStateModel axialutils$cardModel(BlockStateModel model,
            BlockQuadOutput output,float x,float y,float z,BlockAndTintGetter world,
            BlockPos pos,BlockState state,BlockStateModel original,long seed) {
        CardNoteBlockTracker.beginBlockRender(state);
        try {
            BlockStateModel replacement=CardNoteBlockTracker.getRenderOverride(state);
            return replacement==null?model:replacement;
        } finally {
            CardNoteBlockTracker.endBlockRender();
        }
    }
}
