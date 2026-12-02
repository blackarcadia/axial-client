package org.example.launcher;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Launcher presentation only; installations and authentication stay in the existing services.
 */
final class LauncherPanel extends JPanel {
    private static final Color INK = new Color(238, 240, 246), MUTED = new Color(164, 171, 188), BRAND = new Color(190, 139, 242);
    private final JLabel status = new JLabel("Checking for updates"), account = new JLabel("Minecraft account"), version = new JLabel();
    private final JProgressBar progress = new JProgressBar(0, 100);
    private final JButton play = new JButton("Preparing…");
    private final BufferedImage backdrop = image("/assets/axial_cosmetics/textures/gui/title/main_menu_background.png");
    private boolean retry;

    LauncherPanel(Runnable onPlay, Runnable onRetry) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(960, 600));
        setBackground(new Color(15, 18, 25));
        JPanel header = transparent(new BorderLayout());
        header.setBorder(new EmptyBorder(22, 28, 20, 28));
        JLabel brand = label("AxialClient", 24, true, INK);
        var icon = image("/app-icon.png");
        if (icon != null) {
            brand.setIcon(new ImageIcon(icon.getScaledInstance(38, 38, Image.SCALE_SMOOTH)));
            brand.setIconTextGap(12);
        }
        header.add(brand, BorderLayout.WEST);
        version.setFont(face(12, false));
        version.setForeground(MUTED);
        version.setText(AppBuildInfo.load().appVersion());
        header.add(version, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        JPanel hero = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;
        c.insets = new Insets(0, 40, 14, 30);
        hero.add(label("AxialClient", 46, true, INK), c);
        c.gridy = 1;
        hero.add(label("Minecraft 1.21.11 · Fabric", 16, false, new Color(212, 215, 226)), c);
        add(hero, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(28, 18));
        footer.setBackground(new Color(20, 24, 33));
        footer.setBorder(new EmptyBorder(22, 28, 24, 28));
        JPanel details = transparent(new BorderLayout(0, 10));
        account.setForeground(MUTED);
        account.setFont(face(13, false));
        details.add(account, BorderLayout.NORTH);
        status.setForeground(INK);
        status.setFont(face(14, false));
        status.setBorder(new EmptyBorder(0, 0, 0, 0));
        details.add(status, BorderLayout.CENTER);
        progress.setForeground(BRAND);
        progress.setBackground(new Color(47, 52, 66));
        progress.setBorderPainted(false);
        progress.setPreferredSize(new Dimension(300, 5));
        progress.getAccessibleContext().setAccessibleName("Client preparation progress");
        details.add(progress, BorderLayout.SOUTH);
        play.setFont(face(19, true));
        play.setForeground(new Color(27, 17, 40));
        play.setBackground(BRAND);
        play.setOpaque(true);
        play.setBorder(new EmptyBorder(14, 38, 14, 38));
        play.setFocusPainted(false);
        play.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        play.setEnabled(false);
        play.setPreferredSize(new Dimension(180, 58));
        play.addActionListener(event -> {
            if (retry) onRetry.run();
            else onPlay.run();
        });
        footer.add(details, BorderLayout.CENTER);
        footer.add(play, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    void account(String name) {
        account.setText("Minecraft account: " + name);
    }

    void state(LauncherSession.State state) {
        retry = state.phase() == LauncherSession.Phase.FAILED;
        status.setText(state.message());
        status.setToolTipText(state.message());
        progress.setValue(state.progress());
        play.setEnabled(state.phase() == LauncherSession.Phase.READY || retry);
        play.setText(retry ? "Retry" : state.phase() == LauncherSession.Phase.READY ? "Play" : state.phase() == LauncherSession.Phase.LAUNCHING ? "Launching…" : "Preparing…");
    }

    boolean playEnabled() {
        return play.isEnabled();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (backdrop != null) {
            double scale = Math.max(getWidth() / (double) backdrop.getWidth(), getHeight() / (double) backdrop.getHeight());
            int w = (int) (backdrop.getWidth() * scale), h = (int) (backdrop.getHeight() * scale);
            g.drawImage(backdrop, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        }
        g.setPaint(new GradientPaint(0, 0, new Color(9, 12, 20, 205), getWidth(), getHeight(), new Color(9, 12, 20, 100)));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
    }

    private static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(face(size, bold));
        l.setForeground(color);
        return l;
    }

    private static Font face(int size, boolean bold) {
        try (var in = LauncherPanel.class.getResourceAsStream("/assets/axial_cosmetics/font/" + (bold ? "inter-semibold.ttf" : "inter.ttf"))) {
            if (in != null) return Font.createFont(Font.TRUETYPE_FONT, in).deriveFont((float) size);
        } catch (Exception ignored) {
        }
        return new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size);
    }

    private static BufferedImage image(String resource) {
        try (var in = LauncherPanel.class.getResourceAsStream(resource)) {
            return in == null ? null : ImageIO.read(in);
        } catch (Exception ignored) {
            return null;
        }
    }
}
