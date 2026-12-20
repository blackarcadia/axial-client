package com.axial.cosmetics.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class PlayerEntityRendererCreatorMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void axial$creatorCape(Avatar player, AvatarRenderState state,
                                   float tickProgress, CallbackInfo ci) {
        // Back-overlapping geometry is handled by CapeFeatureObstructionMixin;
        // front-only GEO items and shoes must retain the selected client cape.
        // Vanilla still controls cape visibility, movement, armor offsets and elytra suppression.
        com.axial.cosmetics.client.CosmeticReplay.beforeRender();
        state.skin = com.axial.cosmetics.client.WardrobePreferences.applyCape(player.getUUID(), state.skin, state.ageInTicks);
    }
}
