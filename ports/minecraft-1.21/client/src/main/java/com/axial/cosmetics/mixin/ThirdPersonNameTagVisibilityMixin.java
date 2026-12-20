package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ThirdPersonNameTagsConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class ThirdPersonNameTagVisibilityMixin {
    @ModifyReturnValue(method="hasLabel(Lnet/minecraft/entity/LivingEntity;)Z",at=@At("RETURN"))
    private boolean axial$localNametag(boolean original,LivingEntity player) {
        var client=MinecraftClient.getInstance();
        return original||(ThirdPersonNameTagsConfig.enabled()&&player==client.player&&!client.options.getPerspective().isFirstPerson());
    }
}
