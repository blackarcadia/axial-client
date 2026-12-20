package org.example.launcher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.ArrayDeque;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;

class MinecraftVersionTest {
    @TempDir Path directory;
    @Test void legacyInstallationStaysPutAndNewVersionHasItsOwnDirectory(){
        assertEquals(directory.resolve("clients/1.21"),MinecraftVersion.V1_21.gameDirectory(directory));
        assertEquals(21,MinecraftVersion.V1_21.javaVersion());
        assertEquals(MinecraftVersion.V1_21,MinecraftVersion.profile("fabric-1.21"));
        assertTrue(MinecraftVersion.V1_21.legacyFamily());
        assertTrue(MinecraftVersion.V1_21_11.legacyFamily());
        assertFalse(MinecraftVersion.V26_1.legacyFamily());
        assertEquals(directory.resolve("client"),MinecraftVersion.V1_21_11.gameDirectory(directory));
        assertEquals(directory.resolve("clients/26.1"),MinecraftVersion.V26_1.gameDirectory(directory));
        assertEquals(directory.resolve("clients/26.2"),MinecraftVersion.V26_2.gameDirectory(directory));
        assertEquals(25,MinecraftVersion.V26_1.javaVersion());
        assertEquals(MinecraftVersion.V26_1,MinecraftVersion.profile("fabric-26.1"));
        assertEquals(25,MinecraftVersion.V26_2.javaVersion());
        assertEquals(MinecraftVersion.V26_2,MinecraftVersion.profile("fabric-26.2"));
        assertNotEquals(MinecraftVersion.V26_1.gameDirectory(directory),MinecraftVersion.V26_2.gameDirectory(directory));
        assertThrows(IllegalArgumentException.class,()->MinecraftVersion.profile("fabric-26.1.2"));
    }
    @Test void selectionPersistsAndInvalidSettingsFallBackToLegacy()throws Exception{
        var file=directory.resolve("selection.txt");var selection=new LauncherVersionSelection(file);
        assertEquals(MinecraftVersion.V1_21_11,selection.load());
        selection.save(MinecraftVersion.V1_21);assertEquals(MinecraftVersion.V1_21,selection.load());
        selection.save(MinecraftVersion.V26_1);assertEquals(MinecraftVersion.V26_1,selection.load());
        selection.save(MinecraftVersion.V26_2);assertEquals(MinecraftVersion.V26_2,selection.load());
        Files.writeString(file,"26.1.2");assertEquals(MinecraftVersion.V1_21_11,selection.load());
    }
    @Test void versionCannotChangeWhilePreparingOrLaunching(){
        var queue=new ArrayDeque<Runnable>();var changes=new int[1];
        var session=new LauncherSession(queue::add,new LauncherSession.Actions(){
            public void prepare(Consumer<String> progress){}
            public void launch(Consumer<String> progress){}
        },state->{});
        session.prepare();assertFalse(session.reprepare(()->changes[0]++));
        queue.remove().run();assertTrue(session.reprepare(()->changes[0]++));
        assertEquals(1,changes[0]);assertEquals(LauncherSession.Phase.PREPARING,session.state().phase());
        queue.remove().run();session.play();assertFalse(session.reprepare(()->changes[0]++));
        assertEquals(1,changes[0]);
    }
}
