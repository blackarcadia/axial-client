package com.axial.cosmetics.client;

import com.axial.cosmetics.AxialCosmetics;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

public final class MenuMusicSoundInstance extends MovingSoundInstance {
    static final float ADVENT_VOLUME=.4f;
    private final boolean advent;
    public MenuMusicSoundInstance(){this(false);}
    MenuMusicSoundInstance(boolean advent) {
        super(SoundEvent.of(AxialCosmetics.id(advent?"advent.music":"menu_music")), SoundCategory.MASTER, SoundInstance.createRandom());
        this.advent=advent;
        this.repeat = true;
        this.repeatDelay = 0;
        this.relative = true;
        this.attenuationType = AttenuationType.NONE;
        this.volume = playbackVolume(advent,advent?0:MenuMusicConfig.volume());
        this.pitch = 1.0f;
    }

    static float playbackVolume(boolean advent,float menuVolume){return (advent?ADVENT_VOLUME:menuVolume)*ClientSoundLevels.volume(advent?"advent.music":"menu_music");}

    @Override
    public void tick() {
        this.volume = playbackVolume(advent,advent?0:MenuMusicConfig.volume());
    }
}
