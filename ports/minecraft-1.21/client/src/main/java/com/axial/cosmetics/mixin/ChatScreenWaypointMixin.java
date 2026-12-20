package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ChatWaypoints;
import com.axial.cosmetics.client.CreateWaypointScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.gui.screen.Screen.class)
public abstract class ChatScreenWaypointMixin {
    @Inject(method="handleTextClick",at=@At("HEAD"),cancellable=true)
    private void axial$createWaypoint(Style style,CallbackInfoReturnable<Boolean> cir) {
        var pos=ChatWaypoints.clickedPosition(style);var client=MinecraftClient.getInstance();
        if(pos==null||client.world==null||client.player==null)return;
        client.setScreen(new CreateWaypointScreen(null,pos));cir.setReturnValue(true);
    }
}
