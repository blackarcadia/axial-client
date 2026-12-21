package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;

/** Mirrors a local main-hand animation into the off hand, without changing game state. */
public final class DualWieldVisuals {
    private DualWieldVisuals() {}
    public static float swing(AbstractClientPlayerEntity player,Hand hand,float tickProgress,float original){
        var client=MinecraftClient.getInstance();
        if(player!=client.player||client.isInSingleplayer())return original;
        var server=client.getCurrentServerEntry();if(server==null)return original;
        var address=ServerAddress.parse(server.address);
        if(!DualWieldVisualPolicy.mirror(DualWieldVisualPolicy.isAxialSky(address.getAddress(),address.getPort()),
                hand==Hand.OFF_HAND,player.preferredHand==Hand.MAIN_HAND,player.isUsingItem(),
                Registries.ITEM.getId(player.getMainHandStack().getItem()).toString(),Registries.ITEM.getId(player.getOffHandStack().getItem()).toString()))return original;
        return player.getHandSwingProgress(tickProgress);
    }
}
