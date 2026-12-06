package org.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/** A cached banner with brief, occasional light sweeps rather than a permanent render loop. */
final class LauncherPromotionCard extends JPanel {
    private final BufferedImage bundled = LauncherPanel.PROMOTION_ARTWORK;
    private LauncherImage banner = new LauncherImage(bundled), previous;
    private LauncherPromotion.Content content = LauncherPromotion.DEFAULT;
    private final JLabel eyebrow = text(10, true), title = text(27, true);
    private final JTextArea description = new JTextArea();
    private final LauncherPanel.ActionButton button;
    private final JPanel words = new JPanel(null);
    private java.util.List<LauncherPromotion.Loaded> slides = java.util.List.of(new LauncherPromotion.Loaded(LauncherPromotion.DEFAULT, null));
    private int slideIndex;
    private final Timer rotation = new Timer(8000, event -> nextSlide());
    private boolean hovered;
    private double reveal = 1, sweep = -1, hover;

    LauncherPromotionCard(Consumer<String> openLink) {
        setName("cosmetics-feature");
        setLayout(null); setOpaque(false);
        description.setFont(LauncherPanel.face(12, false));
        description.setOpaque(false); description.setEditable(false); description.setFocusable(false);
        description.setLineWrap(true); description.setWrapStyleWord(true);
        words.setName("cosmetics-description"); words.setOpaque(false);
        words.add(eyebrow); words.add(title); words.add(description); add(words);
        button = new LauncherPanel.ActionButton(content.button(), false);
        button.setName("store-link");
        button.addActionListener(e -> openLink.accept(content.link().toString()));
        add(button);
        var motion = new java.awt.event.MouseAdapter() {
            private void update(java.awt.event.MouseEvent event, boolean entering) {
                Point point = SwingUtilities.convertPoint(event.getComponent(), event.getPoint(), LauncherPromotionCard.this);
                hovered = entering || contains(point);
                Container parent = getParent();
                if (parent instanceof LauncherPanel panel) panel.requestAnimation();
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent event) { update(event, true); }
            @Override public void mouseExited(java.awt.event.MouseEvent event) { update(event, false); }
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (!(event.getComponent() instanceof JButton) && SwingUtilities.isLeftMouseButton(event))
                    openLink.accept(content.link().toString());
            }
        };
        for (JComponent target : new JComponent[]{this, words, eyebrow, title, description, button}) {
            target.addMouseListener(motion);
            target.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        apply(new LauncherPromotion.Loaded(content, bundled));
    }

    private static JLabel text(int size, boolean bold) {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setFont(LauncherPanel.face(size, bold)); label.setForeground(Color.WHITE);
        return label;
    }

    @Override public void setVisible(boolean visible) { if (!visible) hovered = false; super.setVisible(visible); }

    @Override public void addNotify() { super.addNotify(); rotation.start(); }
    @Override public void removeNotify() { rotation.stop(); super.removeNotify(); }

    void slides(java.util.List<LauncherPromotion.Loaded> incoming) {
        if (incoming.isEmpty() || incoming.size() > 5) throw new IllegalArgumentException("Use one to five slides");
        slides = java.util.List.copyOf(incoming);
        slideIndex = 0;
        apply(slides.get(0));
        rotation.restart();
    }

    void nextSlide() {
        if (!isShowing() || slides.size() < 2 || hovered || button.isFocusOwner()) return;
        slideIndex = (slideIndex + 1) % slides.size();
        apply(slides.get(slideIndex));
        if (getParent() instanceof LauncherPanel panel) panel.requestAnimation();
    }

    void apply(LauncherPromotion.Loaded loaded) {
        previous = banner;
        banner = new LauncherImage(loaded.image() == null ? bundled : loaded.image());
        reveal = isShowing() ? 0 : 1;
        content = loaded.content();
        eyebrow.setText(content.eyebrow()); eyebrow.setForeground(new Color(216, 180, 255));
        title.setText(content.title()); title.setToolTipText(content.title());
        description.setText(content.description()); description.setToolTipText(content.description());
        description.setForeground(new Color(221, 211, 232));
        button.setText(content.button()); button.getAccessibleContext().setAccessibleName(content.button());
        revalidate(); repaint();
    }

    void shine() { sweep = 0; }

    boolean advance(double elapsed) {
        double next = LauncherMotion.approach(hover, hovered || button.isFocusOwner() ? 1 : 0, elapsed, 150);
        boolean active = next != hover;
        hover = next;
        if (reveal < 1) { reveal = Math.min(1, reveal + elapsed / 650); active = true; }
        else previous = null;
        if (sweep >= 0) { sweep += elapsed / 1800; if (sweep >= 1) sweep = -1; active = true; }
        if (active) repaint();
        return active;
    }

    @Override public void doLayout() {
        int margin = getHeight() < 180 ? 20 : 27;
        int textWidth = Math.max(1, (int) (getWidth() * .78) - margin);
        words.setBounds(margin, margin - 2, textWidth, 88);
        eyebrow.setBounds(0, 0, textWidth, 15);
        title.setBounds(0, 15, textWidth, 40);
        // Fit long remotely supplied headlines without changing the layout.
        float size = getHeight() < 180 ? 23 : 27;
        while (size > 16 && title.getFontMetrics(LauncherPanel.face((int) size, true)).stringWidth(content.title()) > textWidth) size--;
        title.setFont(LauncherPanel.face((int) size, true));
        description.setBounds(0, 57, textWidth, 30);
        button.setBounds(margin, getHeight() - margin - 35,
                Math.min(getWidth() - margin * 2, Math.max(175, button.getPreferredSize().width + 12)), 35);
    }

    @Override protected void paintChildren(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setComposite(AlphaComposite.SrcOver.derive((float) Math.min(1, .2 + reveal * .8)));
        super.paintChildren(g); g.dispose();
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape shape = new RoundRectangle2D.Double(.5, .5, getWidth() - 1, getHeight() - 1, 24, 24);
        g.clip(shape);
        g.setColor(new Color(24, 15, 39)); g.fillRect(0, 0, getWidth(), getHeight());
        if (previous != null && reveal < 1) paintBanner(g, previous, 1);
        paintBanner(g, banner, reveal);
        g.setPaint(new GradientPaint(0, 0, new Color(12, 8, 23, 225), getWidth() * .85f, 0, new Color(12, 8, 23, 5)));
        g.fillRect(0, 0, getWidth(), getHeight());
        if (sweep >= 0) {
            float x = (float) ((getWidth() + 200) * sweep - 100);
            g.setPaint(new LinearGradientPaint(x - 80, 0, x + 80, getHeight(), new float[]{0, .5f, 1},
                    new Color[]{new Color(230, 200, 255, 0), new Color(230, 200, 255, 38), new Color(230, 200, 255, 0)}));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        if (slides.size() > 1) {
            int start = getWidth() - 22 - slides.size() * 15;
            for (int i = 0; i < slides.size(); i++) {
                g.setColor(i == slideIndex ? new Color(235, 211, 255) : new Color(235, 211, 255, 80));
                g.fillOval(start + i * 15, getHeight() - 25, 6, 6);
            }
        }
        g.setClip(null); g.setColor(new Color(208, 165, 255, (int) (80 + 75 * hover))); g.draw(shape); g.dispose();
    }

    private void paintBanner(Graphics2D graphics, LauncherImage image, double alpha) {
        if (image == null) return;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setComposite(AlphaComposite.SrcOver.derive((float) alpha));
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        // Fit the complete artwork, including its corners, inside the rounded card.
        // Hover highlights the frame rather than zooming and cropping the image.
        double density = LauncherImage.density(g);
        BufferedImage fitted = image.fit((int) ((getWidth() - 16) * density), (int) ((getHeight() - 16) * density));
        if (fitted != null) {
            int w = (int) (fitted.getWidth() / density), h = (int) (fitted.getHeight() / density);
            g.drawImage(fitted, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        }
        g.dispose();
    }
}
