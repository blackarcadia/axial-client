/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.axial.axialutils.client.RiotWorldOreRenderTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={ModelBlockRenderer.class})
abstract class BlockModelRendererMixin {
    BlockModelRendererMixin() {
    }

    @Inject(method={"tesselateBlock"}, at={@At(value="HEAD")})
    private void axialutils$captureOreRender(BlockQuadOutput output,float x,float y,float z,
            BlockAndTintGetter world,BlockPos pos,BlockState state,BlockStateModel model,long seed,CallbackInfo ci) {
        Level mcWorld;
        RiotWorldOreRenderTracker.captureBlock(world instanceof Level ? (mcWorld = (Level)world) : null, pos, state);
    }
}

