package org.example.launcher;

import me.friwi.jcefmaven.CefAppBuilder;
import me.friwi.jcefmaven.MavenCefAppHandlerAdapter;
import org.cef.CefApp;
import org.cef.CefClient;
import org.cef.CefSettings;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefDisplayHandlerAdapter;
import org.cef.handler.CefDownloadHandlerAdapter;
import org.cef.callback.CefBeforeDownloadCallback;
import org.cef.callback.CefDownloadItem;
import org.cef.callback.CefDownloadItemCallback;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.handler.CefRequestHandlerAdapter;
import org.cef.network.CefRequest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URI;
import java.nio.file.Files;
import java.util.function.Consumer;

/**
 * Persistent native Chromium view. Browser callbacks marshal UI updates onto Swing.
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
    private CefApp app;
    private CefClient client;
    private CefBrowser browser; // Created and disposed on the Swing thread.
    private volatile boolean closed;
    private boolean active, starting, failed;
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
        back = button("←", "Back", () -> { if (browser != null) browser.goBack(); });
        forward = button("→", "Forward", () -> { if (browser != null) browser.goForward(); });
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
        hideView();
        if (!failed) message.setText("Opening website…");
        cards.show(page, "message");
    }

    void hideView() {
        active = false;
        if (browser != null) browser.getUIComponent().setVisible(false);
    }

    void open() {
        if (closed) return;
        active = true;
        if (browser != null) {
            browser.getUIComponent().setVisible(true);
            cards.show(page, failed ? "message" : "browser");
            return;
        }
        if (starting) return;
        starting = true;
        // Native extraction and Chromium startup must never block Swing's event queue.
        Thread initializer = new Thread(this::initialize, "axial-website-browser");
        initializer.setDaemon(true);
        initializer.start();
    }

    private void initialize() {
        try {
            var builder = new CefAppBuilder();
            builder.setInstallDir(ClientPaths.appRoot().resolve("browser-runtime").resolve("chromium-146.0.7680.179")
                    .resolve(System.getProperty("os.arch")).toFile());
            String profile = Files.createDirectories(ClientPaths.appRoot().resolve("website-browser-chromium"))
                    .toAbsolutePath().toString();
            builder.getCefSettings().windowless_rendering_enabled = false;
            builder.getCefSettings().root_cache_path = profile;
            builder.getCefSettings().cache_path = profile;
            builder.getCefSettings().persist_session_cookies = true;
            builder.getCefSettings().log_severity = CefSettings.LogSeverity.LOGSEVERITY_DISABLE;
            builder.setAppHandler(new MavenCefAppHandlerAdapter() {});
            builder.setProgressHandler((stage, progress) -> {});
            CefApp initialized = builder.build();
            ui(() -> {
                try {
                    installBrowser(initialized);
                } catch (RuntimeException | LinkageError failure) {
                    failure.printStackTrace(System.err);
                    initialized.dispose();
                    browser = null;
                    client = null;
                    app = null;
                    starting = false;
                    if (!closed) error("Website browser could not start. Use Open in browser, or restart the launcher to retry.");
                }
            });
        } catch (Exception | LinkageError failure) {
            System.err.println("Website browser unavailable: " + failure.getClass().getSimpleName());
            failure.printStackTrace(System.err);
            ui(() -> {
                starting = false;
                if (!closed) error("Website browser could not start. Use Open in browser, or restart the launcher to retry.");
            });
        }
    }

    private void installBrowser(CefApp initialized) {
        if (closed) {
            initialized.dispose();
            return;
        }
        app = initialized;
        client = app.createClient();
        client.addDisplayHandler(new CefDisplayHandlerAdapter() {
            @Override public void onAddressChange(CefBrowser source, CefFrame frame, String url) {
                if (frame.isMain() && webAddress(url)) ui(() -> {
                    if (closed) return;
                    current = url;
                    address.setText(url);
                    address.setToolTipText(url);
                });
            }
        });
        client.addLoadHandler(new CefLoadHandlerAdapter() {
            @Override public void onLoadingStateChange(CefBrowser source, boolean busy, boolean canBack, boolean canForward) {
                ui(() -> {
                    if (closed) return;
                    back.setEnabled(canBack);
                    forward.setEnabled(canForward);
                    loading.setIndeterminate(busy);
                    loading.setVisible(busy);
                    if (busy) failed = false;
                    if (active && !failed) cards.show(page, "browser");
                });
            }
            @Override public void onLoadEnd(CefBrowser source, CefFrame frame, int status) {
                if (frame.isMain() && forumAddress(frame.getURL()))
                    source.executeJavaScript("""
                            (() => {
                                const root = document.documentElement;
                                if (root.id !== 'XF') return;
                                if (root.id === 'XF' && !root.hasAttribute('data-variation')) {
                                    root.setAttribute('data-variation', 'alternate');
                                    root.setAttribute('data-color-scheme', 'dark');
                                }
                                // Remove links, including keyboard shortcut targets and
                                // mobile menu copies, only from the launcher's document.
                                const selector = '[data-nav-id="AxialClient" i], [data-nav-id="wiki" i]';
                                const removeLinks = node => {
                                    if (node.nodeType !== Node.ELEMENT_NODE) return;
                                    const links = [...node.querySelectorAll(selector)];
                                    if (node.matches(selector)) links.push(node);
                                    for (const link of links) (link.closest('li') || link).remove();
                                };
                                removeLinks(root);
                                if (!window.axialLauncherNavigationObserver) {
                                    window.axialLauncherNavigationObserver = new MutationObserver(records => {
                                        for (const record of records)
                                            for (const node of record.addedNodes) removeLinks(node);
                                    });
                                    window.axialLauncherNavigationObserver.observe(root, {childList: true, subtree: true});
                                }
                            })();
                            """, frame.getURL(), 0);
            }
            @Override public void onLoadError(CefBrowser source, CefFrame frame, ErrorCode code, String text, String url) {
                if (frame.isMain() && code != ErrorCode.ERR_ABORTED)
                    ui(() -> { if (!closed) error("Website could not load. Check your connection, then click Reload."); });
            }
        });
        client.addDownloadHandler(new CefDownloadHandlerAdapter() {
            @Override public boolean onBeforeDownload(CefBrowser source, CefDownloadItem item,
                                                       String name, CefBeforeDownloadCallback callback) {
                // Windowed JCEF uses Alloy style: default handling cancels the download.
                return false;
            }
            @Override public void onDownloadUpdated(CefBrowser source, CefDownloadItem item,
                                                     CefDownloadItemCallback callback) {
                callback.cancel();
            }
        });
        client.addRequestHandler(new CefRequestHandlerAdapter() {
            @Override public boolean onBeforeBrowse(CefBrowser source, CefFrame frame, CefRequest request,
                                                     boolean gesture, boolean redirect) {
                return !webAddress(request.getURL());
            }
        });
        client.addLifeSpanHandler(new CefLifeSpanHandlerAdapter() {
            @Override public boolean onBeforePopup(CefBrowser source, CefFrame frame, String url, String name) {
                if (webAddress(url)) source.loadURL(url);
                return true;
            }
        });
        browser = client.createBrowser(current, false, false);
        browserHost.add(browser.getUIComponent(), BorderLayout.CENTER);
        browser.getUIComponent().setVisible(active);
        browserHost.revalidate();
        starting = false;
        if (active) cards.show(page, "browser");
    }

    private void reload() {
        failed = false;
        loading.setVisible(true);
        loading.setIndeterminate(true);
        if (browser == null) open();
        else {
            if (active) cards.show(page, "browser");
            browser.reload();
        }
    }

    private void error(String text) {
        failed = true;
        loading.setVisible(false);
        message.setText(text);
        if (active) cards.show(page, "message");
    }

    private void ui(Runnable task) {
        SwingUtilities.invokeLater(() -> {
            task.run();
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

    static boolean forumAddress(String value) {
        if (!webAddress(value)) return false;
        String host = URI.create(value).getHost();
        return "axialprisons.com".equalsIgnoreCase(host) || "www.axialprisons.com".equalsIgnoreCase(host);
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        active = false;
        loading.setIndeterminate(false);
        loading.setVisible(false);
        if (browser != null) browser.close(true);
        if (client != null) client.dispose();
        if (app != null) app.dispose();
        browser = null;
        client = null;
        app = null;
    }
}
