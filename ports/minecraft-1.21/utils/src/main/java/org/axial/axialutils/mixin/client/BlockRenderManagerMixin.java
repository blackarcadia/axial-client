package org.axial.axialutils.mixin.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;

import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.World;
import org.axial.axialutils.client.CardNoteBlockTracker;
import org.axial.axialutils.client.RiotWorldOreRenderTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(BlockRenderManager.class)
abstract class BlockRenderManagerMixin {
   @Inject(method = "renderBlock", at = @At("HEAD"))
   private void axialutils$beginCardNoteBlockRender(
      BlockState state,
      BlockPos pos,
      BlockRenderView world,
      MatrixStack matrices,
      VertexConsumer vertexConsumer,
      boolean cull,
      net.minecraft.util.math.random.Random random,
      CallbackInfo ci
   ) {
      CardNoteBlockTracker.beginBlockRender(state);
      if (world instanceof World mcWorld) {
         RiotWorldOreRenderTracker.captureBlock(mcWorld, pos, state);
      }
   }

   @Inject(method = "renderBlock", at = @At("RETURN"))
   private void axialutils$endCardNoteBlockRender(
      BlockState state,
      BlockPos pos,
      BlockRenderView world,
      MatrixStack matrices,
      VertexConsumer vertexConsumer,
      boolean cull,
      net.minecraft.util.math.random.Random random,
      CallbackInfo ci
   ) {
      CardNoteBlockTracker.endBlockRender();
   }

   @Inject(method = "renderDamage", at = @At("HEAD"))
   private void axialutils$beginCardNoteBlockDamageRender(
      BlockState state, BlockPos pos, BlockRenderView world, MatrixStack matrices, VertexConsumer vertexConsumer, CallbackInfo ci
   ) {
      CardNoteBlockTracker.beginBlockRender(state);
      if (world instanceof World mcWorld) {
         RiotWorldOreRenderTracker.captureBlock(mcWorld, pos, state);
      }
   }

   @Inject(method = "renderDamage", at = @At("RETURN"))
   private void axialutils$endCardNoteBlockDamageRender(
      BlockState state, BlockPos pos, BlockRenderView world, MatrixStack matrices, VertexConsumer vertexConsumer, CallbackInfo ci
   ) {
      CardNoteBlockTracker.endBlockRender();
   }

   @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
   private void axialutils$overrideCardNoteBlockModel(BlockState state, CallbackInfoReturnable<BakedModel> cir) {
      BakedModel override = CardNoteBlockTracker.getRenderOverride(state);
      if (override != null) {
         cir.setReturnValue(override);
      }
   }
}
