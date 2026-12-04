package org.example.launcher;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LauncherBrowserRuntimeTest {
    public static class AccessProbe {
        public static void main(String[] args) {
            if (!LauncherBrowserRuntime.hasBrowserAccess()) System.exit(2);
            System.out.println("BROWSER_ACCESS_OK");
        }
    }

    @Test void recoveryCommandReallyOpensTheRequiredPackagesInAFreshJvm() throws Exception {
        if (!ClientPaths.isMac()) return;
        var command = LauncherBrowserRuntime.command(AccessProbe.class.getName(), List.of(), List.of(),
                System.getProperty("axial.test.runtimeClasspath", System.getProperty("java.class.path")));
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        try {
            assertTrue(process.waitFor(20, java.util.concurrent.TimeUnit.SECONDS));
            String output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertEquals(0, process.exitValue(), output);
            assertTrue(output.contains("BROWSER_ACCESS_OK"), output);
        } finally { if (process.isAlive()) process.destroyForcibly(); }
    }

    @Test void olderBundleRelaunchPreservesArgumentsAndAddsChromiumAccess() {
        String classpath = "/Applications/Axial Launcher.app/Contents/app/launcher.jar";
        var command = LauncherBrowserRuntime.command("org.example.Main", List.of("argument with spaces"),
                List.of("-Daxial.skipUpdateCheck=true", "-Xmx512m", "-agentlib:jdwp=transport=dt_socket,address=5005", "-XstartOnFirstThread"), classpath);
        assertTrue(command.contains("-Daxial.skipUpdateCheck=true"));
        assertTrue(command.contains("-Xmx512m"));
        assertTrue(command.contains("--enable-native-access=ALL-UNNAMED"));
        for (String name : LauncherBrowserRuntime.PACKAGES)
            assertTrue(command.contains("--add-opens=java.desktop/" + name + "=ALL-UNNAMED"));
        assertFalse(command.stream().anyMatch(value -> value.startsWith("-agentlib:")));
        assertFalse(command.contains("-XstartOnFirstThread"));
        assertEquals(classpath, command.get(command.indexOf("-cp") + 1));
        assertEquals("argument with spaces", command.getLast());
        assertTrue(command.contains("-Daxial.browserJvmRelaunched=true"));
    }
}
