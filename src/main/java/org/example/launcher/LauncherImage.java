package org.example.launcher;

import java.awt.*;
import java.awt.image.BufferedImage;

/** One fitted raster per image slot, reused throughout fades and hover animations. */
final class LauncherImage {
    private final BufferedImage source;
    private BufferedImage fitted;
    private int width, height;

    LauncherImage(BufferedImage source) { this.source = source; }

    static double density(Graphics2D graphics) {
        return Math.clamp(Math.abs(graphics.getTransform().getScaleX()), 1, 4);
    }

    BufferedImage fit(int availableWidth, int availableHeight) {
        if (source == null) return null;
        double scale = Math.min(Math.max(1, availableWidth) / (double) source.getWidth(),
                Math.max(1, availableHeight) / (double) source.getHeight());
        int w = Math.max(1, (int) Math.floor(source.getWidth() * scale));
        int h = Math.max(1, (int) Math.floor(source.getHeight() * scale));
        if (fitted != null && width == w && height == h) return fitted;
        BufferedImage image = new BufferedImage(w, h, source.getColorModel().hasAlpha()
                ? BufferedImage.TYPE_INT_ARGB_PRE : BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, w, h, null); g.dispose();
        width = w; height = h; fitted = image;
        return image;
    }
}
