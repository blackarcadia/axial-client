package com.axial.cosmetics.client;

import net.minecraft.client.gui.screens.TitleScreen;

/** Exposes the title menu only while a modal is drawing it as its backdrop. */
public interface TitleScreenBackdrop {
    TitleScreen renderedTitleScreen();
}
