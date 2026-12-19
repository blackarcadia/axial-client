/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.axial.axialutils.client.CardNoteBlockTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={BlockBehaviour.class})
abstract class AbstractBlockCardMixin {
    AbstractBlockCardMixin() {
    }

    @Inject(method={"getOcclusionShape"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$cardBlocksAreNotSolidForCulling(BlockState state, CallbackInfoReturnable<VoxelShape> cir) {
        if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
            cir.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method={"getShape"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$cardBlocksAreNotSolidForOutline(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
            cir.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method={"getBlockSupportShape"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$cardBlocksAreNotSolidForSides(BlockState state, BlockGetter world, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
        if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
            cir.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method={"isCollisionShapeFullBlock"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$cardBlocksAreNotFullCubes(BlockState state, BlockGetter world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method={"getLightDampening"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$cardBlocksHaveNoOpacity(BlockState state, CallbackInfoReturnable<Integer> cir) {
        if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method={"propagatesSkylightDown"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$cardBlocksAreTransparent(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
            cir.setReturnValue(true);
        }
    }
}

