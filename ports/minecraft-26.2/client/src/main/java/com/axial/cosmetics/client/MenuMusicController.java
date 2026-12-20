package com.axial.cosmetics.client;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.Musics;

public final class MenuMusicController {
    enum Track { NONE, MENU, ADVENT }
    private static final Playback<SoundInstance> PLAYBACK=new Playback<>();
    private MenuMusicController() {}

    static Track desired(boolean inWorld,boolean calendar,boolean calendarVisible){
        return inWorld?Track.NONE:calendar&&calendarVisible?Track.ADVENT:Track.MENU;
    }
    public static void tick(Minecraft client){
        var target=desired(client.level!=null,client.gui.screen() instanceof AdventCalendarScreen,AdventAccess.allowed());
        if(target==Track.NONE)client.getMusicManager().stopPlaying(Musics.MENU);
        var sounds=client.getSoundManager();
        PLAYBACK.update(target,track->new MenuMusicSoundInstance(track==Track.ADVENT),sounds::isActive,sounds::play,sounds::stop);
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
