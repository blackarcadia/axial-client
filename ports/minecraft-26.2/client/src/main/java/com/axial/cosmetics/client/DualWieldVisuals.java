package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;

/** Mirrors a local main-hand animation into the off hand, without changing game state. */
public final class DualWieldVisuals {
    private DualWieldVisuals() {}
    public static float swing(AbstractClientPlayer player,InteractionHand hand,float tickProgress,float original){
        var client=Minecraft.getInstance();
        if(player!=client.player||client.hasSingleplayerServer())return original;
        var server=client.getCurrentServer();if(server==null)return original;
        var address=ServerAddress.parseString(server.ip);
        if(!DualWieldVisualPolicy.mirror(DualWieldVisualPolicy.isAxialSky(address.getHost(),address.getPort()),
                hand==InteractionHand.OFF_HAND,player.swingingArm==InteractionHand.MAIN_HAND,player.isUsingItem(),
                BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()).toString(),BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()).toString()))return original;
        return player.getAttackAnim(tickProgress);
    }
}
