package com.axial.cosmetics.client;

import java.util.*;
import java.nio.file.Path;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import com.google.gson.JsonParser;
import static org.junit.jupiter.api.Assertions.*;

class MenuMusicControllerTest {
    @Test void openingAndClosingCalendarStopsOutgoingMusicBeforeStartingReplacement(){
        var playback=new MenuMusicController.Playback<String>();var events=new ArrayList<String>();var active=new HashSet<String>();
        java.util.function.Consumer<MenuMusicController.Track> tick=target->playback.update(target,Enum::name,active::contains,s->{events.add("play "+s);active.add(s);assertEquals(1,active.size(),"Music streams must never overlap");},s->{events.add("stop "+s);active.remove(s);});
        tick.accept(MenuMusicController.Track.MENU);tick.accept(MenuMusicController.Track.MENU);
        tick.accept(MenuMusicController.Track.ADVENT);tick.accept(MenuMusicController.Track.ADVENT);
        tick.accept(MenuMusicController.Track.MENU);tick.accept(MenuMusicController.Track.NONE);tick.accept(MenuMusicController.Track.NONE);
        assertEquals(List.of("play MENU","stop MENU","play ADVENT","stop ADVENT","play MENU","stop MENU"),events);
        assertTrue(active.isEmpty());
    }
    @Test void closingDirectlyIntoAWorldStopsChristmasWithoutRestartingMenuMusic(){
        var playback=new MenuMusicController.Playback<String>();var events=new ArrayList<String>();
        playback.update(MenuMusicController.Track.ADVENT,Enum::name,s->false,s->events.add("play "+s),s->events.add("stop "+s));
        playback.update(MenuMusicController.Track.NONE,Enum::name,s->true,s->events.add("play "+s),s->events.add("stop "+s));
        assertEquals(List.of("play ADVENT","stop ADVENT"),events);
        assertEquals(MenuMusicController.Track.NONE,MenuMusicController.desired(true,true,true));
        assertEquals(MenuMusicController.Track.MENU,MenuMusicController.desired(false,true,false));
        assertEquals(MenuMusicController.Track.ADVENT,MenuMusicController.desired(false,true,true));
        assertEquals(MenuMusicController.Track.MENU,MenuMusicController.desired(false,false,true));
    }
    @Test void interruptedTrackRestartsAndAdventUsesFortyPercentWithoutChangingMenuVolume(){
        var playback=new MenuMusicController.Playback<String>();var played=new ArrayList<String>();
        for(int i=0;i<2;i++)playback.update(MenuMusicController.Track.ADVENT,Enum::name,s->false,played::add,s->fail("Same-track restart must not switch tracks"));
        assertEquals(List.of("ADVENT","ADVENT"),played);
        assertEquals(.4f,MenuMusicSoundInstance.playbackVolume(true,.8f));assertEquals(.4f,MenuMusicSoundInstance.playbackVolume(true,0));
        assertEquals(.8f,MenuMusicSoundInstance.playbackVolume(false,.8f));assertEquals(0,MenuMusicSoundInstance.playbackVolume(false,0));
    }
    @Test void suppliedChristmasTrackIsPackagedForStreaming()throws Exception{
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())){
            var sounds=JsonParser.parseString(new String(jar.getInputStream(jar.getJarEntry("assets/axial_cosmetics/sounds.json")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var music=sounds.getAsJsonObject("advent.music").getAsJsonArray("sounds").get(0).getAsJsonObject();assertTrue(music.get("stream").getAsBoolean());
            var entry=jar.getJarEntry("assets/axial_cosmetics/sounds/advent/christmas_parade.ogg");assertNotNull(entry);assertTrue(entry.getSize()>100000);
            try(var in=jar.getInputStream(entry)){assertEquals("OggS",new String(in.readNBytes(4),java.nio.charset.StandardCharsets.US_ASCII));}
        }
    }
}
