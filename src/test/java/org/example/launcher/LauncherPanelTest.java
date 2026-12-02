package org.example.launcher;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

class LauncherPanelTest {
    @Test
    void playIsAvailableOnlyAfterPreparationAndLayoutFitsMinimumWindow() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LauncherPanel panel = new LauncherPanel(() -> {
            }, () -> {
            });
            assertFalse(panel.playEnabled());
            panel.state(new LauncherSession.State(LauncherSession.Phase.READY, "Ready to play", 100));
            assertTrue(panel.playEnabled());
            panel.account("Player");
            for (Dimension size : new Dimension[]{new Dimension(960, 600), new Dimension(760, 440)}) {
                panel.setSize(size);
                layout(panel);
                JButton play = findButton(panel);
                assertTrue(play.getWidth() >= 180);
                assertTrue(play.getHeight() >= 58);
                Point origin = SwingUtilities.convertPoint(play, 0, 0, panel);
                assertTrue(origin.x >= 0 && origin.y >= 0);
                assertTrue(origin.x + play.getWidth() <= panel.getWidth());
                assertTrue(origin.y + play.getHeight() <= panel.getHeight());
                BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = image.createGraphics();
                panel.printAll(graphics);
                graphics.dispose();
                try {
                    Path directory = Path.of("build/reports/launcher");
                    Files.createDirectories(directory);
                    ImageIO.write(image, "png", directory.resolve("preview-" + size.width + ".png").toFile());
                } catch (java.io.IOException error) {
                    throw new RuntimeException(error);
                }
            }
            panel.state(new LauncherSession.State(LauncherSession.Phase.LAUNCHING, "Starting Minecraft", 100));
            assertFalse(panel.playEnabled());
        });
    }

    private static void layout(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) if (child instanceof Container container) layout(container);
    }

    private static JButton findButton(Container parent) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton button) return button;
            if (child instanceof Container container) {
                JButton button = findButton(container);
                if (button != null) return button;
            }
        }
        return null;
    }
}
