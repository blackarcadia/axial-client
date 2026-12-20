package org.axial.axialutils.mixin.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidRenderer.class)
abstract class FluidRendererVisibilityMixin {
    @Inject(method="tesselate",at=@At("HEAD"),cancellable=true)
    private void axialutils$hideFluid(BlockAndTintGetter world,BlockPos pos,
            FluidRenderer.Output output,BlockState state,FluidState fluid,CallbackInfo ci) {
        if(!Boolean.TRUE.equals(AxialConfigManager.get().showLiquidRendering))ci.cancel();
    }
}
