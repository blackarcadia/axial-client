package org.example.launcher;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.Random;

/** Bounded, reusable particles: no per-frame images, blur passes, or worker threads. */
final class LauncherSnow {
    private static final int COUNT = 56;
    private final double[] x = new double[COUNT], y = new double[COUNT], radius = new double[COUNT], speed = new double[COUNT];
    private double seconds;

    LauncherSnow() {
        Random random = new Random(1225);
        for (int i = 0; i < COUNT; i++) {
            x[i] = random.nextDouble(); y[i] = random.nextDouble();
            radius[i] = 1 + random.nextDouble() * 2.3; speed[i] = 18 + random.nextDouble() * 31;
        }
    }
    void advance(double elapsedMillis) { seconds = (seconds + elapsedMillis / 1000) % 3600; }

    void paint(Graphics2D graphics, int width, int height) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < COUNT; i++) {
            double px = (x[i] * width + seconds * 11 + Math.sin(seconds * .6 + i) * 15) % (width + 12) - 6;
            double py = (y[i] * height + seconds * speed[i]) % (height + 12) - 6;
            g.setColor(new Color(233, 246, 255, (int) (75 + radius[i] * 42)));
            double r = radius[i];
            g.fill(new java.awt.geom.Ellipse2D.Double(px, py, r * 2, r * 2));
        }
        g.dispose();
    }

    static void paintCap(Graphics2D g, int width, boolean primary) {
        if (width < 36) return;
        double depth = primary ? 7 : 5;
        Path2D snow = new Path2D.Double();
        snow.moveTo(10, 2);
        snow.curveTo(width * .2, -1, width * .27, 4, width * .4, 1.5);
        snow.curveTo(width * .62, -1, width * .78, 3, width - 10, 2);
        snow.lineTo(width - 10, depth);
        snow.curveTo(width * .75, depth + 3, width * .66, depth - 2, width * .5, depth);
        snow.curveTo(width * .3, depth + 3, width * .2, depth - 1, 10, depth + 1);
        snow.closePath();
        g.setColor(new Color(217, 237, 255, 220)); g.fill(snow);
        g.setColor(new Color(255, 255, 255, 245));
        g.fillRoundRect(12, 1, width - 24, 3, 3, 3);
        if (primary) {
            g.setColor(new Color(230, 244, 255));
            Path2D ice = new Path2D.Double(); ice.moveTo(width * .24, 5); ice.lineTo(width * .24 + 3, 13); ice.lineTo(width * .24 + 6, 5); ice.closePath(); g.fill(ice);
            g.setColor(new Color(30, 105, 76));
            g.fillOval(width - 43, 5, 13, 5); g.fillOval(width - 28, 3, 6, 12);
            g.setColor(new Color(218, 57, 77));
            g.fillOval(width - 32, 6, 5, 5); g.fillOval(width - 28, 9, 5, 5);
        }
    }
}
