package com.axial.cosmetics.launcher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;
import java.util.jar.*;

import static org.junit.jupiter.api.Assertions.*;

class LauncherUpgradeInstallerTest {
    @TempDir
    Path root;

    private Path jar(String path, String version, String protocol, String repo) throws IOException {
        Path file = root.resolve(path);
        Files.createDirectories(file.getParent());
        try (var out = new JarOutputStream(Files.newOutputStream(file))) {
            out.putNextEntry(new JarEntry("org/example/Main.class"));
            out.write(new byte[]{1});
            out.closeEntry();
            out.putNextEntry(new JarEntry("version.properties"));
            var properties = new Properties();
            properties.setProperty("app.version", version);
            properties.setProperty("app.channel", "release");
            properties.setProperty("github.owner", "blackarcadia");
            properties.setProperty("github.repo", repo);
            properties.setProperty("launcher.protocol", protocol);
            properties.store(out, null);
            out.closeEntry();
        }
        return file;
    }

    private Path release(String version) throws IOException {
        return jar("updates/build-20-fixture/payload/Axial.app/Contents/app/new-all.jar", version, "1", "axial-client");
    }

    private boolean install(Path source, Path target) throws IOException {
        return LauncherUpgradeInstaller.install(source, target, root, bundle -> {
        });
    }

    @Test
    void discoversWindowsLauncherFromItsRuntimeAfterTheParentHasExited() throws Exception {
        Path target = jar("windows-runtime/AxialLauncher/app/old-all.jar", "1.0.19", "", "axial-client");
        Path home = target.getParent().getParent();
        assertEquals(target, WindowsLauncherUpgrade.launcherFromJava(home.resolve("runtime").toString(), null));
        assertEquals(target, WindowsLauncherUpgrade.launcherFromJava(null, home.resolve("runtime/bin/java.exe").toString()));
        assertNull(WindowsLauncherUpgrade.launcherFromJava(root.resolve("unrelated/runtime").toString(), null));
    }

    @Test
    void discoversWindowsParentInstallWhenLegacyClasspathPropertyIsMissing() throws Exception {
        Path target = jar("windows/AxialLauncher/app/old-all.jar", "1.0.19", "", "axial-client");
        Path executable = target.getParent().getParent().resolve("AxialLauncher.exe");
        assertEquals(target, WindowsLauncherUpgrade.packagedLauncher(executable.toString()));
        assertNull(WindowsLauncherUpgrade.packagedLauncher(executable.resolveSibling("java.exe").toString()));
    }

    @Test
    void upgradesOriginalFilenameAndPreservesPlayerFilesWithBackup() throws Exception {
        Path target = jar("installed/app/old-all.jar", "1.0.19", "", "axial-client");
        byte[] original = Files.readAllBytes(target);
        Path options = root.resolve("client/options.txt");
        Files.createDirectories(options.getParent());
        Files.writeString(options, "guiScale:3");
        Path account = root.resolve("accounts/player.json");
        Files.createDirectories(account.getParent());
        Files.writeString(account, "saved account fixture");
        Path source = release("1.0.20");
        assertTrue(install(source, target));
        assertArrayEquals(Files.readAllBytes(source), Files.readAllBytes(target));
        assertEquals("guiScale:3", Files.readString(options));
        assertEquals("saved account fixture", Files.readString(account));
        try (var backups = Files.walk(root.resolve("launcher-backups"))) {
            Path backup = backups.filter(p -> p.getFileName().toString().equals("launcher.jar")).findFirst().orElseThrow();
            assertArrayEquals(original, Files.readAllBytes(backup));
        }
        assertFalse(install(source, target));
    }

    @Test
    void rejectsDifferentRepositoryAndUnsupportedProtocolWithoutMutation() throws Exception {
        Path target = jar("installed/app/old-all.jar", "1.0.19", "", "axial-client");
        byte[] original = Files.readAllBytes(target);
        assertThrows(IOException.class, () -> install(jar("foreign-all.jar", "1.0.20", "1", "another-project"), target));
        assertThrows(IOException.class, () -> install(jar("unsupported-all.jar", "1.0.20", "", "axial-client"), target));
        assertArrayEquals(original, Files.readAllBytes(target));
        assertFalse(Files.exists(root.resolve("launcher-backups")));
    }

    @Test
    void neverDowngradesOrTouchesDevelopmentJar() throws Exception {
        Path target = jar("installed/app/old-all.jar", "1.0.21", "1", "axial-client");
        assertFalse(install(release("1.0.20"), target));
        Path development = jar("build/libs/client-all.jar", "1.0.19", "", "axial-client");
        assertThrows(IOException.class, () -> install(release("1.0.20"), development));
    }

    @Test
    void failedMacSigningRestoresJarExecutableAndSignature() throws Exception {
        Path target = jar("installed/Axial.app/Contents/app/old-all.jar", "1.0.19", "", "axial-client");
        byte[] original = Files.readAllBytes(target);
        Path bundle = LauncherUpgradeInstaller.bundle(target);
        Path binary = bundle.resolve("Contents/MacOS/AxialLauncher");
        Files.createDirectories(binary.getParent());
        Files.writeString(binary, "original executable");
        Path signature = bundle.resolve("Contents/_CodeSignature/CodeResources");
        Files.createDirectories(signature.getParent());
        Files.writeString(signature, "original signature");
        assertThrows(IOException.class, () -> LauncherUpgradeInstaller.install(release("1.0.20"), target, root, app -> {
            Files.writeString(binary, "changed executable");
            Files.writeString(signature, "changed signature");
            throw new IOException("Signing failed");
        }));
        assertArrayEquals(original, Files.readAllBytes(target));
        assertEquals("original executable", Files.readString(binary));
        assertEquals("original signature", Files.readString(signature));
        assertFalse(Files.exists(root.resolve("launcher-upgrade.version")));
    }

    @Test
    void migrationFindsOnlyPackagedLauncherAndExactStagedRelease() throws Exception {
        Path target = jar("installed/app/old-all.jar", "1.0.19", "", "axial-client");
        Path source = release("1.0.20");
        assertEquals(target, LegacyLauncherMigration.launcherOnClasspath(root.resolve("build/classes") + java.io.File.pathSeparator + target));
        assertNull(LegacyLauncherMigration.launcherOnClasspath(root.resolve("build/classes").toString()));
        assertEquals(source, LegacyLauncherMigration.stagedRelease(root.resolve("updates"), "1.0.20"));
        assertNull(LegacyLauncherMigration.stagedRelease(root.resolve("updates"), "1.0.21"));
    }
}
