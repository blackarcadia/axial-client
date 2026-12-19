package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ChatWaypoints;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatComponent.class)
public abstract class ChatHudWaypointMixin {
    @ModifyVariable(method="addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",at=@At("HEAD"),argsOnly=true)
    private Component axial$coordinateLinks(Component message){return ChatWaypoints.decorate(message);}
}
