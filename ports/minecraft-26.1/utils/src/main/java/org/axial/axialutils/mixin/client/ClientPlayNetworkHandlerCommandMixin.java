/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.axial.axialutils.client.WarpWaypointManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={ClientPacketListener.class})
abstract class ClientPlayNetworkHandlerCommandMixin {
    ClientPlayNetworkHandlerCommandMixin() {
    }

    @Inject(method={"sendCommand"}, at={@At(value="HEAD")})
    private void axialutils$rememberWarpCommand(String command, CallbackInfo ci) {
        WarpWaypointManager.rememberWarpCommand(command, Minecraft.getInstance());
    }
}

