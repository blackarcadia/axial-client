package org.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Prepares the existing installation on opening, then waits for an explicit Play click.
 */
public final class StartupController {
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> new Thread(r, "axial-launcher"));
    private final GitHubReleaseUpdater updater = new GitHubReleaseUpdater(AppBuildInfo.load());
    private final LauncherAccounts accounts = LauncherAccounts.player();
    private final ExecutorService accountWorker = Executors.newSingleThreadExecutor(r -> {
        Thread thread=new Thread(r,"axial-launcher-accounts");thread.setDaemon(true);return thread;
    });
    private volatile LauncherAccounts.Entry selectedAccount;
    private boolean changingAccount;
    private boolean allVersionsPrepared;
    private boolean allClientsUpdated;
    private LauncherSession session;
    private LauncherPanel panel;
    private JFrame frame;
    private final LauncherViewState views = new LauncherViewState();
    private LauncherWindowTransition transition;
    private LauncherWebsite website;
    private LauncherSettingsPanel settings;
    private final LauncherVersionSelection versionSelection=LauncherVersionSelection.player();
    private volatile MinecraftVersion selectedVersion=versionSelection.load();

    public void start() {
        LauncherPanel.preloadArtwork();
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
                        MinecraftVersion preparing=selectedVersion;
                        Path gameDir = preparing.gameDirectory();
                        Files.createDirectories(gameDir);
                        if (!Boolean.getBoolean("axial.skipUpdateCheck"))
                            checkForUpdates(gameDir,preparing==MinecraftVersion.V1_21_11);
                        if(preparing==MinecraftVersion.V1_21_11){
                            com.axial.cosmetics.launcher.LegacyLauncherMigration.resumeFromLauncher(GitHubReleaseUpdater.installedClientBuild(gameDir));
                        }
                        if (session.closed()) return;
                        if(!allVersionsPrepared){
                            try{
                                ClientUpdatePreparation.prepareBundled(AppBuildInfo.load(),ClientPaths.appRoot(),message->session.progress(message,48));
                                allVersionsPrepared=true;
                            }catch(IOException failure){
                                allClientsUpdated=false;
                                System.err.println("Some bundled clients could not be prepared: "+failure.getMessage());
                                session.progress("Preparing the selected Minecraft version",48);
                            }
                        }
                        session.progress("Preparing your installed client", 50);
                        var request = LaunchRequest.builder().versionId(preparing.profileId()).gameDir(gameDir).build();
                        new MinecraftLauncher(message -> session.progress(message, 65)).ensureInstalled(request,!allClientsUpdated);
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
                panel.versions(selectedVersion,this::selectVersion);
                panel.onVersions(this::showVersions);
                panel.accounts(new LauncherAccounts.Snapshot(java.util.List.of(),null),this::selectAccount,this::addAccount);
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
                        executor.execute(() -> {
                            // Let interrupted sign-in tear down its browser process before the JVM exits.
                            try { accountWorker.awaitTermination(5,TimeUnit.SECONDS); }
                            catch(InterruptedException interrupted){Thread.currentThread().interrupt();}
                            System.exit(0);
                        });
                        executor.shutdown();
                    }
                });
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                accountOperation(accounts::load,"Could not load saved accounts. Please reopen the launcher.");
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
        if (settings == null) settings = new LauncherSettingsPanel(LauncherSettings.player(),selectedVersion.gameDirectory());
        panel.showSettings(settings);
    }

    private void showVersions() {
        showPlay();
        panel.showVersions();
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
        accountWorker.shutdownNow();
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

    private void checkForUpdates(Path gameDir,boolean installLegacyClient) {
        allClientsUpdated=false;
        try {
            session.progress("Checking for updates", 5);
            var update = installLegacyClient ? updater.checkForUpdate(gameDir) : updater.checkForLauncherUpdate();
            // A current game payload does not mean the launcher itself is current.
            if (installLegacyClient && !update.available()) update = updater.checkForLauncherUpdate();
            if (update.available()) {
                Path staged = updater.downloadAndStage(update.downloadUri(), update.version(), session::progress);
                GitHubReleaseUpdater.verifyStagedBuild(staged,update.version());
                com.axial.cosmetics.launcher.LegacyLauncherMigration.resumeFromLauncher(update.version());
                updater.installAllClientUpdates(staged,update.version(),ClientPaths.appRoot(),session::progress);
                allClientsUpdated=true;
                session.progress("Launcher update ready; applies after closing the launcher",45);
            } else {allClientsUpdated=update.upToDate();session.progress(update.message(), 25);}
        } catch (Exception error) {
            System.err.println("Update check failed; continuing with installed client: " + error.getMessage());
            session.progress("Using the installed client", 25);
        }
    }

    private void selectVersion(MinecraftVersion next) {
        if(next==selectedVersion)return;
        try{
            if(!session.reprepare(()->{
                try{versionSelection.save(next);}catch(IOException failure){throw new java.io.UncheckedIOException(failure);}
                selectedVersion=next;
                if(settings!=null){settings.close();settings=null;}
            }))panel.setVersion(selectedVersion);
        }catch(java.io.UncheckedIOException failure){
            panel.setVersion(selectedVersion);panel.linkError("Could not save the selected Minecraft version. Please try again.");
        }
    }

    private void selectAccount(LauncherAccounts.Entry entry) {
        accountOperation(()->{accounts.select(entry);return accounts.load();},"Could not switch accounts. Please try again.");
    }

    private void addAccount() {
        if(accountOperation(accounts::addMicrosoftAccount,"Microsoft sign-in could not complete. Please try again."))
            panel.linkError("Complete Microsoft sign-in in the sign-in window");
    }

    private boolean accountOperation(Callable<LauncherAccounts.Snapshot> operation,String failureMessage) {
        LauncherSession.Phase phase=session.state().phase();
        if(changingAccount || phase==LauncherSession.Phase.LAUNCHING || phase==LauncherSession.Phase.LAUNCHED || session.closed())return false;
        changingAccount=true;
        panel.accountBusy(true);
        accountWorker.execute(()->{
            LauncherAccounts.Snapshot snapshot=null;String error=null;
            try { snapshot=operation.call(); }
            catch(CancellationException ignored){error="Sign-in cancelled.";}
            catch(Exception | LinkageError failure){error=failureMessage;}
            LauncherAccounts.Snapshot result=snapshot;String message=error;
            SwingUtilities.invokeLater(()->{
                if(session.closed())return;
                changingAccount=false;
                if(result!=null){
                    selectedAccount=result.selected();
                    panel.accounts(result,this::selectAccount,this::addAccount);
                }
                panel.accountBusy(false);
                if(message!=null)panel.linkError(message);
            });
        });
        return true;
    }

    private LaunchRequest buildLaunchRequest() throws IOException, InterruptedException, java.util.concurrent.TimeoutException {
        MinecraftVersion launching=selectedVersion;
        Path gameDir = launching.gameDirectory();
        Files.createDirectories(gameDir);
        AuthResult authResult;
        try { authResult=selectedAccount==null?offlineAccount():accounts.authenticate(selectedAccount); }
        catch(InterruptedException failure){throw failure;}
        catch(java.util.concurrent.TimeoutException failure){throw failure;}
        catch(Exception failure){throw new IOException("Could not sign in to the selected account. Add it again using the account picker.",failure);}
        return LaunchRequest.builder()
                .versionId(launching.profileId())
                .gameDir(gameDir)
                .playerName(authResult.playerName)
                .playerUuid(UUID.fromString(authResult.uuid))
                .accessToken(authResult.accessToken)
                .xuid(authResult.xuid)
                .settings(settings == null ? LauncherSettings.player().load() : settings.value())
                .build();
    }

    private static AuthResult offlineAccount() {
        String playerName = "Player";
        String uuid = UUID.nameUUIDFromBytes(playerName.getBytes(StandardCharsets.UTF_8)).toString();
        return new AuthResult(playerName, uuid, "0", "0");
    }

}
