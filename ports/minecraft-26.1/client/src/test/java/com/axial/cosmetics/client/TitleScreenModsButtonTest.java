package com.axial.cosmetics.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TitleScreenModsButtonTest {
    @Test void translatedAndCountedModsButtonsAreRecognized(){
        assertTrue(TitleScreenModsButton.matches(Button.builder(Component.translatableWithFallback("modmenu.title","Modifications"),button->{}).build()));
        for(String label:new String[]{"Mods","Mods (23 Mods)"})assertTrue(TitleScreenModsButton.matches(Button.builder(Component.literal(label),button->{}).build()));
        assertTrue(TitleScreenModsButton.matches(new SmallModMenuButtonWidget()));
    }
    @Test void otherMainMenuActionsAreKept(){
        for(String label:new String[]{"Singleplayer","Multiplayer","Options","Accounts","Replay Viewer","Quit Game","Mod settings"})
            assertFalse(TitleScreenModsButton.matches(Button.builder(Component.literal(label),button->{}).build()),label);
    }
    private static final class SmallModMenuButtonWidget extends Button {
        SmallModMenuButtonWidget(){super(0,0,20,20,Component.empty(),button->{},DEFAULT_NARRATION);}
        @Override protected void extractContents(net.minecraft.client.gui.GuiGraphicsExtractor context,int mouseX,int mouseY,float delta){}
    }
}
