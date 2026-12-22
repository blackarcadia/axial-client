package com.axial.cosmetics.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TitleScreenFriendsButtonTest {
    @Test void translatedIconOnlyFriendsIsRecognizedWithoutAButtonClassName(){
        var widget=SpriteIconButton.builder(Component.translatableWithFallback("gui.friends.open","Amis"),button->{},true)
                .size(20,20).sprite(Identifier.fromNamespaceAndPath("minecraft","friends/friends"),15,15).build();
        assertFalse(widget.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT).contains("friends"));
        assertTrue(TitleScreenFriendsButton.matches(widget));
    }
    @Test void literalFriendsIsRemovedButOtherMenuActionsAreKept(){
        assertTrue(TitleScreenFriendsButton.matches(Button.builder(Component.literal("Friends"),button->{}).build()));
        for(String name:new String[]{"Singleplayer","Multiplayer","Options","Accounts","Mods","Quit Game"})
            assertFalse(TitleScreenFriendsButton.matches(Button.builder(Component.literal(name),button->{}).build()),name);
    }
}
