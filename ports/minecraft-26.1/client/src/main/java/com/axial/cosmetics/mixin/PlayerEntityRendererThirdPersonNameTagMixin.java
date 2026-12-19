package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ThirdPersonNameTagsConfig;
import com.axial.cosmetics.client.NametagCosmetics;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
public abstract class PlayerEntityRendererThirdPersonNameTagMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void axial_cosmetics$nametag(Avatar player, AvatarRenderState state, float tickProgress, CallbackInfo ci) {
        if (!(player instanceof io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity emotePlayer)
                || !emotePlayer.isPlayingEmote()) {
            state.nameTag = NametagCosmetics.decorate(state.nameTag, player.getUUID());
        }
    }

    @ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z", at = @At("RETURN"))
    private boolean axial_cosmetics$showLocalNameTagInThirdPerson(boolean original, Avatar player, double squaredDistance) {
        Minecraft client = Minecraft.getInstance();
        return original || (ThirdPersonNameTagsConfig.enabled()
                && player == client.player
                && !client.options.getCameraType().isFirstPerson());
    }
}
