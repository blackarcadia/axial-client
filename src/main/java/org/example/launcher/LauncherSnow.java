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

    static void paintCap(Graphics2D graphics, int width, boolean primary) {
        if (width < 36) return;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double depth = primary ? 8 : 7;
        Path2D snow = new Path2D.Double();
        snow.moveTo(1, 10);
        snow.curveTo(1, 5, 5, 1, 12, 2);
        snow.curveTo(width * .08, -.4, width * .13, 3.8, width * .22, 1.8);
        snow.curveTo(width * .31, -.8, width * .36, 3, width * .45, 1.4);
        snow.curveTo(width * .54, -.5, width * .59, 3.8, width * .68, 2);
        snow.curveTo(width * .8, -.7, width * .89, 3.2, width - 12, 2);
        snow.curveTo(width - 5, 1, width - 1, 5, width - 1, 10);
        snow.quadTo(width - 5, depth + 4, width - 12, depth + 1);
        snow.curveTo(width * .82, depth - 1, width * .78, depth + 3, width * .67, depth);
        snow.curveTo(width * .53, depth + 3, width * .49, depth - 1, width * .38, depth + 1);
        snow.curveTo(width * .23, depth + 4, width * .16, depth - 1, 12, depth + 1);
        snow.quadTo(4, depth + 4, 1, 10);
        snow.closePath();

        // Blue underside gives the soft white bank depth, without a hard stripe.
        g.setPaint(new GradientPaint(0, 1, new Color(255, 255, 255),
                0, (float) depth + 4, new Color(173, 207, 233)));
        g.fill(snow);

        double[] positions = {.065, .19, .32, .465, .62, .77, .92};
        double[] lengths = {4, 8, 5, 10, 5, 8, 4};
        for (int i = 0; i < positions.length; i++) {
            double x = width * positions[i], top = depth - 1;
            double length = lengths[i] * (primary ? .85 : .75), half = i % 2 == 0 ? 2.1 : 2.8;
            Path2D icicle = new Path2D.Double();
            icicle.moveTo(x - half - 1.5, top);
            icicle.curveTo(x - half, top + 2, x - 1.1, top + length - 1, x, top + length);
            icicle.curveTo(x + 1, top + length - 1, x + half, top + 2, x + half + 1.5, top);
            icicle.closePath();
            g.setPaint(new GradientPaint((float) (x - half), (float) top, new Color(249, 254, 255),
                    (float) (x + half), (float) (top + length), new Color(144, 192, 225)));
            g.fill(icicle);
            g.setColor(new Color(255, 255, 255, 205));
            g.setStroke(new BasicStroke(.75f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new java.awt.geom.Line2D.Double(x - .65, top + 1, x, top + length - 1.5));
        }
        g.setColor(new Color(255, 255, 255, 210));
        g.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D highlight = new Path2D.Double();
        highlight.moveTo(10, 3);
        highlight.curveTo(width * .15, 5, width * .21, .8, width * .33, 3);
        highlight.curveTo(width * .47, 5, width * .56, 1.2, width * .68, 3.5);
        highlight.curveTo(width * .81, 4, width * .88, 2, width - 10, 3.5);
        g.draw(highlight);
        if (primary) {
            g.setColor(new Color(30, 105, 76));
            g.fillOval(width - 33, 4, 13, 5); g.fillOval(width - 18, 2, 6, 12);
            g.setColor(new Color(218, 57, 77));
            g.fillOval(width - 22, 5, 5, 5); g.fillOval(width - 18, 8, 5, 5);
        }
        g.dispose();
    }
}
