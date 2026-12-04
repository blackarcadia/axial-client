package org.example.launcher;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URI;
import java.nio.file.Files;
import java.util.function.Consumer;

/**
 * A persistent embedded website view; Swing and JavaFX callbacks stay on their own UI threads.
 */
final class LauncherWebsite extends JPanel implements AutoCloseable {
    static final String HOME = "https://axialprisons.com/";
    private final Consumer<String> external;
    private final CardLayout cards = new CardLayout();
    private final JPanel page = new JPanel(cards), browserHost = new JPanel(new BorderLayout());
    private final JLabel message = new JLabel("Opening website…", SwingConstants.CENTER);
    private final JLabel address = new JLabel(HOME);
    private final JProgressBar loading = new JProgressBar();
    private final JButton back, forward, reload;
    private JFXPanel surface;
    private WebEngine engine; // JavaFX thread only after initialization.
    private WebView webView;
    private volatile boolean closed;
    private boolean starting, failed, active;
    private String current = HOME;

    LauncherWebsite(Consumer<String> external) {
        this.external = external;
        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(11, 9, 17));
        JPanel toolbar = new JPanel(new BorderLayout(14, 0));
        toolbar.setBackground(new Color(22, 18, 31));
        toolbar.setBorder(new EmptyBorder(8, 10, 8, 10));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        controls.setOpaque(false);
        back = button("←", "Back", () -> fx(() -> {
            if (engine != null && engine.getHistory().getCurrentIndex() > 0) engine.getHistory().go(-1);
        }));
        forward = button("→", "Forward", () -> fx(() -> {
            if (engine != null && engine.getHistory().getCurrentIndex() < engine.getHistory().getEntries().size() - 1)
                engine.getHistory().go(1);
        }));
        reload = button("Reload", "Reload website", this::reload);
        controls.add(back);
        controls.add(forward);
        controls.add(reload);
        back.setEnabled(false);
        forward.setEnabled(false);
        toolbar.add(controls, BorderLayout.WEST);
        address.setForeground(new Color(185, 175, 202));
        address.setFont(LauncherPanel.face(12, false));
        address.setToolTipText(HOME);
        toolbar.add(address, BorderLayout.CENTER);
        toolbar.add(button("Open in browser", "Open current page in your browser", () -> external.accept(current)), BorderLayout.EAST);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(toolbar, BorderLayout.CENTER);
        loading.setIndeterminate(true);
        loading.setPreferredSize(new Dimension(1, 3));
        loading.setForeground(new Color(192, 139, 255));
        loading.setBackground(new Color(42, 33, 56));
        loading.setBorderPainted(false);
        top.add(loading, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        JPanel placeholder = new JPanel(new GridBagLayout());
        placeholder.setBackground(new Color(16, 13, 23));
        message.setForeground(new Color(226, 215, 240));
        message.setFont(LauncherPanel.face(15, false));
        placeholder.add(message);
        page.add(placeholder, "message");
        browserHost.setBackground(new Color(16, 13, 23));
        page.add(browserHost, "browser");
        add(page, BorderLayout.CENTER);
    }

    void prepareView() {
        // Keep browser painting hidden until the window expansion has completed.
        active = false;
        if (!failed) message.setText("Opening website…");
        cards.show(page, "message");
    }

    void hideView() {
        active = false;
    }

    void open() {
        if (closed) return;
        active = true;
        if (surface != null) {
            cards.show(page, failed ? "message" : "browser");
            return;
        }
        if (starting) return;
        starting = true;
        try {
            surface = new JFXPanel();
            browserHost.add(surface, BorderLayout.CENTER);
            browserHost.revalidate();
            Platform.setImplicitExit(false);
            fx(this::initialize);
        } catch (RuntimeException | LinkageError failure) {
            starting = false;
            surface = null;
            System.err.println("Website browser unavailable: " + failure);
            error("Website browser could not start. Use Open in browser, or restart the launcher to retry.");
        }
    }

    private void initialize() {
        try {
            webView = new WebView();
            engine = webView.getEngine();
            try {
                engine.setUserDataDirectory(Files.createDirectories(ClientPaths.appRoot().resolve("website-browser-javafx")).toFile());
            } catch (java.io.IOException failure) {
                System.err.println("Website storage unavailable: " + failure.getMessage());
            }
            engine.locationProperty().addListener((observable, old, url) -> {
                if (webAddress(url)) ui(() -> {
                    current = url;
                    address.setText(url);
                    address.setToolTipText(url);
                });
                else if (url != null && !url.isBlank() && !url.equals("about:blank")) {
                    engine.getLoadWorker().cancel();
                    ui(() -> error("This link can be opened using Open in browser."));
                }
            });
            engine.getHistory().currentIndexProperty().addListener((observable, old, value) -> updateHistory());
            engine.getLoadWorker().stateProperty().addListener((observable, old, state) -> {
                updateHistory();
                ui(() -> {
                    boolean busy = state == Worker.State.SCHEDULED || state == Worker.State.RUNNING;
                    loading.setIndeterminate(busy);
                    loading.setVisible(busy);
                    if (busy || state == Worker.State.SUCCEEDED) {
                        failed = false;
                        if (active) cards.show(page, "browser");
                    } else if (state == Worker.State.FAILED)
                        error("Website could not load. Check your connection, then click Reload.");
                });
            });
            engine.setCreatePopupHandler(features -> {
                WebEngine popup = new WebEngine();
                popup.locationProperty().addListener((observable, old, url) -> {
                    if (webAddress(url)) {
                        engine.load(url);
                        popup.getLoadWorker().cancel();
                    }
                });
                return popup;
            });
            surface.setScene(new Scene(new StackPane(webView), javafx.scene.paint.Color.web("#100d17")));
            engine.load(HOME);
        } catch (RuntimeException | LinkageError failure) {
            System.err.println("Website page unavailable: " + failure);
            ui(() -> error("Website browser could not start. Use Open in browser, or restart the launcher to retry."));
        }
    }

    private void updateHistory() {
        int index = engine.getHistory().getCurrentIndex(), count = engine.getHistory().getEntries().size();
        ui(() -> {
            back.setEnabled(index > 0);
            forward.setEnabled(index >= 0 && index < count - 1);
        });
    }

    private void reload() {
        failed = false;
        message.setText("Reloading website…");
        loading.setVisible(true);
        loading.setIndeterminate(true);
        if (surface == null) open();
        else fx(() -> {
            if (engine != null) {
                if (webAddress(engine.getLocation())) engine.reload();
                else engine.load(current);
            }
        });
    }

    private void error(String text) {
        failed = true;
        loading.setVisible(false);
        message.setText(text);
        if (active) cards.show(page, "message");
    }

    private void ui(Runnable task) {
        SwingUtilities.invokeLater(() -> {
            if (!closed) task.run();
        });
    }

    private void fx(Runnable task) {
        if (surface != null) Platform.runLater(() -> {
            if (!closed) task.run();
        });
    }

    static boolean webAddress(String value) {
        if (value == null) return false;
        try {
            URI uri = URI.create(value);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    private static JButton button(String text, String accessible, Runnable action) {
        return LauncherPanel.browserAction(text, accessible, action);
    }

    @Override
    public void close() {
        closed = true;
        active = false;
        loading.setIndeterminate(false);
        if (surface != null) Platform.runLater(() -> {
            if (engine != null) {
                engine.getLoadWorker().cancel();
                engine.load(null);
            }
            surface.setScene(null);
            engine = null;
            webView = null;
        });
    }
}
