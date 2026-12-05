package org.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

/**
 * Prepares the existing installation on opening, then waits for an explicit Play click.
 */
public final class StartupController {
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> new Thread(r, "axial-launcher"));
    private final GitHubReleaseUpdater updater = new GitHubReleaseUpdater(AppBuildInfo.load());
    private LauncherSession session;
    private LauncherPanel panel;
    private JFrame frame;
    private final LauncherViewState views = new LauncherViewState();
    private LauncherWindowTransition transition;
    private LauncherWebsite website;
    private LauncherSettingsPanel settings;

    public void start() {
        try {
            SwingUtilities.invokeAndWait(() -> {
                frame = new JFrame("AxialClient Launcher");
                frame.setUndecorated(true);
                transition = new LauncherWindowTransition(frame);
                frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                frame.setMinimumSize(new Dimension(860, 560));
                session = new LauncherSession(executor, new LauncherSession.Actions() {
                    @Override
                    public void prepare(java.util.function.Consumer<String> progress) throws Exception {
                        Path gameDir = ClientPaths.clientRoot();
                        Files.createDirectories(gameDir);
                        if (!Boolean.getBoolean("axial.skipUpdateCheck")) checkForUpdates(gameDir);
                        com.axial.cosmetics.launcher.LegacyLauncherMigration.resumeFromLauncher(GitHubReleaseUpdater.installedClientBuild(gameDir));
                        if (session.closed()) return;
                        session.progress("Preparing your installed client", 50);
                        var request = LaunchRequest.builder().versionId("fabric-1.21.11").gameDir(gameDir).build();
                        new MinecraftLauncher(message -> session.progress(message, 65)).ensureInstalled(request);
                        SwingUtilities.invokeLater(() -> panel.account(savedAccountName()));
                    }

                    @Override
                    public void launch(java.util.function.Consumer<String> progress) throws Exception {
                        var request = buildLaunchRequest();
                        if (session.closed()) return;
                        progress.accept("Starting Minecraft");
                        new MinecraftLauncher(message -> {
                        }).startDetached(request);
                    }
                }, state -> SwingUtilities.invokeLater(() -> {
                    panel.state(state);
                    if (state.phase() == LauncherSession.Phase.LAUNCHED) {
                        closeWebsite();
                        frame.dispose();
                        executor.shutdown();
                        System.exit(0);
                    }
                }));
                panel = new LauncherPanel(session::play, session::prepare,
                        new LauncherPanel.WindowActions(
                                () -> frame.setState(Frame.ICONIFIED),
                                () -> LauncherWindow.toggleMaximise(frame),
                                () -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING))),
                        this::openLink, this::showWebsite, this::showPlay, this::showSettings);
                panel.account(savedAccountName());
                frame.setBackground(panel.getBackground());
                frame.setContentPane(panel);
                LauncherWindow.install(frame, panel);
                try (var in = StartupController.class.getResourceAsStream("/app-icon.png")) {
                    if (in != null) {
                        var skull = javax.imageio.ImageIO.read(in);
                        frame.setIconImage(skull);
                        // A direct JVM relaunch does not inherit jpackage's Dock icon.
                        if (skull != null && Taskbar.isTaskbarSupported()) {
                            Taskbar taskbar = Taskbar.getTaskbar();
                            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) taskbar.setIconImage(skull);
                        }
                    }
                } catch (Exception ignored) {
                }
                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent event) {
                        if (session.closed()) return;
                        session.close();
                        closeWebsite();
                        frame.dispose();
                        // Let any active transactional installation finish before exiting.
                        executor.execute(() -> System.exit(0));
                        executor.shutdown();
                    }
                });
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                session.prepare();
            });
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(error);
        } catch (java.lang.reflect.InvocationTargetException error) {
            throw new RuntimeException(error.getCause());
        }
    }

    private void showWebsite() {
        if (!views.enterWebsite(frame.getBounds(), frame.getExtendedState())) return;
        if (website == null) website = new LauncherWebsite(this::openLink);
        website.prepareView();
        panel.showWebsite(website);
        Rectangle bounds = frame.getGraphicsConfiguration().getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(frame.getGraphicsConfiguration());
        Rectangle desktop = new Rectangle(bounds.x + insets.left, bounds.y + insets.top,
                bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom);
        transition.to(desktop, () -> {
            if (views.website() && !session.closed()) website.open();
        });
    }

    private void showSettings() {
        showPlay();
        if (settings == null) settings = new LauncherSettingsPanel(LauncherSettings.player());
        panel.showSettings(settings);
    }

    private void showPlay() {
        if (!views.leaveWebsite()) { panel.showPlay(); return; }
        website.hideView();
        panel.showPlay();
        if ((views.playState() & Frame.MAXIMIZED_BOTH) != 0) {
            transition.stop();
            views.restored();
            frame.setExtendedState(views.playState());
            return;
        }
        frame.setExtendedState(Frame.NORMAL);
        transition.to(views.playBounds(), () -> {
            views.restored();
            frame.setExtendedState(views.playState());
        });
    }

    private void closeWebsite() {
        transition.stop();
        if (settings != null) { settings.close(); settings = null; }
        if (website != null) {
            try {
                website.close();
            } catch (RuntimeException failure) {
                System.err.println("Website shutdown: " + failure.getMessage());
            }
        }
    }

    private void openLink(String address) {
        // Browsers may take time to start; keep the Swing event thread responsive.
        var worker = new Thread(() -> {
            try {
                if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))
                    throw new IOException("No default browser available");
                Desktop.getDesktop().browse(java.net.URI.create(address));
            } catch (Exception error) {
                System.err.println("Could not open launcher link: " + error.getMessage());
                SwingUtilities.invokeLater(() -> panel.linkError("Could not open browser: " + address));
            }
        }, "axial-launcher-browser");
        worker.setDaemon(true);
        worker.start();
    }

    private void checkForUpdates(Path gameDir) {
        try {
            session.progress("Checking for updates", 5);
            var update = updater.checkForUpdate(gameDir);
            if (update.available()) {
                Path staged = updater.downloadAndStage(update.downloadUri(), update.version(), session::progress);
                session.progress("Installing client update", 45);
                updater.installClientUpdate(staged, update.version(), gameDir);
            } else session.progress(update.message(), 25);
        } catch (Exception error) {
            System.err.println("Update check failed; continuing with installed client: " + error.getMessage());
            session.progress("Using the installed client", 25);
        }
    }

    private String savedAccountName() {
        try {
            Path dir = ClientPaths.accountsDir();
            Path active = readActiveAccount(dir);
            if (active != null) {
                var account = AuthManager.peek(active);
                if (account != null) return account.playerName;
            }
            if (Files.isDirectory(dir)) try (var files = Files.list(dir)) {
                for (var file : files.filter(p -> p.getFileName().toString().endsWith(".json")).sorted().toList()) {
                    try {
                        var account = AuthManager.peek(file);
                        if (account != null) return account.playerName;
                    } catch (IOException ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return "Player";
    }

    private LaunchRequest buildLaunchRequest() throws IOException, InterruptedException, java.util.concurrent.TimeoutException {
        Path gameDir = ClientPaths.clientRoot();
        Files.createDirectories(gameDir);
        Path accountsDir = ClientPaths.accountsDir();
        Files.createDirectories(accountsDir);

        AuthResult authResult = resolveAccount(accountsDir);
        return LaunchRequest.builder()
                .versionId("fabric-1.21.11")
                .gameDir(gameDir)
                .playerName(authResult.playerName)
                .playerUuid(UUID.fromString(authResult.uuid))
                .accessToken(authResult.accessToken)
                .xuid(authResult.xuid)
                .settings(settings == null ? LauncherSettings.player().load() : settings.value())
                .build();
    }

    private AuthResult resolveAccount(Path accountsDir) throws IOException, InterruptedException, java.util.concurrent.TimeoutException {
        if (Files.isDirectory(accountsDir)) {
            Path activeFile = readActiveAccount(accountsDir);
            if (activeFile != null) {
                try {
                    return new AuthManager(activeFile).authenticate();
                } catch (Exception ignored) {
                    // Fall back to other stored accounts if the active one is stale.
                }
            }

            try (var stream = Files.list(accountsDir)) {
                List<Path> files = new ArrayList<>();
                stream.filter(p -> p.getFileName().toString().endsWith(".json"))
                        .sorted()
                        .forEach(files::add);
                for (Path file : files) {
                    try {
                        return new AuthManager(file).authenticate();
                    } catch (Exception ignored) {
                        // Try the next stored account.
                    }
                }
            }
        }

        return offlineAccount();
    }

    private static AuthResult offlineAccount() {
        String playerName = "Player";
        String uuid = UUID.nameUUIDFromBytes(playerName.getBytes(StandardCharsets.UTF_8)).toString();
        return new AuthResult(playerName, uuid, "0", "0");
    }

    private Path readActiveAccount(Path accountsDir) {
        Path pointer = ClientPaths.appRoot().resolve("active-account.path");
        try {
            if (!Files.exists(pointer)) {
                return null;
            }

            String value = Files.readString(pointer).trim();
            if (value.isBlank()) {
                return null;
            }

            Path activeFile = accountsDir.resolve(value);
            return Files.exists(activeFile) ? activeFile : null;
        } catch (IOException ignored) {
            return null;
        }
    }

}
