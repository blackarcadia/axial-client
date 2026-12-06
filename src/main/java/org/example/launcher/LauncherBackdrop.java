package org.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/**
 * Fast live resize, with the high-quality settled scene rendered off the Swing event thread.
 */
final class LauncherBackdrop {
    private final JComponent owner;
    private final BufferedImage source;
    private final Timer settle;
    private BufferedImage cached;
    private int requestedWidth, requestedHeight;
    private SwingWorker<BufferedImage, Void> worker;

    LauncherBackdrop(JComponent owner, BufferedImage source) {
        this.owner = owner;
        this.source = source;
        settle = new Timer(120, event -> renderSettled());
        settle.setRepeats(false);
    }

    void paint(Graphics2D graphics, int width, int height) {
        if (cached != null && cached.getWidth() == width && cached.getHeight() == height) {
            graphics.drawImage(cached, 0, 0, null);
        } else {
            paintScene(graphics, width, height, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            if (owner.isShowing() && (width != requestedWidth || height != requestedHeight)) {
                requestedWidth = width;
                requestedHeight = height;
                if (worker != null) worker.cancel(true);
                if (cached == null && worker == null) renderSettled();
                else settle.restart();
            }
        }
    }

    private void renderSettled() {
        int width = requestedWidth, height = requestedHeight;
        if (width <= 0 || height <= 0 || !owner.isShowing()) return;
        worker = new SwingWorker<>() {
            @Override
            protected BufferedImage doInBackground() {
                BufferedImage scene = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = scene.createGraphics();
                paintScene(graphics, width, height, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                graphics.dispose();
                return scene;
            }

            @Override
            protected void done() {
                if (isCancelled() || !owner.isShowing() || owner.getWidth() != width || owner.getHeight() != height)
                    return;
                try {
                    cached = get();
                    owner.repaint();
                } catch (CancellationException ignored) {
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException error) {
                    System.err.println("Launcher background cache unavailable: " + error.getCause());
                }
            }
        };
        worker.execute();
    }

    private void paintScene(Graphics2D graphics, int width, int height, Object interpolation) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setColor(new Color(11, 9, 17));
        g.fillRect(0, 0, width, height);
        if (source != null) {
            double scale = Math.max(width / (double) source.getWidth(), height / (double) source.getHeight());
            int w = (int) Math.ceil(source.getWidth() * scale), h = (int) Math.ceil(source.getHeight() * scale);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
            g.drawImage(source, (width - w) / 2, (height - h) / 2, w, h, null);
        }
        g.setPaint(new GradientPaint(0, 0, new Color(5, 4, 10, 165), 0, height, new Color(5, 4, 10, 225)));
        g.fillRect(0, 0, width, height);
        g.dispose();
    }

    void stop() {
        settle.stop();
        if (worker != null) worker.cancel(true);
        requestedWidth = 0;
        requestedHeight = 0;
    }
}
