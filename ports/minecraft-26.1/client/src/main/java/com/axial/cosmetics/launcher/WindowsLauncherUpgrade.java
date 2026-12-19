package com.axial.cosmetics.launcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Windows-only handling for locked launcher processes and protected installs. */
final class WindowsLauncherUpgrade {
    private WindowsLauncherUpgrade() {}

    static boolean windows() { return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win"); }

    static boolean ownsLauncher(String command, Path target) {
        if (command == null || target.getParent() == null || target.getParent().getParent() == null) return false;
        Path expected = target.getParent().getParent().resolve("AxialLauncher.exe").toAbsolutePath().normalize();
        try { return expected.toString().equalsIgnoreCase(Path.of(command).toAbsolutePath().normalize().toString()); }
        catch (RuntimeException invalid) { return false; }
    }

    static Path packagedLauncher(String command) {
        if (command == null) return null;
        try {
            Path executable = Path.of(command).toAbsolutePath().normalize();
            if (!executable.getFileName().toString().equalsIgnoreCase("AxialLauncher.exe")) return null;
            Path directory = executable.getParent().resolve("app");
            if (!java.nio.file.Files.isDirectory(directory)) return null;
            try (var files = java.nio.file.Files.list(directory)) {
                for (Path jar : files.filter(java.nio.file.Files::isRegularFile).filter(path -> path.toString().endsWith(".jar")).toList()) {
                    try { LauncherUpgradeInstaller.metadata(jar); return jar; }
                    catch (IOException ignored) { }
                }
            }
        } catch (IOException | RuntimeException ignored) { }
        return null;
    }

    static Path launcherFromJava(String javaHome, String loginJava) {
        var paths = new ArrayList<Path>();
        try { if (javaHome != null && !javaHome.isBlank()) paths.add(Path.of(javaHome)); } catch (RuntimeException ignored) { }
        try { if (loginJava != null && !loginJava.isBlank()) paths.add(Path.of(loginJava).getParent()); } catch (RuntimeException ignored) { }
        for (Path start : paths) {
            Path directory = start;
            for (int i = 0; i < 4 && directory != null; i++, directory = directory.getParent()) {
                Path found = packagedLauncher(directory.resolve("AxialLauncher.exe").toString());
                if (found != null) return found;
            }
        }
        return null;
    }

    static long owner(Path target) {
        return ProcessHandle.current().parent()
                .filter(parent -> ownsLauncher(parent.info().command().orElse(null), target))
                .map(ProcessHandle::pid).orElse(0L);
    }

    static void releaseLauncher(long owner, Path target) throws Exception {
        if (owner <= 0 || owner == ProcessHandle.current().pid()) return;
        var process = ProcessHandle.of(owner);
        if (process.isEmpty() || !ownsLauncher(process.get().info().command().orElse(null), target)) return;
        // The game has already exited. Only stop the exact old packaged launcher,
        // which can otherwise leave a background JVM holding its JAR open forever.
        System.out.println("Closing the old launcher so Windows can release its files.");
        process.get().destroy();
        process.get().onExit().get(15, TimeUnit.SECONDS);
    }

    static int elevate(Path source, Path target, Path home) throws IOException, InterruptedException {
        String javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java.exe").toString();
        var arguments = List.of("-Daxial.upgrade.home=" + home, "-cp", source.toString(),
                LauncherUpgradeInstaller.class.getName(), target.toString(), "0", "0", "--elevated");
        String joined = arguments.stream().map(WindowsLauncherUpgrade::quoteArgument).collect(java.util.stream.Collectors.joining(" "));
        String script = "$ErrorActionPreference='Stop'; try { $p=Start-Process -FilePath " + powershell(javaExecutable)
                + " -ArgumentList " + powershell(joined) + " -Verb RunAs -Wait -PassThru; exit $p.ExitCode } catch { exit 1 }";
        String encoded = Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
        Process process = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        return process.waitFor();
    }

    private static String powershell(String value) { return "'" + value.replace("'", "''") + "'"; }

    static String quoteArgument(String value) {
        StringBuilder quoted = new StringBuilder("\"");
        int slashes = 0;
        for (char c : value.toCharArray()) {
            if (c == '\\') { slashes++; continue; }
            quoted.append("\\".repeat(c == '"' ? slashes * 2 + 1 : slashes));
            quoted.append(c); slashes = 0;
        }
        return quoted.append("\\".repeat(slashes * 2)).append('"').toString();
    }
}
