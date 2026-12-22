package com.axial.cosmetics.launcher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.net.URLClassLoader;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.jar.*;
import static org.junit.jupiter.api.Assertions.*;

class LauncherBridgePayloadTest {
    @TempDir Path root;

    @Test void isolatedBridgeSchedulesARealHelperAndUpgradesTheExistingJar() throws Exception {
        Path source = fixture(root.resolve("download/new-all.jar"), "1.0.999", true);
        Path target = fixture(root.resolve("installed/app/old-all.jar"), "1.0.1", false);
        Path home = root.resolve("user-data");
        String previous = System.getProperty("axial.upgrade.home");
        Process helper = null;
        try (var loader = new URLClassLoader(new java.net.URL[]{Path.of(System.getProperty("axial.test.launcherBridge")).toUri().toURL()}, ClassLoader.getPlatformClassLoader())) {
            System.setProperty("axial.upgrade.home", home.toString());
            var schedule = loader.loadClass("com.axial.bootstrap.LegacyLauncherMigration")
                    .getDeclaredMethod("schedule", Path.class, Path.class, long.class);
            schedule.setAccessible(true);
            helper = (Process) schedule.invoke(null, source, target, 0L);
            assertNotNull(helper, "A newer launcher must start an upgrade helper");
            // The version marker is written before main returns. Windows keeps the
            // source JAR and redirected log open until the helper actually exits.
            assertTrue(helper.waitFor(30, TimeUnit.SECONDS), "Launcher upgrade helper did not exit");
            String log = Files.exists(home.resolve("launcher-migration.log")) ? Files.readString(home.resolve("launcher-migration.log")) : "No helper log";
            assertEquals(0, helper.exitValue(), log);
            assertTrue(Files.exists(home.resolve("launcher-upgrade.version")), log);
            assertEquals("1.0.999", LauncherUpgradeInstaller.metadata(target).getProperty("app.version"), log);
            assertArrayEquals(Files.readAllBytes(source), Files.readAllBytes(target));
        } finally {
            try {
                if (helper != null && helper.isAlive()) {
                    helper.destroyForcibly();
                    assertTrue(helper.waitFor(10, TimeUnit.SECONDS), "Launcher helper remained alive during test cleanup");
                }
            } finally {
                if (previous == null) System.clearProperty("axial.upgrade.home"); else System.setProperty("axial.upgrade.home", previous);
            }
        }
    }

    private Path fixture(Path path, String version, boolean helper) throws Exception {
        Files.createDirectories(path.getParent());
        try (var jar = new JarOutputStream(Files.newOutputStream(path))) {
            jar.putNextEntry(new JarEntry("org/example/Main.class")); jar.write(new byte[]{1}); jar.closeEntry();
            jar.putNextEntry(new JarEntry("version.properties"));
            jar.write(("app.version="+version+"\napp.channel=release\nlauncher.protocol=1\ngithub.owner=blackarcadia\ngithub.repo=axial-client\n").getBytes(java.nio.charset.StandardCharsets.UTF_8)); jar.closeEntry();
            if (helper) for (String name : new String[]{"LauncherUpgradeInstaller", "LauncherUpgradeInstaller$Signer", "WindowsLauncherUpgrade"}) {
                String resource = "com/axial/cosmetics/launcher/"+name+".class";
                jar.putNextEntry(new JarEntry(resource));
                try (var in = LauncherUpgradeInstaller.class.getClassLoader().getResourceAsStream(resource)) { assertNotNull(in); in.transferTo(jar); }
                jar.closeEntry();
            }
        }
        return path;
    }

    @Test void independentBridgeStillLoadsAfterOldLauncherRestoresItsOldCosmeticsJar() throws Exception {
        Path bridge = Path.of(System.getProperty("axial.test.launcherBridge"));
        Path mods = Files.createDirectories(root.resolve("mods"));
        Path installed = Files.copy(bridge, mods.resolve("axial-launcher-bridge.jar"));
        // Reproduce the old launcher's unconditional bundled-payload restoration.
        try (var old = new JarOutputStream(Files.newOutputStream(mods.resolve("axial-cosmetics.jar")))) {
            old.putNextEntry(new JarEntry("version.properties"));
            old.write("app.version=1.0.1\n".getBytes(java.nio.charset.StandardCharsets.UTF_8)); old.closeEntry();
        }
        try (var jar = new JarFile(installed.toFile())) {
            assertNotNull(jar.getJarEntry("com/axial/bootstrap/LauncherBridge.class"));
            assertNotNull(jar.getJarEntry("com/axial/bootstrap/WindowsLauncherUpgrade.class"));
            assertNull(jar.getJarEntry("com/axial/cosmetics/launcher/LegacyLauncherMigration.class"));
            assertTrue(new String(jar.getInputStream(jar.getJarEntry("fabric.mod.json")).readAllBytes()).contains("axial_launcher_bridge"));
        }
        try (var loader = new URLClassLoader(new java.net.URL[]{installed.toUri().toURL()}, ClassLoader.getPlatformClassLoader())) {
            Class<?> migration = loader.loadClass("com.axial.bootstrap.LegacyLauncherMigration");
            assertSame(loader, migration.getClassLoader());
            var properties = new Properties();
            try (var input = migration.getResourceAsStream("/axial-launcher-bridge.properties")) {
                assertNotNull(input); properties.load(input);
            }
            assertEquals("1", properties.getProperty("launcher.protocol"));
            assertEquals(System.getProperty("axial.test.launcherBridgeVersion"), properties.getProperty("app.version"));
            // These helpers must load without the cosmetics mod, Minecraft, or Fabric.
            assertNotNull(loader.loadClass("com.axial.bootstrap.WindowsLauncherUpgrade"));
            assertNotNull(loader.loadClass("com.axial.bootstrap.LauncherUpgradeInstaller"));
        }
    }
}
