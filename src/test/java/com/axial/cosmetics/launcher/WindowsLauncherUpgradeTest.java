package com.axial.cosmetics.launcher;

import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class WindowsLauncherUpgradeTest {
    @Test void onlyTheExactPackagedLauncherCanBeClosed() {
        Path root = Path.of("fixtures", "Axial Launcher").toAbsolutePath();
        Path target = root.resolve("app/old-all.jar");
        assertTrue(WindowsLauncherUpgrade.ownsLauncher(root.resolve("AxialLauncher.exe").toString(), target));
        assertFalse(WindowsLauncherUpgrade.ownsLauncher(root.resolve("runtime/bin/java.exe").toString(), target));
        assertFalse(WindowsLauncherUpgrade.ownsLauncher(root.getParent().resolve("Other/AxialLauncher.exe").toString(), target));
        assertFalse(WindowsLauncherUpgrade.ownsLauncher(null, target));
    }

    @Test void elevatedJavaArgumentsPreserveSpacesQuotesAndTrailingBackslashes() {
        assertEquals("\"C:\\Program Files\\Axial\\client.jar\"", WindowsLauncherUpgrade.quoteArgument("C:\\Program Files\\Axial\\client.jar"));
        assertEquals("\"a\\\"b\"", WindowsLauncherUpgrade.quoteArgument("a\"b"));
        assertEquals("\"C:\\Axial\\\\\"", WindowsLauncherUpgrade.quoteArgument("C:\\Axial\\"));
        assertEquals("\"\"", WindowsLauncherUpgrade.quoteArgument(""));
    }
}
