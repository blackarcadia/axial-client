package com.axial.cosmetics.client;

import com.axial.cosmetics.AxialCosmetics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public final class MenuMusicSoundInstance extends AbstractTickableSoundInstance {
    static final float ADVENT_VOLUME=.4f;
    private final boolean advent;
    public MenuMusicSoundInstance(){this(false);}
    MenuMusicSoundInstance(boolean advent) {
        super(SoundEvent.createVariableRangeEvent(AxialCosmetics.id(advent?"advent.music":"menu_music")), SoundSource.MASTER, SoundInstance.createUnseededRandom());
        this.advent=advent;
        this.looping = true;
        this.delay = 0;
        this.relative = true;
        this.attenuation = Attenuation.NONE;
        this.volume = playbackVolume(advent,advent?0:MenuMusicConfig.volume());
        this.pitch = 1.0f;
    }

    static float playbackVolume(boolean advent,float menuVolume){return (advent?ADVENT_VOLUME:menuVolume)*ClientSoundLevels.volume(advent?"advent.music":"menu_music");}

    @Override
    public void tick() {
        this.volume = playbackVolume(advent,advent?0:MenuMusicConfig.volume());
    }
}
