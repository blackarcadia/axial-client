package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ThirdPersonNameTagsConfig;
import com.axial.cosmetics.client.NametagCosmetics;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererThirdPersonNameTagMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V", at = @At("TAIL"))
    private void axial_cosmetics$nametag(PlayerLikeEntity player, PlayerEntityRenderState state, float tickProgress, CallbackInfo ci) {
        if (!(player instanceof io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity emotePlayer)
                || !emotePlayer.isPlayingEmote()) {
            state.displayName = NametagCosmetics.decorate(state.displayName, player.getUuid());
        }
    }

    @ModifyReturnValue(method = "hasLabel(Lnet/minecraft/entity/PlayerLikeEntity;D)Z", at = @At("RETURN"))
    private boolean axial_cosmetics$showLocalNameTagInThirdPerson(boolean original, PlayerLikeEntity player, double squaredDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        return original || (ThirdPersonNameTagsConfig.enabled()
                && player == client.player
                && !client.options.getPerspective().isFirstPerson());
    }
}
