package com.axial.cosmetics.mixin;

import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererCreatorMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V", at = @At("TAIL"))
    private void axial$creatorCape(PlayerLikeEntity player, PlayerEntityRenderState state,
                                   float tickProgress, CallbackInfo ci) {
        // Back-overlapping geometry is handled by CapeFeatureObstructionMixin;
        // front-only GEO items and shoes must retain the selected client cape.
        // Vanilla still controls cape visibility, movement, armor offsets and elytra suppression.
        com.axial.cosmetics.client.CosmeticReplay.beforeRender();
        state.skinTextures = com.axial.cosmetics.client.WardrobePreferences.applyCape(player.getUuid(), state.skinTextures, state.age);
    }
}
