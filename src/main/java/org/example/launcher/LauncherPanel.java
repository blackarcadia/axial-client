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
    private static final BufferedImage BACKGROUND = image("/assets/axial_cosmetics/textures/gui/title/sub_menu_background.png");
    private static final BufferedImage ICON = trim(image("/assets/axial_cosmetics/textures/gui/title/launcher_logo.png"));
    static final BufferedImage PROMOTION_ARTWORK = image("/launcher/cosmetics-banner.png");
    private final LauncherBackdrop backdrop = new LauncherBackdrop(this, BACKGROUND);
    private final BufferedImage icon = ICON;
    private final LauncherImage headerIcon = new LauncherImage(ICON), heroIcon = new LauncherImage(ICON);
    private final JPanel navigation = new Surface(20) {
        @Override protected void paintChildren(Graphics graphics) {
            super.paintChildren(graphics);
            if (LauncherPanel.this.christmas) {
                Graphics2D cap = (Graphics2D) graphics.create();
                cap.clip(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                LauncherSnow.paintCap(cap, getWidth(), false);
                cap.dispose();
            }
        }
    };
    private final JPanel dock = new Surface(24);
    private final JPanel windowControls = transparent(new GridLayout(1, 3, 1, 0));
    private final LauncherAccountPicker account = new LauncherAccountPicker();
    private final JLabel status = label("Checking for updates", 12, false, INK);
    private final JButton gameVersion = new ActionButton("Minecraft 1.21.11 →",false);
    private final LauncherVersionsPanel versionsPage = new LauncherVersionsPanel();
    private Runnable onVersions = this::showVersions;
    private MinecraftVersion selectedVersion=MinecraftVersion.V1_21_11;
    private final JLabel version = label("AxialClient " + AppBuildInfo.load().appVersion(), 11, false, MUTED);
    private final JButton play = new LauncherLaunchButton();
    private final LauncherPromotionCard feature;
    private LauncherPromotion promotion;
    private final AnimatedProgress progress = new AnimatedProgress();
    private final Timer pulse = new Timer(16, event -> animate());
    private final Timer shineWake = new Timer(6800, event -> startShine());
    private final java.util.List<ActionButton> buttons = new java.util.ArrayList<>();
    private long lastFrame;
    private double entrance = 1;
    private boolean retry;
    private boolean accountBusy;
    private LauncherSession.State sessionState = new LauncherSession.State(LauncherSession.Phase.NEW,"Starting launcher",0);
    private boolean secondaryVisible, christmas;
    private final LauncherSnow snow = new LauncherSnow();
    private long snowLastFrame;
    private final Timer snowPulse = new Timer(33, event -> animateSnow());
    private JComponent websiteContent, settingsContent;
    private final JButton playTab, websiteTab, settingsTab, versionsTab;

    record WindowActions(Runnable minimise, Runnable maximise, Runnable close) {
    }

    // Called before creating the window so image decoding, alpha trimming and
    // font initialization never compete with the first interactive frames.
    static void preloadArtwork() { LauncherLaunchButton.preloadArtwork(); }

    LauncherPanel(Runnable onPlay, Runnable onRetry) {
        this(onPlay, onRetry, new WindowActions(() -> {
        }, () -> {
        }, () -> {
        }), uri -> {
        });
    }

    LauncherPanel(Runnable onPlay, Runnable onRetry, WindowActions window, Consumer<String> openLink) {
        this(onPlay, onRetry, window, openLink, () -> {
        }, () -> {
        });
    }

    LauncherPanel(Runnable onPlay, Runnable onRetry, WindowActions window, Consumer<String> openLink,
                  Runnable onWebsite, Runnable onPlayTab) {
        this(onPlay, onRetry, window, openLink, onWebsite, onPlayTab, () -> {});
    }

    LauncherPanel(Runnable onPlay, Runnable onRetry, WindowActions window, Consumer<String> openLink,
                  Runnable onWebsite, Runnable onPlayTab, Runnable onSettings) {
        setLayout(null);
        setPreferredSize(new Dimension(1120, 720));
        setBackground(new Color(11, 9, 17));
        dock.setName("launch-dock");
        feature = new LauncherPromotionCard(openLink);
        navigation.setLayout(new GridLayout(1, 6, 5, 0));
        navigation.setBorder(new EmptyBorder(7, 7, 7, 7));
        playTab = nav("Play", "Return to Play", () -> {
            onPlayTab.run();
            play.requestFocusInWindow();
        }, true);
        settingsTab = nav("Settings", "Configure Minecraft and client sounds", onSettings, false);
        versionsTab = nav("Versions", "Choose Minecraft version", () -> onVersions.run(), false);
        versionsTab.setName("versions-tab");
        settingsTab.setName("settings-tab");
        websiteTab = nav("Website", "View Axial Prisons website", onWebsite, false);
        playTab.setName("play-tab");
        websiteTab.setName("website-tab");
        navigation.add(playTab);
        navigation.add(versionsTab);
        navigation.add(settingsTab);
        navigation.add(websiteTab);
        navigation.add(nav("Discord ↗", "Open Discord", () -> openLink.accept("https://discord.gg/axial"), false));
        navigation.add(nav("Store ↗", "Open store", () -> openLink.accept("https://axialclient.com/store/"), false));
        for (Component child : navigation.getComponents()) ((ActionButton) child).quiet = true;
        add(navigation);
        windowControls.add(control("minimise", "Minimise window", window.minimise()));
        windowControls.add(control("maximise", "Maximise or restore window", window.maximise()));
        windowControls.add(control("close", "Close launcher", window.close()));
        add(windowControls);
        add(feature);
        add(versionsPage);versionsPage.setVisible(false);
        dock.setLayout(null);
        dock.add(account);
        dock.add(status);
        dock.add(version);
        gameVersion.setName("minecraft-version");
        gameVersion.setFont(face(11,false));
        gameVersion.setForeground(INK);
        gameVersion.setBackground(new Color(34,27,47));
        gameVersion.setToolTipText("Choose Minecraft version");
        gameVersion.getAccessibleContext().setAccessibleName("Minecraft version");
        ((ActionButton)gameVersion).quiet=true;
        gameVersion.addActionListener(event -> onVersions.run());
        dock.add(gameVersion);
        progress.setForeground(BRAND);
        progress.setBackground(new Color(52, 43, 66));
        progress.setBorderPainted(false);
        progress.getAccessibleContext().setAccessibleName("Client preparation progress");
        dock.add(progress);
        play.setName("play");
        play.setEnabled(false);
        play.addActionListener(e -> {
            if (retry) onRetry.run();
            else onPlay.run();
        });
        dock.add(play);
        add(dock);
        collectButtons(this);
        pulse.setCoalesce(true);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        entrance = 0;
        shineWake.start();
        promotion = new LauncherPromotion();
        LauncherPromotion currentPromotion = promotion;
        promotion.start(loaded -> SwingUtilities.invokeLater(() -> {
            if (promotion == currentPromotion) { feature.slides(loaded); requestAnimation(); }
        }), enabled -> SwingUtilities.invokeLater(() -> {
            if (promotion == currentPromotion) christmas(enabled);
        }));
        if (christmas) startSnow();
        SwingUtilities.invokeLater(this::requestAnimation);
    }

    @Override
    public void removeNotify() {
        pulse.stop();
        snowPulse.stop();
        shineWake.stop();
        if (promotion != null) { promotion.close(); promotion = null; }
        backdrop.stop();
        super.removeNotify();
    }

    private void collectButtons(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof ActionButton button) buttons.add(button);
            else if (child instanceof Container nested) collectButtons(nested);
        }
    }

    void requestAnimation() {
        if (isShowing() && !pulse.isRunning()) {
            lastFrame = System.nanoTime();
            pulse.start();
        }
    }

    void christmas(boolean enabled) {
        christmas = enabled;
        for (ActionButton button : buttons) button.christmas = enabled && button == play;
        if (enabled && !secondaryVisible) startSnow(); else snowPulse.stop();
        repaint();
    }

    private void startSnow() {
        if (isShowing() && !snowPulse.isRunning()) { snowLastFrame = System.nanoTime(); snowPulse.start(); }
    }

    private void animateSnow() {
        if (!christmas || secondaryVisible || !isShowing()) { snowPulse.stop(); return; }
        long now = System.nanoTime();
        double elapsed = Math.min(64, (now - snowLastFrame) / 1_000_000.0);
        snowLastFrame = now;
        Window owner = SwingUtilities.getWindowAncestor(this);
        if (owner instanceof Frame frame && (frame.getExtendedState() & Frame.ICONIFIED) != 0) return;
        snow.advance(elapsed);
        repaint();
    }

    @Override protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (christmas && !secondaryVisible) snow.paint((Graphics2D) graphics, getWidth(), getHeight());
    }

    private void startShine() {
        if (!isShowing() || secondaryVisible) return;
        feature.shine();
        int index = 0;
        for (ActionButton button : buttons)
            if (button.isShowing() && !button.quiet) button.shineMillis = -90 * index++;
        requestAnimation();
    }

    private void animate() {
        if (!isShowing()) {
            pulse.stop();
            return;
        }
        long now = System.nanoTime();
        double elapsed = Math.min(64, (now - lastFrame) / 1_000_000.0);
        lastFrame = now;
        boolean active = false;
        if (entrance < 1 && !secondaryVisible) {
            entrance = Math.min(1, entrance + elapsed / 600);
            repaint();
            active = true;
        }
        for (ActionButton button : buttons)
            if (button.isShowing() && button.advance(elapsed)) {
                button.repaint();
                active = true;
            }
        if (progress.isShowing() && progress.advance(elapsed)) {
            progress.repaint();
            active = true;
        }
        if (feature.isShowing()) active |= feature.advance(elapsed);
        if (!active) pulse.stop();
    }

    void showSettings(JComponent content) {
        account.dismiss();
        versionsPage.setVisible(false);versionsTab.setSelected(false);
        if (settingsContent != content) {
            if (settingsContent != null) remove(settingsContent);
            settingsContent = content; add(content);
            buttons.clear(); collectButtons(this);
        }
        if (websiteContent != null) websiteContent.setVisible(false);
        secondaryVisible = true; snowPulse.stop();
        playTab.setSelected(false); websiteTab.setSelected(false); settingsTab.setSelected(true);
        feature.setVisible(false); dock.setVisible(false); content.setVisible(true);
        doLayout(); revalidate(); repaint(); requestAnimation();
    }

    void showWebsite(JComponent content) {
        account.dismiss();
        versionsPage.setVisible(false);versionsTab.setSelected(false);
        if (settingsContent != null) settingsContent.setVisible(false);
        settingsTab.setSelected(false);
        if (websiteContent != content) {
            if (websiteContent != null) remove(websiteContent);
            websiteContent = content;
            add(content);
            buttons.clear();
            collectButtons(this);
        }
        secondaryVisible = true;
        snowPulse.stop();
        christmas(christmas);
        playTab.setSelected(false);
        websiteTab.setSelected(true);
        for (JComponent body : new JComponent[]{feature, dock}) body.setVisible(false);
        content.setVisible(true);
        doLayout();
        revalidate();
        repaint();
        requestAnimation();
    }

    void showPlay() {
        versionsPage.setVisible(false);versionsTab.setSelected(false);
        settingsTab.setSelected(false);
        if (settingsContent != null) settingsContent.setVisible(false);
        secondaryVisible = false;
        if (christmas) startSnow();
        playTab.setSelected(true);
        websiteTab.setSelected(false);
        if (websiteContent != null) websiteContent.setVisible(false);
        for (JComponent body : new JComponent[]{feature, dock}) body.setVisible(true);
        entrance = 0;
        doLayout();
        revalidate();
        repaint();
        requestAnimation();
    }

    void onVersions(Runnable action) {onVersions=action;}

    void showVersions() {
        account.dismiss();
        if(settingsContent!=null)settingsContent.setVisible(false);
        if(websiteContent!=null)websiteContent.setVisible(false);
        secondaryVisible=true;snowPulse.stop();
        playTab.setSelected(false);settingsTab.setSelected(false);websiteTab.setSelected(false);versionsTab.setSelected(true);
        feature.setVisible(false);dock.setVisible(true);versionsPage.setVisible(true);
        doLayout();revalidate();repaint();requestAnimation();
    }

    @Override
    public void doLayout() {
        int w = getWidth(), h = getHeight();
        if (websiteContent != null) websiteContent.setBounds(18, 92, Math.max(0, w - 36), Math.max(0, h - 110));
        if (settingsContent != null) settingsContent.setBounds(18, 92, Math.max(0, w - 36), Math.max(0, h - 110));
        double heightBlend = LauncherMotion.fraction((h - 560) / 160.0);
        int navWidth=Math.min(660,w-240);
        navigation.setBounds((w - navWidth) / 2, 19, navWidth, 54);
        versionsPage.setBounds(18,92,Math.max(0,w-36),Math.max(0,h-234));
        windowControls.setBounds(w - 112, 12, 100, 30);
        int featureWidth = Math.min(940, w - 64);
        int featureHeight = (int) Math.round(LauncherMotion.mix(162, 192, heightBlend));
        feature.setBounds((w - featureWidth) / 2, h - 148 - featureHeight, featureWidth, featureHeight);
        int dockWidth = Math.min(940, w - 64);
        dock.setBounds((w - dockWidth) / 2, h - 124, dockWidth, 96);
        int buttonWidth = Math.clamp(dockWidth / 3, 210, 300);
        int buttonX = (dockWidth - buttonWidth) / 2;
        account.setBounds(14, 15, buttonX - 28, 66);
        play.setBounds(buttonX, 15, buttonWidth, 66);
        int detailX = buttonX + buttonWidth + 25, detailWidth = dockWidth - detailX - 22;
        status.setBounds(detailX, 23, detailWidth, 18);
        gameVersion.setBounds(detailX, 44, Math.min(detailWidth,155), 22);
        version.setBounds(detailX, 76, detailWidth, 12);
        progress.setBounds(detailX, 69, detailWidth, 3);
    }

    void versions(MinecraftVersion selected,Consumer<MinecraftVersion> choose) {
        setVersion(selected);
        versionsPage.versions(selected,next->{setVersion(next);choose.accept(next);});
    }
    void setVersion(MinecraftVersion selected) {
        selectedVersion=selected;gameVersion.setText("Minecraft "+selected.id()+" →");versionsPage.selection(selected);
        repaint();
    }

    void account(String name) {
        account.setText(name);
        account.setToolTipText(name);
    }

    void accounts(LauncherAccounts.Snapshot snapshot, Consumer<LauncherAccounts.Entry> choose, Runnable add) {
        account.accounts(snapshot,choose,add);
    }

    void accountBusy(boolean busy) {
        accountBusy=busy;
        state(sessionState);
    }

    void state(LauncherSession.State state) {
        sessionState=state;
        retry = state.phase() == LauncherSession.Phase.FAILED;
        status.setText(state.message());
        status.setToolTipText(state.message());
        progress.setValue(state.progress());
        progress.busy = state.phase() == LauncherSession.Phase.PREPARING || state.phase() == LauncherSession.Phase.LAUNCHING;
        play.setEnabled(!accountBusy && (state.phase() == LauncherSession.Phase.READY || retry));
        account.setEnabled(!accountBusy && state.phase()!=LauncherSession.Phase.LAUNCHING
                && state.phase()!=LauncherSession.Phase.LAUNCHED && state.phase()!=LauncherSession.Phase.CLOSED);
        versionsPage.selectionAllowed(state.phase()==LauncherSession.Phase.NEW||state.phase()==LauncherSession.Phase.READY||state.phase()==LauncherSession.Phase.FAILED);
        play.setText(retry ? "Retry" : state.phase() == LauncherSession.Phase.READY ? "LAUNCH" : state.phase() == LauncherSession.Phase.LAUNCHING ? "Launching…" : "Preparing…");
        requestAnimation();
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
        backdrop.paint(g, w, h);
        // The short entrance affects artwork only, leaving interactive targets fixed.
        if (icon != null) {
            double density = LauncherImage.density(g);
            BufferedImage fitted = headerIcon.fit(Integer.MAX_VALUE, (int) (48 * density));
            g.drawImage(fitted, 24, 14, (int) (fitted.getWidth() / density), 48, null);
        }
        if (!secondaryVisible) {
            Graphics2D hero = (Graphics2D) g.create();
            double reveal = 1 - Math.pow(1 - entrance, 3);
            hero.setComposite(AlphaComposite.SrcOver.derive((float) reveal));
            hero.translate(0, (1 - reveal) * 12);
            int logoY = (int) (h * LauncherMotion.mix(.16, .19, (h - 560) / 160.0));
            int availableHeight = Math.max(1, feature.getY() - logoY - 38);
            int availableWidth = Math.min(360, (int) (w * .40));
            int logoHeight = 0;
            if (icon != null) {
                double density = LauncherImage.density(hero);
                BufferedImage fitted = heroIcon.fit((int) (availableWidth * density), (int) (availableHeight * density));
                int logoWidth = (int) (fitted.getWidth() / density);
                logoHeight = (int) (fitted.getHeight() / density);
                hero.drawImage(fitted, (w - logoWidth) / 2, logoY, logoWidth, logoHeight, null);
            }
            hero.setFont(face(11, false));
            hero.setColor(new Color(217, 207, 234));
            String caption = "MINECRAFT "+selectedVersion.id()+"  /  FABRIC";
            hero.drawString(caption, (w - hero.getFontMetrics().stringWidth(caption)) / 2, logoY + logoHeight + 22);
            hero.dispose();
        }
        g.setColor(new Color(255, 255, 255, 32));
        g.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g.dispose();
    }

    static JButton browserAction(String text, String accessible, Runnable action) {
        return nav(text, accessible, action, false);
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
                syncHidden();
                if (hover > .001) {
                    g.setColor(LauncherMotion.blend(new Color(70, 57, 87, 0), kind.equals("close") ? new Color(160, 48, 75) : new Color(70, 57, 87), hover));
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

    static class ActionButton extends JButton {
        private final boolean primary;
        private boolean quiet, christmas;
        protected double hover, pressed, enabledAmount = 1;
        private double shineMillis = Double.NaN;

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
            getModel().addChangeListener(event -> wake());
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent event) {
                    wake();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    wake();
                }
            });
        }

        private void wake() {
            Container parent = getParent();
            while (parent != null && !(parent instanceof LauncherPanel)) parent = parent.getParent();
            if (parent instanceof LauncherPanel panel) panel.requestAnimation();
        }

        boolean advance(double elapsed) {
            double h = LauncherMotion.approach(hover, isEnabled() && (getModel().isRollover() || isFocusOwner()) ? 1 : 0, elapsed, 100);
            double p = LauncherMotion.approach(pressed, getModel().isPressed() && getModel().isArmed() ? 1 : 0, elapsed, 60);
            double e = LauncherMotion.approach(enabledAmount, isEnabled() ? 1 : 0, elapsed, 95);
            boolean changed = h != hover || p != pressed || e != enabledAmount;
            hover = h;
            pressed = p;
            enabledAmount = e;
            if (!Double.isNaN(shineMillis)) {
                shineMillis += elapsed;
                if (shineMillis >= 1250) shineMillis = Double.NaN;
                changed = true;
            }
            return changed;
        }

        protected void syncHidden() {
            if (!isShowing()) {
                hover = isEnabled() && getModel().isRollover() ? 1 : 0;
                pressed = getModel().isPressed() ? 1 : 0;
                enabledAmount = isEnabled() ? 1 : 0;
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            syncHidden();
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            double inset = pressed * 1.6;
            double lift = hover * (1 - pressed);
            g.translate(0, -lift);
            Shape shape = new java.awt.geom.RoundRectangle2D.Double(inset, inset + 1,
                    getWidth() - 1 - 2 * inset, getHeight() - 3 - 2 * inset, 17, 17);
            if (primary) {
                Color top = LauncherMotion.blend(new Color(101, 79, 128), LauncherMotion.blend(new Color(207, 165, 255), new Color(227, 196, 255), hover), enabledAmount);
                Color bottom = LauncherMotion.blend(new Color(66, 49, 87), new Color(151, 84, 222), enabledAmount);
                g.setPaint(new GradientPaint(0, 0, top, getWidth(), getHeight(), bottom));
            } else {
                Color base = isSelected() ? new Color(72, 45, 100, 230) : new Color(17, 14, 25, quiet ? 0 : 220);
                g.setColor(LauncherMotion.blend(base, new Color(60, 43, 80, 240), hover));
            }
            g.fill(shape);
            if (!Double.isNaN(shineMillis) && shineMillis >= 0) {
                Graphics2D sheen = (Graphics2D) g.create();
                sheen.clip(shape);
                float band = Math.max(40, getWidth() * .24f);
                float center = (float) (-band - getHeight() + (getWidth() + 2 * band + getHeight()) * shineMillis / 1250);
                sheen.setPaint(new LinearGradientPaint(center - band, 0, center + band, getHeight(),
                        new float[]{0, .38f, .5f, .62f, 1},
                        new Color[]{new Color(255,255,255,0), new Color(215,225,255,12),
                                new Color(255,255,255, primary ? 85 : 40), new Color(215,225,255,12), new Color(255,255,255,0)}));
                sheen.fill(shape);
                sheen.dispose();
            }
            int alpha = (int) LauncherMotion.mix(quiet && !isSelected() ? 0 : 35, 110, hover);
            g.setColor(primary || isSelected() ? new Color(222, 190, 255, 115) : new Color(203, 177, 236, alpha));
            g.draw(shape);
            if (primary) {
                g.setColor(new Color(255, 255, 255, (int) (45 * enabledAmount)));
                g.draw(new java.awt.geom.Line2D.Double(13, inset + 2, getWidth() - 13, inset + 2));
            }
            if (christmas) {
                Graphics2D cap = (Graphics2D) g.create();
                cap.clip(shape);
                cap.translate(inset, inset);
                LauncherSnow.paintCap(cap, (int) Math.round(getWidth() - 2 * inset), primary);
                cap.dispose();
            }
            g.dispose();
            Graphics2D text = (Graphics2D) graphics.create();
            text.translate(0, pressed - lift);
            paintContent(text);
            text.dispose();
        }

        protected void paintContent(Graphics2D graphics) {
            super.paintComponent(graphics);
        }
    }

    private static final class AnimatedProgress extends JProgressBar {
        private double displayed, sweep;
        private boolean busy = true;

        boolean advance(double elapsed) {
            double next = LauncherMotion.approach(displayed, getValue(), elapsed, 110);
            boolean changed = Math.abs(next - displayed) > .0001;
            displayed = next;
            if (busy) sweep = (sweep + elapsed / 1700) % 1;
            return changed || busy;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (!isShowing()) displayed = getValue();
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            int w = getWidth(), h = getHeight(), fill = (int) Math.round(w * displayed / 100.0);
            g.setColor(new Color(52, 43, 66));
            g.fillRoundRect(0, 0, w, h, h, h);
            g.setPaint(new GradientPaint(0, 0, new Color(147, 94, 216), w, 0, new Color(217, 180, 255)));
            g.fillRoundRect(0, 0, fill, h, h, h);
            if (busy && isShowing()) {
                int x = (int) (sweep * (w + 70)) - 70;
                g.clipRect(0, 0, Math.max(fill, w / 5), h);
                g.setPaint(new GradientPaint(x, 0, new Color(255, 255, 255, 0), x + 60, 0, new Color(255, 255, 255, 150)));
                g.fillRect(x, 0, 60, h);
            }
            g.dispose();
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
            g.setPaint(new GradientPaint(0, 0, new Color(24, 19, 34, 241), 0, getHeight(), new Color(13, 11, 19, 246)));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g.setColor(new Color(184, 147, 224, 65));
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

    static Font face(int size, boolean bold) {
        return (bold ? BOLD : REGULAR).deriveFont((float) size);
    }

    private static Font loadFont(boolean bold) {
        try (var in = LauncherPanel.class.getResourceAsStream("/assets/axial_cosmetics/font/" + (bold ? "inter-semibold.ttf" : "inter.ttf"))) {
            if (in != null) return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ignored) {
        }
        return new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, 14);
    }

    static BufferedImage image(String resource) {
        try (var in = LauncherPanel.class.getResourceAsStream(resource)) {
            if (in == null) return null;
            BufferedImage loaded = ImageIO.read(in);
            if (loaded == null) return null;
            // PNG decoders often return byte-based rasters. Convert once so repeated
            // live-resize blits use Java2D's faster integer/premultiplied image paths.
            BufferedImage ready = new BufferedImage(loaded.getWidth(), loaded.getHeight(),
                    loaded.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB_PRE : BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = ready.createGraphics();
            graphics.drawImage(loaded, 0, 0, null);
            graphics.dispose();
            return ready;
        } catch (Exception ignored) {
            return null;
        }
    }

    static BufferedImage trim(BufferedImage source) {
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

    static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
