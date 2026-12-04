package org.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Interruptible expansion/restoration; a new tab click replaces the previous transition.
 */
final class LauncherWindowTransition {
    private final JFrame frame;
    private Timer timer;

    LauncherWindowTransition(JFrame frame) {
        this.frame = frame;
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                stop();
            }
        });
    }

    void to(Rectangle target, Runnable complete) {
        stop();
        Rectangle from = frame.getBounds(), destination = new Rectangle(target);
        if (from.equals(destination)) {
            complete.run();
            return;
        }
        long started = System.nanoTime();
        timer = new Timer(16, event -> {
            if (!frame.isDisplayable()) {
                stop();
                return;
            }
            double fraction = Math.min(1, (System.nanoTime() - started) / 260_000_000.0);
            frame.setBounds(interpolate(from, destination, fraction));
            frame.validate();
            if (fraction >= 1) {
                stop();
                complete.run();
            }
        });
        timer.setCoalesce(true);
        timer.start();
    }

    void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    static Rectangle interpolate(Rectangle from, Rectangle to, double fraction) {
        double eased = 1 - Math.pow(1 - LauncherMotion.fraction(fraction), 3);
        return new Rectangle((int) Math.round(LauncherMotion.mix(from.x, to.x, eased)),
                (int) Math.round(LauncherMotion.mix(from.y, to.y, eased)),
                (int) Math.round(LauncherMotion.mix(from.width, to.width, eased)),
                (int) Math.round(LauncherMotion.mix(from.height, to.height, eased)));
    }
}
