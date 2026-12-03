package org.example.launcher;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * Presentation only; account, installation and Play behaviour remain in StartupController.
 */
final class LauncherPanel extends JPanel {
    private static final Color INK = new Color(244, 241, 250), MUTED = new Color(158, 153, 174), BRAND = new Color(192, 139, 255);
    private static final Font REGULAR = loadFont(false), BOLD = loadFont(true);
    private final BufferedImage backdrop = image("/assets/axial_cosmetics/textures/gui/title/sub_menu_background.png");
    private final BufferedImage icon = trim(image("/app-icon.png"));
    private final JPanel navigation = new Surface(20), dock = new Surface(24), feature = new Surface(20);
    private final JPanel windowControls = transparent(new GridLayout(1, 3, 1, 0));
    private final JLabel account = label("Player", 16, true, INK), status = label("Checking for updates", 12, false, INK);
    private final JLabel version = label("AxialClient " + AppBuildInfo.load().appVersion(), 11, false, MUTED);
    private final JLabel playingAs = label("PLAYING AS", 10, true, MUTED);
    private final JButton play = new ActionButton("Preparing…", true);
    private final JButton server, community, featureLink;
    private final JProgressBar progress = new JProgressBar(0, 100);
    private boolean retry;

    record WindowActions(Runnable minimise, Runnable maximise, Runnable close) {
    }

    LauncherPanel(Runnable onPlay, Runnable onRetry) {
        this(onPlay, onRetry, new WindowActions(() -> {
        }, () -> {
        }, () -> {
        }), uri -> {
        });
    }

    LauncherPanel(Runnable onPlay, Runnable onRetry, WindowActions window, Consumer<String> openLink) {
        setLayout(null);
        setPreferredSize(new Dimension(1120, 720));
        setBackground(new Color(11, 9, 17));
        dock.setName("launch-dock");
        feature.setName("cosmetics-feature");
        navigation.setLayout(new GridLayout(1, 4, 5, 0));
        navigation.setBorder(new EmptyBorder(7, 7, 7, 7));
        navigation.add(nav("Play", "Open Play", () -> play.requestFocusInWindow(), true));
        navigation.add(nav("Website ↗", "Open website", () -> openLink.accept("https://axialclient.com/"), false));
        navigation.add(nav("Discord ↗", "Open Discord", () -> openLink.accept("https://discord.gg/axial"), false));
        navigation.add(nav("Store ↗", "Open store", () -> openLink.accept("https://axialclient.com/store/"), false));
        add(navigation);
        windowControls.add(control("minimise", "Minimise window", window.minimise()));
        windowControls.add(control("maximise", "Maximise or restore window", window.maximise()));
        windowControls.add(control("close", "Close launcher", window.close()));
        add(windowControls);
        server = new ActionButton("<html><span style='color:#c08bff;font-size:10px'>AXIAL PRISONS</span><br><b>play.axialprisons.com</b></html>", false);
        server.setToolTipText("Copy server address");
        server.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection("play.axialprisons.com"), null);
                server.setToolTipText("Server address copied");
                server.setText("<html><span style='color:#c08bff;font-size:10px'>ADDRESS COPIED</span><br><b>play.axialprisons.com</b></html>");
            } catch (IllegalStateException error) {
                status.setText("Clipboard busy. Please try again.");
            }
        });
        community = new ActionButton("<html><span style='color:#c08bff;font-size:10px'>JOIN THE COMMUNITY ↗</span><br><b>discord.gg/axial</b></html>", false);
        community.addActionListener(e -> openLink.accept("https://discord.gg/axial"));
        add(server);
        add(community);
        feature.setLayout(new BorderLayout(16, 0));
        feature.setBorder(new EmptyBorder(8, 20, 8, 16));
        // Swing HTML converts CSS pixel sizes using platform display metrics. Plain
        // labels with our bundled font keep this compact card consistent on Windows.
        JPanel featureText = transparent(null);
        featureText.setLayout(new BoxLayout(featureText, BoxLayout.Y_AXIS));
        featureText.setName("cosmetics-description");
        featureText.add(Box.createVerticalGlue());
        featureText.add(label("AXIAL COSMETICS", 10, true, BRAND));
        featureText.add(Box.createVerticalStrut(3));
        featureText.add(label("The collection", 18, true, INK));
        featureText.add(Box.createVerticalStrut(3));
        featureText.add(label("Pets, headwear, backpacks & nametags", 11, false, MUTED));
        featureText.add(Box.createVerticalGlue());
        feature.add(featureText, BorderLayout.CENTER);
        featureLink = nav("Browse store ↗", "Browse cosmetics", () -> openLink.accept("https://axialclient.com/store/"), false);
        featureLink.setName("store-link");
        featureLink.setPreferredSize(new Dimension(146, 48));
        feature.add(featureLink, BorderLayout.EAST);
        add(feature);
        dock.setLayout(null);
        dock.add(playingAs);
        dock.add(account);
        dock.add(status);
        dock.add(version);
        progress.setUI(new javax.swing.plaf.basic.BasicProgressBarUI());
        progress.setForeground(BRAND);
        progress.setBackground(new Color(52, 43, 66));
        progress.setBorderPainted(false);
        progress.getAccessibleContext().setAccessibleName("Client preparation progress");
        dock.add(progress);
        play.setName("play");
        play.setFont(face(22, true));
        play.setEnabled(false);
        play.addActionListener(e -> {
            if (retry) onRetry.run();
            else onPlay.run();
        });
        dock.add(play);
        add(dock);
    }

    @Override
    public void doLayout() {
        int w = getWidth(), h = getHeight();
        navigation.setBounds((w - 440) / 2, 19, 440, 54);
        windowControls.setBounds(w - 112, 12, 100, 30);
        int sideWidth = Math.clamp((w - 470) / 2, 170, 240);
        int heroY = (int) (h * .35);
        server.setBounds(25, heroY, sideWidth, 76);
        community.setBounds(w - 25 - sideWidth, heroY, sideWidth, 76);
        int featureWidth = Math.min(560, w - 100);
        feature.setBounds((w - featureWidth) / 2, (int) (h * .60), featureWidth, h < 640 ? 80 : 94);
        int dockWidth = Math.min(940, w - 64);
        dock.setBounds((w - dockWidth) / 2, h - 124, dockWidth, 96);
        int buttonWidth = Math.clamp(dockWidth / 3, 210, 300);
        int buttonX = (dockWidth - buttonWidth) / 2;
        playingAs.setBounds(24, 23, buttonX - 40, 15);
        account.setBounds(24, 43, buttonX - 40, 24);
        play.setBounds(buttonX, 15, buttonWidth, 66);
        int detailX = buttonX + buttonWidth + 25, detailWidth = dockWidth - detailX - 22;
        status.setBounds(detailX, 23, detailWidth, 18);
        version.setBounds(detailX, 46, detailWidth, 15);
        progress.setBounds(detailX, 69, detailWidth, 3);
    }

    void account(String name) {
        account.setText(name);
        account.setToolTipText(name);
    }

    void state(LauncherSession.State state) {
        retry = state.phase() == LauncherSession.Phase.FAILED;
        status.setText(state.message());
        status.setToolTipText(state.message());
        progress.setValue(state.progress());
        play.setEnabled(state.phase() == LauncherSession.Phase.READY || retry);
        play.setText(retry ? "Retry" : state.phase() == LauncherSession.Phase.READY ? "PLAY" : state.phase() == LauncherSession.Phase.LAUNCHING ? "Launching…" : "Preparing…");
    }

    void linkError(String message) {
        status.setText(message);
        status.setToolTipText(message);
    }

    boolean playEnabled() {
        return play.isEnabled();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        quality(g);
        int w = getWidth(), h = getHeight();
        if (backdrop != null) {
            double scale = Math.max(w / (double) backdrop.getWidth(), h / (double) backdrop.getHeight());
            int bw = (int) (backdrop.getWidth() * scale), bh = (int) (backdrop.getHeight() * scale);
            g.drawImage(backdrop, (w - bw) / 2, (h - bh) / 2, bw, bh, null);
        }
        g.setPaint(new GradientPaint(0, 0, new Color(5, 4, 10, 180), 0, h, new Color(5, 4, 10, 225)));
        g.fillRect(0, 0, w, h);
        if (icon != null) g.drawImage(icon, 24, 23, 54, 32, null);
        int logoWidth = Math.min(330, (int) (w * .32));
        int logoHeight = icon == null ? 0 : logoWidth * icon.getHeight() / icon.getWidth();
        int logoY = (int) (h * (h < 640 ? .16 : .19));
        if (icon != null) g.drawImage(icon, (w - logoWidth) / 2, logoY, logoWidth, logoHeight, null);
        g.setFont(face(w < 1000 ? 35 : 43, true));
        g.setColor(INK);
        String wordmark = "AXIALCLIENT";
        int baseline = logoY + logoHeight + 40;
        g.drawString(wordmark, (w - g.getFontMetrics().stringWidth(wordmark)) / 2, baseline);
        g.setFont(face(11, false));
        g.setColor(new Color(217, 207, 234));
        String caption = "MINECRAFT 1.21.11  /  FABRIC";
        g.drawString(caption, (w - g.getFontMetrics().stringWidth(caption)) / 2, baseline + 24);
        g.setColor(new Color(255, 255, 255, 32));
        g.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g.dispose();
    }

    private static JButton nav(String text, String accessible, Runnable action, boolean active) {
        var button = new ActionButton(text, false);
        button.setSelected(active);
        button.getAccessibleContext().setAccessibleName(accessible);
        button.addActionListener(e -> action.run());
        return button;
    }

    private static JButton control(String kind, String accessible, Runnable action) {
        var button = new ActionButton("", false) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                quality(g);
                if (getModel().isRollover()) {
                    g.setColor(kind.equals("close") ? new Color(160, 48, 75) : new Color(70, 57, 87));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g.setColor(INK);
                g.setStroke(new BasicStroke(1.4f));
                int x = getWidth() / 2, y = getHeight() / 2;
                if (kind.equals("minimise")) g.drawLine(x - 5, y + 3, x + 5, y + 3);
                else if (kind.equals("maximise")) g.drawRect(x - 4, y - 4, 9, 9);
                else {
                    g.drawLine(x - 4, y - 4, x + 4, y + 4);
                    g.drawLine(x + 4, y - 4, x - 4, y + 4);
                }
                g.dispose();
            }
        };
        button.setName(kind);
        button.setToolTipText(accessible);
        button.getAccessibleContext().setAccessibleName(accessible);
        button.addActionListener(e -> action.run());
        return button;
    }

    private static class ActionButton extends JButton {
        private final boolean primary;

        ActionButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setUI(new javax.swing.plaf.basic.BasicButtonUI());
            setFont(face(13, true));
            setForeground(primary ? new Color(29, 15, 43) : INK);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setRolloverEnabled(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            boolean hover = getModel().isRollover() || isFocusOwner();
            if (primary) {
                Color top = isEnabled() ? (hover ? new Color(220, 183, 255) : new Color(206, 162, 255)) : new Color(101, 79, 128);
                g.setPaint(new GradientPaint(0, 0, top, getWidth(), getHeight(), isEnabled() ? new Color(158, 94, 229) : new Color(66, 49, 87)));
            } else
                g.setColor(isSelected() ? new Color(73, 47, 103, 230) : hover ? new Color(52, 40, 68, 245) : new Color(17, 14, 25, 235));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g.setColor(primary || isSelected() ? new Color(213, 173, 255, 130) : new Color(255, 255, 255, hover ? 50 : 25));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class Surface extends JPanel {
        private final int radius;

        Surface(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            g.setColor(new Color(15, 12, 23, 237));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g.setColor(new Color(184, 147, 224, 55));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g.dispose();
        }
    }

    private static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        var l = new JLabel(text);
        l.setFont(face(size, bold));
        l.setForeground(color);
        return l;
    }

    private static Font face(int size, boolean bold) {
        return (bold ? BOLD : REGULAR).deriveFont((float) size);
    }

    private static Font loadFont(boolean bold) {
        try (var in = LauncherPanel.class.getResourceAsStream("/assets/axial_cosmetics/font/" + (bold ? "inter-semibold.ttf" : "inter.ttf"))) {
            if (in != null) return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ignored) {
        }
        return new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, 14);
    }

    private static BufferedImage image(String resource) {
        try (var in = LauncherPanel.class.getResourceAsStream(resource)) {
            return in == null ? null : ImageIO.read(in);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static BufferedImage trim(BufferedImage source) {
        if (source == null) return null;
        int left = source.getWidth(), top = source.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < source.getHeight(); y++)
            for (int x = 0; x < source.getWidth(); x++) {
                if ((source.getRGB(x, y) >>> 24) > 12) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        return right < left ? source : source.getSubimage(left, top, right - left + 1, bottom - top + 1);
    }

    private static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }
}
