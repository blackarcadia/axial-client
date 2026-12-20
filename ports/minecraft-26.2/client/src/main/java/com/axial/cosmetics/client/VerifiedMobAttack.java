package com.axial.cosmetics.client;

import com.axial.cosmetics.mixin.MinecraftClientAttackInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Repeats an attack only after a verified AxialUtils server handshake and only
 * while the player continues to aim at the hostile mob they originally hit.
 */
public final class VerifiedMobAttack {
    private static Entity target;

    private VerifiedMobAttack() {
    }

    public static void recordManualAttack(Minecraft client, boolean attackSucceeded) {
        if (!attackSucceeded || !AxialServerVerification.isVerified() || client.hitResult == null) {
            clear();
            return;
        }

        if (client.hitResult instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof Enemy
                && entityHit.getEntity().isAlive()
                && !entityHit.getEntity().isRemoved()) {
            target = entityHit.getEntity();
        } else {
            clear();
        }
    }

    public static void tick(Minecraft client) {
        if (!AxialServerVerification.isVerified()
                || client.player == null
                || client.gui.screen() != null
                || target == null
                || !target.isAlive()
                || target.isRemoved()
                || !isStillAimingAtTarget(client)) {
            clear();
            return;
        }

        if (client.player.getAttackStrengthScale(0.0F) >= 1.0F) {
            ((MinecraftClientAttackInvoker) client).axial_cosmetics$invokeDoAttack();
        }
    }

    private static boolean isStillAimingAtTarget(Minecraft client) {
        return client.hitResult instanceof EntityHitResult entityHit
                && entityHit.getEntity() == target;
    }

    public static void clear() {
        target = null;
    }
}
