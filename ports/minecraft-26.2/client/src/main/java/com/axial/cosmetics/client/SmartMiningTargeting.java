package com.axial.cosmetics.client;

import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialVisualEffects;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Uses the rendering eligibility rules so only faded players stop obstructing aim. */
public final class SmartMiningTargeting {
    private static final Predicate<Entity> NOT_FADED_PLAYER=entity->!(entity instanceof Player player&&AxialVisualEffects.shouldFadeLivingEntity(player));
    private SmartMiningTargeting(){}
    public static Predicate<Entity> filter(Predicate<Entity> vanilla){
        return AxialConfigManager.get().smartMiningEnabled?vanilla.and(NOT_FADED_PLAYER):vanilla;
    }
}
