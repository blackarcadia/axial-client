package com.axial.compat;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

/** Detects world replacement before client tick consumers read their cached world data. */
public final class ClientWorldEvents {
    @FunctionalInterface public interface Change {void onWorldChanged(MinecraftClient client,ClientWorld world);}
    public static final Event<Change> AFTER_CLIENT_WORLD_CHANGE=EventFactory.createArrayBacked(Change.class,listeners->(client,world)->{for(var listener:listeners)listener.onWorldChanged(client,world);});
    private static ClientWorld previous;
    static {ClientTickEvents.START_CLIENT_TICK.register(client->{if(client.world!=previous){previous=client.world;AFTER_CLIENT_WORLD_CHANGE.invoker().onWorldChanged(client,previous);}});}
    private ClientWorldEvents() {}
}
