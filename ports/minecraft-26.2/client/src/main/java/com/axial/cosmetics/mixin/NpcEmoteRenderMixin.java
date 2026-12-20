package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.NpcEmoteDirector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Re-evaluate from replay time for every rendered frame, including offline video export. */
@Mixin(value=AvatarRenderer.class,priority=1100)
public abstract class NpcEmoteRenderMixin {
    @Inject(method="extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",at=@At("HEAD"))
    private void axial$updateActorPose(Avatar player,AvatarRenderState state,float partial,CallbackInfo ci){NpcEmoteDirector.beforeRender(player);}
}
