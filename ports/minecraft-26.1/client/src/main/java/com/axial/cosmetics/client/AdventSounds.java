package com.axial.cosmetics.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
final class AdventSounds {
    static void play(String name){Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(
            Identifier.fromNamespaceAndPath("axial_cosmetics","advent."+name),SoundSource.UI,.65f*ClientSoundLevels.volume("advent."+name),1f,SoundInstance.createUnseededRandom(),false,0,SoundInstance.Attenuation.NONE,0,0,0,false));}
}
