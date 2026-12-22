package com.axial.cosmetics.client;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import java.util.Locale;

/** Remove Friends from the title screen's render, input and narration lists together. */
public final class TitleScreenFriendsButton {
    private TitleScreenFriendsButton() {}
    public static boolean matches(AbstractWidget widget){
        if(widget.getMessage().getContents() instanceof TranslatableContents contents
                &&contents.getKey().equals("gui.friends.open"))return true;
        return widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains("friendsbutton")
                ||widget.getMessage().getString().strip().equalsIgnoreCase("friends");
    }
    public static void remove(TitleScreen screen){Screens.getWidgets(screen).removeIf(TitleScreenFriendsButton::matches);}
}
