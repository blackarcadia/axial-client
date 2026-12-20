package com.axial.cosmetics.client;

/** Launcher-supplied multipliers; normal Minecraft/in-game volume controls still apply. */
public final class ClientSoundLevels {
    private ClientSoundLevels() {}
    public static float volume(String event) {
        try {
            float value = Float.parseFloat(System.getProperty("axial.sound."+event,"1"));
            return Float.isFinite(value)?Math.max(0,Math.min(1,value)):1;
        } catch (RuntimeException ignored) { return 1; }
    }
}
