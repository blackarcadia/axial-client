package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ChatWaypoints;
import com.axial.cosmetics.client.CreateWaypointScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenWaypointMixin {
    @Inject(method="handleComponentClicked",at=@At("HEAD"),cancellable=true)
    private void axial$createWaypoint(Style style,boolean insert,CallbackInfoReturnable<Boolean> cir) {
        var pos=ChatWaypoints.clickedPosition(style);var client=Minecraft.getInstance();
        if(pos==null||client.level==null||client.player==null)return;
        client.gui.setScreen(new CreateWaypointScreen(null,pos));cir.setReturnValue(true);
    }
}
