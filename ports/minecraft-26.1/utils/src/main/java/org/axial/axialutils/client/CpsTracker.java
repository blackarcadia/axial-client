/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(value=EnvType.CLIENT)
public final class CpsTracker {
    private static final long SAMPLE_WINDOW_MS = 1000L;
    private static final Deque<Long> CLICK_TIMESTAMPS = new ArrayDeque<Long>();

    private CpsTracker() {
    }

    public static void recordClick() {
        CLICK_TIMESTAMPS.addLast(System.currentTimeMillis());
        CpsTracker.prune(System.currentTimeMillis());
    }

    public static void tick(Minecraft client) {
        CpsTracker.prune(System.currentTimeMillis());
    }

    public static String getClicksPerSecondText(Minecraft client) {
        CpsTracker.prune(System.currentTimeMillis());
        return "CPS: " + CpsTracker.formatDecimal(CLICK_TIMESTAMPS.size());
    }

    private static void prune(long now) {
        while (!CLICK_TIMESTAMPS.isEmpty() && now - CLICK_TIMESTAMPS.peekFirst() > 1000L) {
            CLICK_TIMESTAMPS.removeFirst();
        }
    }

    private static String formatDecimal(double value) {
        if (value >= 100.0) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        if (value >= 10.0) {
            return String.format(Locale.ROOT, "%.1f", value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }
}

