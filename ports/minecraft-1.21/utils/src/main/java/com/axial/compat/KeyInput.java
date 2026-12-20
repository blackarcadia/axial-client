package com.axial.compat;
public record KeyInput(int key, int scancode, int modifiers) implements AbstractInput {
    public int asNumber(){return key>=48&&key<=57?key-48:key>=320&&key<=329?key-320:-1;}
    public int getKeycode() { return key; }
    public boolean isEscape() { return key == 256; }
    public boolean isEnter() { return key == 257 || key == 335; }
    public boolean isCopy() { return key == 67 && control(); }
    public boolean isPaste() { return key == 86 && control(); }
    private boolean control() { return (modifiers & (net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC ? 8 : 2)) != 0; }
}
