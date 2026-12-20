package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;

/** Routes both title-screen account controls to the shared account manager. */
public final class TitleScreenAccountsDropdown {
    private TitleScreenAccountsDropdown() {}

    public static void toggle() {
        var client = Minecraft.getInstance();
        client.gui.setScreen(new AccountsScreen(client.gui.screen()));
    }

    public static boolean isOpen() { return false; }

    public static boolean clickToggleButton(MouseButtonEvent click) {
        if (click.x() < 20 || click.x() >= 228 || click.y() < 236 || click.y() >= 258) return false;
        toggle();
        return true;
    }

    public static void render(GuiGraphicsExtractor context, TitleScreen screen, Font renderer, int mouseX, int mouseY) {}
    public static boolean mouseClicked(MouseButtonEvent click) { return false; }
}
