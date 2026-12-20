package com.axial.cosmetics.client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
final class AdventSounds {
    static void play(String name){MinecraftClient.getInstance().getSoundManager().play(new PositionedSoundInstance(
            Identifier.of("axial_cosmetics","advent."+name),SoundCategory.MASTER,.65f*ClientSoundLevels.volume("advent."+name),1f,SoundInstance.createRandom(),false,0,SoundInstance.AttenuationType.NONE,0,0,0,false));}
}
