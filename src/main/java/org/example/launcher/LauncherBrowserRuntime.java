package org.example.launcher;

import java.awt.Component;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

/** Handles older macOS app bundles whose jpackage configuration predates Chromium. */
public final class LauncherBrowserRuntime {
    private static final String RETRIED = "axial.browserJvmRelaunched";
    static final List<String> PACKAGES = List.of("sun.awt", "sun.lwawt", "sun.lwawt.macosx");

    private LauncherBrowserRuntime() {}

    public static boolean relaunchIfNeeded(String[] arguments) throws IOException {
        if (!ClientPaths.isMac() || hasBrowserAccess()) return false;
        if (Boolean.getBoolean(RETRIED)) throw new IOException("Chromium JVM access is still unavailable after relaunch");
        var command = command("org.example.Main", List.of(arguments),
                ManagementFactory.getRuntimeMXBean().getInputArguments(), MicrosoftLoginProcess.launcherClasspath());
        new ProcessBuilder(command).inheritIO().start();
        return true;
    }

    static boolean hasBrowserAccess() {
        Module desktop = Component.class.getModule(), launcher = LauncherBrowserRuntime.class.getModule();
        return PACKAGES.stream().allMatch(name -> desktop.isOpen(name, launcher));
    }

    static List<String> command(String mainClass, List<String> arguments, List<String> vmArguments, String classpath) {
        var command = new ArrayList<String>();
        command.add(MicrosoftLoginProcess.javaExecutable());
        // Preserve application properties and memory settings, but do not duplicate
        // debugger/agent ports or jpackage's native main-thread startup settings.
        for (String option : vmArguments)
            if (option.startsWith("-D") || option.startsWith("-Xmx") || option.startsWith("-Xms")
                    || option.startsWith("-XX:") || option.startsWith("--add-opens=")
                    || option.startsWith("--add-exports=")) command.add(option);
        command.add("-D" + RETRIED + "=true");
        if (ClientPaths.isMac()) command.add("-Xdock:name=AxialLauncher");
        command.add("--enable-native-access=ALL-UNNAMED");
        for (String name : PACKAGES) command.add("--add-opens=java.desktop/" + name + "=ALL-UNNAMED");
        command.addAll(List.of("-cp", classpath, mainClass));
        command.addAll(arguments);
        return List.copyOf(command);
    }
}
