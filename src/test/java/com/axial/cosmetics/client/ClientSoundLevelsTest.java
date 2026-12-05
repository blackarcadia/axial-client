package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientSoundLevelsTest {
    @Test void launcherMultipliersSupportMuteAndPreserveMenuVolume() {
        String key="axial.sound.menu_music";
        String previous=System.getProperty(key);
        try {
            System.clearProperty(key);assertEquals(1,ClientSoundLevels.volume("menu_music"));
            System.setProperty(key,"0.25");assertEquals(.2f,MenuMusicSoundInstance.playbackVolume(false,.8f));
            System.setProperty(key,"0");assertEquals(0,MenuMusicSoundInstance.playbackVolume(false,.8f));
            System.setProperty(key,"-1");assertEquals(0,ClientSoundLevels.volume("menu_music"));
            System.setProperty(key,"2");assertEquals(1,ClientSoundLevels.volume("menu_music"));
            System.setProperty(key,"NaN");assertEquals(1,ClientSoundLevels.volume("menu_music"));
            System.setProperty(key,"invalid");assertEquals(1,ClientSoundLevels.volume("menu_music"));
        } finally {if(previous==null)System.clearProperty(key);else System.setProperty(key,previous);}
    }
}
