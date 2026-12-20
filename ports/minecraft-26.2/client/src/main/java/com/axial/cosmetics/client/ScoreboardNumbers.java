package com.axial.cosmetics.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Local sidebar visibility, including servers that explicitly send blank number formats. */
public final class ScoreboardNumbers {
    private ScoreboardNumbers() { }

    public static MutableComponent resolve(MutableComponent formatted, int score, boolean show) {
        if (!show) return Component.empty();
        return formatted.getString().isBlank() ? Component.literal(Integer.toString(score)).withStyle(ChatFormatting.RED) : formatted;
    }
}
