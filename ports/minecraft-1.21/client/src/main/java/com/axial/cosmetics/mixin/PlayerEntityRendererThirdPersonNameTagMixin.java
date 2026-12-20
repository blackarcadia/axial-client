package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.*;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererThirdPersonNameTagMixin {
    @ModifyVariable(method="renderLabelIfPresent(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IF)V",at=@At("HEAD"),argsOnly=true)
    private Text axial$nametag(Text original,@com.llamalad7.mixinextras.sugar.Local(argsOnly=true) AbstractClientPlayerEntity player) {
        return player instanceof io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity emote&&emote.isPlayingEmote()?original:NametagCosmetics.decorate(original,player.getUuid());
    }
}
