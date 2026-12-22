package com.axial.cosmetics.launcher;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * A one-time bridge delivered by the old launcher's normal game update.
 */
public final class LegacyLauncherMigration {
    private static final AtomicBoolean SCHEDULED = new AtomicBoolean();

    private LegacyLauncherMigration() {
    }

    public static void schedule() {
        if (LauncherUpgradeInstaller.PROTOCOL.equals(System.getProperty(LauncherUpgradeInstaller.PROTOCOL_PROPERTY)) || !SCHEDULED.compareAndSet(false, true))
            return;
        var worker = new Thread(() -> {
            try {
                var current = new Properties();
                try (var in = LegacyLauncherMigration.class.getResourceAsStream("/version.properties")) {
                    if (in == null) return;
                    current.load(in);
                }
                if (!"release".equals(current.getProperty("app.channel")) || !LauncherUpgradeInstaller.PROTOCOL.equals(current.getProperty("launcher.protocol")))
                    return;
                Path target = launcherOnClasspath(System.getProperty("axial.login.classpath", ""));
                if (target == null && WindowsLauncherUpgrade.windows())
                    target = ProcessHandle.current().parent().map(parent -> WindowsLauncherUpgrade.packagedLauncher(parent.info().command().orElse(null))).orElse(null);
                if (target == null && WindowsLauncherUpgrade.windows())
                    target = WindowsLauncherUpgrade.launcherFromJava(System.getProperty("java.home"), System.getProperty("axial.login.java"));
                if (target == null) { log("Could not identify the old launcher. Install the latest Windows launcher if automatic handover does not occur."); return; }
                String version = current.getProperty("app.version");
                if (version == null || !version.matches("[0-9]+\\.[0-9]+\\.[0-9]+")) return;
                Path source = stagedRelease(LauncherUpgradeInstaller.appRoot().resolve("updates"), version);
                if (source != null) schedule(source, target, ProcessHandle.current().pid());
                else log("No staged launcher release found for " + version + ". Allow the old updater to complete before closing the game.");
            } catch (Exception error) {
                log("Launcher handover deferred: " + error.getMessage());
            }
        }, "axial-launcher-handover");
        worker.setDaemon(true);
        worker.start();
    }

    public static void resumeFromLauncher(String installedVersion) {
        try {
            Path target = launcherOnClasspath(System.getProperty("java.class.path", ""));
            if (target == null) return;
            if (installedVersion == null || !installedVersion.matches("[0-9]+\\.[0-9]+\\.[0-9]+")) return;
            Path source = stagedRelease(LauncherUpgradeInstaller.appRoot().resolve("updates"), installedVersion);
            if (source != null) schedule(source, target, ProcessHandle.current().pid());
        } catch (Exception error) {
            System.err.println("Launcher update deferred: " + error.getMessage());
        }
    }

    private static void log(String message) {
        System.err.println(message);
        try {
            Path home = LauncherUpgradeInstaller.appRoot();
            Files.createDirectories(home);
            Files.writeString(home.resolve("launcher-migration.log"), java.time.Instant.now() + " " + message + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) { }
    }

    static Path launcherOnClasspath(String classpath) {
        for (String entry : classpath.split(Pattern.quote(File.pathSeparator))) {
            try {
                Path path = Path.of(entry).toAbsolutePath().normalize();
                if (Files.isRegularFile(path) && path.getFileName().toString().endsWith(".jar") && "app".equals(path.getParent().getFileName().toString())) {
                    LauncherUpgradeInstaller.metadata(path);
                    return path;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    static Path stagedRelease(Path updates, String version) throws IOException {
        if (!Files.isDirectory(updates)) return null;
        String build = version.substring(version.lastIndexOf('.') + 1);
        try (var directories = Files.list(updates)) {
            for (var dir : directories.filter(Files::isDirectory).filter(p -> p.getFileName().toString().startsWith("build-" + build + "-")).sorted(Comparator.reverseOrder()).toList()) {
                Path source = launcherInside(dir.resolve("payload"), version);
                if (source != null) return source;
            }
        }
        return null;
    }

    private static Path launcherInside(Path root, String version) throws IOException {
        if (!Files.isDirectory(root)) return null;
        try (var files = Files.walk(root, 8)) {
            for (var file : files.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().endsWith("-all.jar")).toList()) {
                try {
                    var properties = LauncherUpgradeInstaller.metadata(file);
                    if (LauncherUpgradeInstaller.PROTOCOL.equals(properties.getProperty("launcher.protocol")) && (version == null || version.equals(properties.getProperty("app.version"))))
                        return file;
                } catch (IOException ignored) {
                }
            }
        }
        return null;
    }

    private static Process schedule(Path source, Path target, long waitFor) throws IOException {
        var next = LauncherUpgradeInstaller.metadata(source);
        var old = LauncherUpgradeInstaller.metadata(target);
        if (LauncherUpgradeInstaller.compare(next.getProperty("app.version"), old.getProperty("app.version")) <= 0)
            return null;
        Path home = LauncherUpgradeInstaller.appRoot();
        Files.createDirectories(home);
        String java = System.getProperty("axial.login.java", Path.of(System.getProperty("java.home"), "bin", "java").toString());
        long owner = WindowsLauncherUpgrade.windows() ? WindowsLauncherUpgrade.owner(target) : 0;
        System.out.println("Launcher upgrade scheduled for " + next.getProperty("app.version"));
        return new ProcessBuilder(java, "-Daxial.upgrade.home=" + home, "-cp", source.toString(), LauncherUpgradeInstaller.class.getName(), target.toString(), Long.toString(waitFor), Long.toString(owner))
                .redirectOutput(ProcessBuilder.Redirect.appendTo(home.resolve("launcher-migration.log").toFile())).redirectErrorStream(true).start();
    }
}
