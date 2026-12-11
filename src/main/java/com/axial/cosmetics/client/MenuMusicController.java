package com.axial.cosmetics.client;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.MusicType;

public final class MenuMusicController {
    enum Track { NONE, MENU, ADVENT }
    private static final Playback<SoundInstance> PLAYBACK=new Playback<>();
    private MenuMusicController() {}

    static Track desired(boolean inWorld,boolean calendar,boolean calendarVisible){
        return inWorld?Track.NONE:calendar&&calendarVisible?Track.ADVENT:Track.MENU;
    }
    public static void tick(MinecraftClient client){
        var target=desired(client.world!=null,client.currentScreen instanceof AdventCalendarScreen,AdventAccess.allowed());
        if(target==Track.NONE)client.getMusicTracker().stop(MusicType.MENU);
        var sounds=client.getSoundManager();
        PLAYBACK.update(target,track->new MenuMusicSoundInstance(track==Track.ADVENT),sounds::isPlaying,sounds::play,sounds::stop);
    }

    /** Stop the outgoing stream before starting its replacement; never overlap tracks. */
    static final class Playback<T> {
        private Track track=Track.NONE;
        private T sound;
        void update(Track target,Function<Track,T> create,Predicate<T> playing,Consumer<T> play,Consumer<T> stop){
            if(target!=track){
                if(sound!=null)stop.accept(sound);
                sound=target==Track.NONE?null:create.apply(target);track=target;
            }
            if(sound!=null&&!playing.test(sound))play.accept(sound);
        }
    }
}
