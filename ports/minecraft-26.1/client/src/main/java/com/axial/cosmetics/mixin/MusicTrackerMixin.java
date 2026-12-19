package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.MenuMusicConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Musics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class MusicTrackerMixin {
    @Shadow @Final private Minecraft minecraft;

    @Shadow private int nextSongDelay;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$skipVanillaMenuMusic(CallbackInfo ci) {
        if (this.minecraft.level == null) {
            this.nextSongDelay = Integer.MAX_VALUE;
            ((MusicManager) (Object) this).stopPlaying(Musics.MENU);
            ci.cancel();
        }
    }
}
