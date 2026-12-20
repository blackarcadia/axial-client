package com.axial.cosmetics.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftClientAttackInvoker {
    @Invoker("startAttack")
    boolean axial_cosmetics$invokeDoAttack();
}
