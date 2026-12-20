package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.EmoteCosmeticVisibility;
import io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps an emote's silhouette clear without changing the player's actual
 * equipment. The render state is rebuilt every frame, so equipment and capes return
 * immediately when Emotecraft stops the emote.
 */
@Mixin(AvatarRenderer.class)
public abstract class PlayerEntityRendererEmoteEquipmentMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void axial$hideEquipmentDuringEmote(
            Avatar player,
            AvatarRenderState state,
            float tickProgress,
            CallbackInfo ci
    ) {
        boolean emoting = player instanceof IPlayerEntity emotePlayer && emotePlayer.isPlayingEmote();
        ((EmoteCosmeticVisibility) state).axial$setEmoting(emoting);
        if (!emoting) {
            return;
        }

        state.headEquipment = ItemStack.EMPTY;
        state.chestEquipment = ItemStack.EMPTY;
        state.legsEquipment = ItemStack.EMPTY;
        state.feetEquipment = ItemStack.EMPTY;
        state.rightHandItemStack = ItemStack.EMPTY;
        state.leftHandItemStack = ItemStack.EMPTY;
        state.showCape = false;
    }
}
