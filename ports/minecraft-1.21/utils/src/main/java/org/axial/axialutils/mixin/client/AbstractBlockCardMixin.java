package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.axial.axialutils.client.CardNoteBlockTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(AbstractBlock.class)
abstract class AbstractBlockCardMixin {
   @Inject(method = "getCullingShape", at = @At("HEAD"), cancellable = true)
   private void axialutils$cardBlocksAreNotSolidForCulling(BlockState state, BlockView world, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
      if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
         cir.setReturnValue(VoxelShapes.empty());
      }
   }

   @Inject(method = "getOutlineShape", at = @At("HEAD"), cancellable = true)
   private void axialutils$cardBlocksAreNotSolidForOutline(
      BlockState state, BlockView world, BlockPos pos, ShapeContext context, CallbackInfoReturnable<VoxelShape> cir
   ) {
      if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
         cir.setReturnValue(VoxelShapes.empty());
      }
   }

   @Inject(method = "getSidesShape", at = @At("HEAD"), cancellable = true)
   private void axialutils$cardBlocksAreNotSolidForSides(BlockState state, BlockView world, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
      if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
         cir.setReturnValue(VoxelShapes.empty());
      }
   }

   @Inject(method = "isShapeFullCube", at = @At("HEAD"), cancellable = true)
   private void axialutils$cardBlocksAreNotFullCubes(BlockState state, BlockView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "getOpacity", at = @At("HEAD"), cancellable = true)
   private void axialutils$cardBlocksHaveNoOpacity(BlockState state, BlockView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
      if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
         cir.setReturnValue(0);
      }
   }

   @Inject(method = "isTransparent", at = @At("HEAD"), cancellable = true)
   private void axialutils$cardBlocksAreTransparent(BlockState state, BlockView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      if (CardNoteBlockTracker.isCardNoteBlockState(state)) {
         cir.setReturnValue(true);
      }
   }
}
