package com.axial.cosmetics.client;

import net.minecraft.client.gui.screen.TitleScreen;

/** Exposes the title menu only while a modal is drawing it as its backdrop. */
public interface TitleScreenBackdrop {
    TitleScreen renderedTitleScreen();
}
