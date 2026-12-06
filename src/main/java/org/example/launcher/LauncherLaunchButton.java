package org.example.launcher;

import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Main launch action: the supplied rocket is static until hovered, with time-based exhaust.
 */
final class LauncherLaunchButton extends LauncherPanel.ActionButton {
    private static final Font LABEL_FONT = loadFont();
    private static final BufferedImage ROCKET = LauncherPanel.trim(LauncherPanel.image(
            "/assets/axial_cosmetics/textures/gui/title/launch_rocket.png"));
    private double flight, flightMillis;

    static void preloadArtwork() { /* Initialize the font and rocket before the UI starts. */ }

    LauncherLaunchButton() {
        super("Preparing…", true);
        setFont(LABEL_FONT);
    }

    @Override
    boolean advance(double elapsed) {
        boolean changed = super.advance(elapsed);
        boolean flying = isShowing() && isEnabled() && getModel().isRollover() && "LAUNCH".equals(getText());
        double next = LauncherMotion.approach(flight, flying ? 1 : 0, elapsed, 85);
        changed |= next != flight;
        flight = next;
        if (flight > 0) {
            flightMillis = (flightMillis + elapsed) % 100_000;
            changed = true;
        }
        return changed;
    }

    @Override
    protected void paintContent(Graphics2D graphics) {
        if (!"LAUNCH".equals(getText()) || ROCKET == null) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font font = LABEL_FONT;
            while (font.getSize2D() > 16 && g.getFontMetrics(font).stringWidth(getText()) > getWidth() - 28)
                font = font.deriveFont(font.getSize2D() - 1);
            g.setFont(font);
            FontMetrics metrics = g.getFontMetrics();
            g.setColor(LauncherMotion.blend(new Color(218, 203, 236), getForeground(), enabledAmount));
            g.drawString(getText(), (getWidth() - metrics.stringWidth(getText())) / 2,
                    (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent() + 1);
            g.dispose();
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setFont(getFont());
        FontMetrics metrics = g.getFontMetrics();
        int rocketHeight = 34;
        int rocketWidth = Math.max(1, ROCKET.getWidth() * rocketHeight / ROCKET.getHeight());
        int gap = 14, textWidth = metrics.stringWidth(getText());
        double x = (getWidth() - rocketWidth - gap - textWidth) / 2.0;
        double y = (getHeight() - rocketHeight) / 2.0 - 5.5 * flight
                + Math.sin(flightMillis * .008) * .55 * flight;
        if (flight > .001) paintExhaust(g, x + rocketWidth / 2.0, y + rocketHeight - 1);
        g.drawImage(ROCKET, (int) Math.round(x), (int) Math.round(y), rocketWidth, rocketHeight, null);
        g.setColor(getForeground());
        g.drawString(getText(), (float) (x + rocketWidth + gap), (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent() + 1);
        g.dispose();
    }

    private void paintExhaust(Graphics2D graphics, double center, double base) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setComposite(AlphaComposite.SrcOver.derive((float) flight));
        double pulse = Math.sin(flightMillis * .023), ripple = Math.sin(flightMillis * .047 + .8);
        double length = Math.min(getHeight() - base - 5, 10 + 6 * flight + 2 * pulse + ripple);
        double width = 3.5 + .7 * ripple;
        g.setColor(new Color(255, 172, 81, 48));
        g.fill(new java.awt.geom.Ellipse2D.Double(center - 8, base - 2, 16, Math.max(1, length + 3)));
        Path2D flame = new Path2D.Double();
        flame.moveTo(center - width, base - 2);
        flame.curveTo(center - width - 2, base + length * .35, center - 2 + ripple, base + length * .7, center + pulse, base + length);
        flame.curveTo(center + width + 1, base + length * .65, center + width, base + 3, center + width, base - 2);
        flame.closePath();
        g.setPaint(new GradientPaint((float) center, (float) base, new Color(255, 244, 178),
                (float) center, (float) (base + length), new Color(255, 98, 34, 220)));
        g.fill(flame);
        Path2D core = new Path2D.Double();
        core.moveTo(center - 1.8, base - 1);
        core.quadTo(center - 2, base + length * .4, center + ripple * .5, base + length * .66);
        core.quadTo(center + 2.5, base + length * .3, center + 1.8, base - 1);
        core.closePath();
        g.setColor(new Color(255, 255, 235));
        g.fill(core);
        g.dispose();
    }

    private static Font loadFont() {
        try (var stream = LauncherLaunchButton.class.getResourceAsStream("/assets/axial_cosmetics/font/oxanium-extrabold.ttf")) {
            if (stream != null) return Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(26f)
                    .deriveFont(Map.of(TextAttribute.TRACKING, .045f));
        } catch (Exception error) {
            System.err.println("Launch font unavailable: " + error.getMessage());
        }
        return new Font(Font.SANS_SERIF, Font.BOLD, 26);
    }
}
