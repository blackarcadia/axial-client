package com.axial.cosmetics.client;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import java.util.Locale;

/** Remove the main-menu Mods control from rendering, input and narration together. */
public final class TitleScreenModsButton {
    private TitleScreenModsButton() {}
    public static boolean matches(AbstractWidget widget){
        if(widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains("modmenubutton"))return true;
        if(widget.getMessage().getContents() instanceof TranslatableContents text&&text.getKey().equals("modmenu.title"))return true;
        String label=widget.getMessage().getString().strip().toLowerCase(Locale.ROOT);
        return label.equals("mods")||label.startsWith("mods (");
    }
    public static void remove(TitleScreen screen){Screens.getWidgets(screen).removeIf(TitleScreenModsButton::matches);}
}
