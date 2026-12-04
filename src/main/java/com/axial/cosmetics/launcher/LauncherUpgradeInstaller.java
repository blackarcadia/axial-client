package com.axial.cosmetics.launcher;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.jar.JarFile;

/**
 * Small JDK-only entry point: updates the existing launcher JAR after its owning process exits.
 */
public final class LauncherUpgradeInstaller {
    public static final String PROTOCOL_PROPERTY = "axial.launcher.protocol";
    public static final String PROTOCOL = "1";

    interface Signer {
        void sign(Path bundle) throws IOException;
    }

    private LauncherUpgradeInstaller() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || args.length > 4) throw new IllegalArgumentException("Expected target launcher and process ID");
        long pid = Long.parseLong(args[1]);
        if (pid == ProcessHandle.current().pid()) throw new IllegalArgumentException("Cannot wait for this process");
        var process = pid <= 0 ? Optional.<ProcessHandle>empty() : ProcessHandle.of(pid);
        if (process.isPresent()) process.get().onExit().get();
        Path source = Path.of(LauncherUpgradeInstaller.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path home = Path.of(System.getProperty("axial.upgrade.home", appRoot().toString()));
        Files.createDirectories(home);
        boolean elevated = args.length == 4 && "--elevated".equals(args[3]);
        if (elevated) {
            var log = new PrintStream(Files.newOutputStream(home.resolve("launcher-migration.log"), StandardOpenOption.CREATE, StandardOpenOption.APPEND), true);
            System.setOut(log); System.setErr(log);
        }
        Path target = Path.of(args[0]);
        if (WindowsLauncherUpgrade.windows() && args.length >= 3)
            WindowsLauncherUpgrade.releaseLauncher(Long.parseLong(args[2]), target);
        try (var channel = FileChannel.open(home.resolve(".launcher-upgrade.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE); var lock = channel.lock()) {
            install(source, target, home, LauncherUpgradeInstaller::signMacBundle);
        } catch (AccessDeniedException denied) {
            if (!WindowsLauncherUpgrade.windows() || elevated) throw denied;
            // Release the migration lock before the elevated helper acquires it.
            System.out.println("Windows blocked the launcher update. Administrator approval is required for this installation.");
            int exit = WindowsLauncherUpgrade.elevate(source, target, home);
            if (exit != 0) throw new IOException("Windows launcher update was not approved or could not complete. Install the latest launcher or retry after closing the old launcher.");
        }
    }

    static boolean install(Path source, Path target, Path home, Signer signer) throws IOException {
        source = source.toRealPath();
        target = target.toRealPath();
        if (source.equals(target)) return false;
        Properties next = metadata(source), old = metadata(target);
        if (!PROTOCOL.equals(next.getProperty("launcher.protocol")) || !"release".equals(next.getProperty("app.channel")))
            throw new IOException("Not a launcher-enabled release");
        if (next.getProperty("github.owner", "").isBlank() || next.getProperty("github.repo", "").isBlank() || !Objects.equals(next.getProperty("github.owner"), old.getProperty("github.owner")) || !Objects.equals(next.getProperty("github.repo"), old.getProperty("github.repo")))
            throw new IOException("Launcher repository mismatch");
        if (compare(next.getProperty("app.version"), old.getProperty("app.version")) <= 0) return false;
        if (!"app".equals(target.getParent().getFileName().toString()))
            throw new IOException("Target is not a packaged launcher");
        Path backup = Files.createTempDirectory(Files.createDirectories(home.resolve("launcher-backups")), "before-upgrade-");
        Path saved = backup.resolve("launcher.jar");
        Files.copy(target, saved, StandardCopyOption.COPY_ATTRIBUTES);
        Path bundle = bundle(target);
        var signatureBackups = new LinkedHashMap<Path, Path>();
        if (bundle != null) {
            Path macos = bundle.resolve("Contents/MacOS");
            if (Files.isDirectory(macos)) try (var files = Files.list(macos)) {
                for (var file : files.filter(Files::isRegularFile).toList()) {
                    Path copy = backup.resolve("binary-" + file.getFileName());
                    Files.copy(file, copy, StandardCopyOption.COPY_ATTRIBUTES);
                    signatureBackups.put(file, copy);
                }
            }
            Path signature = bundle.resolve("Contents/_CodeSignature/CodeResources");
            if (Files.isRegularFile(signature)) {
                Path copy = backup.resolve("CodeResources");
                Files.copy(signature, copy);
                signatureBackups.put(signature, copy);
            }
        }
        Path temporary = Files.createTempFile(target.getParent(), ".launcher-upgrade-", ".tmp");
        try {
            Files.copy(source, temporary, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            if (!Arrays.equals(digest(source), digest(temporary)))
                throw new IOException("Launcher copy verification failed");
            replace(temporary, target);
            try {
                if (bundle != null) signer.sign(bundle);
            } catch (IOException error) {
                replaceFrom(saved, target);
                for (var entry : signatureBackups.entrySet()) replaceFrom(entry.getValue(), entry.getKey());
                throw error;
            }
            try {
                Files.writeString(home.resolve("launcher-upgrade.version"), next.getProperty("app.version") + "\n");
            } catch (IOException markerError) {
                System.err.println("Launcher upgraded; could not write optional version marker: " + markerError.getMessage());
            }
            System.out.println("Launcher upgraded to " + next.getProperty("app.version"));
            return true;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    static Properties metadata(Path jar) throws IOException {
        try (var zip = new JarFile(jar.toFile())) {
            if (zip.getJarEntry("org/example/Main.class") == null) throw new IOException("Not an Axial launcher JAR");
            var entry = zip.getJarEntry("version.properties");
            if (entry == null) throw new IOException("Missing launcher version");
            var properties = new Properties();
            try (var in = zip.getInputStream(entry)) {
                properties.load(in);
            }
            return properties;
        }
    }

    static int compare(String left, String right) throws IOException {
        if (left == null || right == null || !left.matches("[0-9]+\\.[0-9]+\\.[0-9]+") || !right.matches("[0-9]+\\.[0-9]+\\.[0-9]+"))
            throw new IOException("Invalid launcher release version");
        String[] a = left.split("\\."), b = right.split("\\.");
        try {
            for (int i = 0; i < 3; i++) {
                int order = Long.compare(Long.parseLong(a[i]), Long.parseLong(b[i]));
                if (order != 0) return order;
            }
        } catch (NumberFormatException error) {
            throw new IOException("Invalid launcher release version", error);
        }
        return 0;
    }

    private static void replaceFrom(Path source, Path target) throws IOException {
        Path temp = Files.createTempFile(target.getParent(), ".launcher-restore-", ".tmp");
        try {
            Files.copy(source, temp, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            replace(temp, target);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void replace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException error) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static byte[] digest(Path path) throws IOException {
        try {
            var hash = MessageDigest.getInstance("SHA-256");
            try (var in = Files.newInputStream(path)) {
                byte[] buffer = new byte[65536];
                int n;
                while ((n = in.read(buffer)) != -1) hash.update(buffer, 0, n);
            }
            return hash.digest();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    static Path bundle(Path jar) {
        for (Path path = jar.getParent(); path != null; path = path.getParent())
            if (path.getFileName() != null && path.getFileName().toString().endsWith(".app")) return path;
        return null;
    }

    private static void signMacBundle(Path bundle) throws IOException {
        if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac")) return;
        try {
            var command = new ProcessBuilder("codesign", "--force", "--sign", "-", "--preserve-metadata=identifier,entitlements,flags,runtime", bundle.toString()).redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            if (!command.waitFor(60, java.util.concurrent.TimeUnit.SECONDS)) {
                command.destroyForcibly();
                throw new IOException("Launcher signing timed out");
            }
            if (command.exitValue() != 0) throw new IOException("Could not sign updated launcher; original restored");
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IOException("Launcher signing interrupted", error);
        }
    }

    public static Path appRoot() {
        String upgradeHome = System.getProperty("axial.upgrade.home");
        if (upgradeHome != null && !upgradeHome.isBlank()) return Path.of(upgradeHome);
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        Path home = Path.of(System.getProperty("user.home"));
        if (os.contains("win")) {
            String data = System.getenv("APPDATA");
            return data == null || data.isBlank() ? home.resolve("AppData/Roaming/AxialLauncher") : Path.of(data, "AxialLauncher");
        }
        if (os.contains("mac")) return home.resolve("Library/Application Support/AxialLauncher");
        String data = System.getenv("XDG_DATA_HOME");
        return data == null || data.isBlank() ? home.resolve(".local/share/AxialLauncher") : Path.of(data, "AxialLauncher");
    }
}
