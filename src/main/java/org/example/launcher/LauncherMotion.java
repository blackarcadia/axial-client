package org.example.launcher;

import java.awt.Color;

/**
 * Time-based motion stays consistent when frame intervals vary.
 */
final class LauncherMotion {
    private LauncherMotion() {
    }

    static double approach(double current, double target, double elapsedMillis, double durationMillis) {
        if (elapsedMillis <= 0) return current;
        double next = target + (current - target) * Math.exp(-elapsedMillis / durationMillis);
        return Math.abs(next - target) < .001 ? target : next;
    }

    static double fraction(double value) {
        return Math.clamp(value, 0, 1);
    }

    static double mix(double start, double end, double amount) {
        return start + (end - start) * fraction(amount);
    }

    static Color blend(Color start, Color end, double amount) {
        return new Color((int) mix(start.getRed(), end.getRed(), amount),
                (int) mix(start.getGreen(), end.getGreen(), amount),
                (int) mix(start.getBlue(), end.getBlue(), amount),
                (int) mix(start.getAlpha(), end.getAlpha(), amount));
    }
}
