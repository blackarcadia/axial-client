package org.example.launcher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.io.*;
import java.util.zip.*;
import static org.junit.jupiter.api.Assertions.*;

class GameJavaRuntimeTest {
    @TempDir Path root;
    @Test void archivePathsCannotEscapeTheRuntimeDirectory()throws Exception{
        assertThrows(IOException.class,()->GameJavaRuntime.entry(root,"../outside"));
        assertThrows(IOException.class,()->GameJavaRuntime.entry(root,"/outside"));
        assertThrows(IOException.class,()->GameJavaRuntime.entry(root,"..\\outside"));
        assertEquals(root.resolve("jdk/bin/java"),GameJavaRuntime.entry(root,"jdk/bin/java"));
    }
    @Test void zipRuntimeExtractionRejectsTraversalBeforeWritingOutside()throws Exception{
        Path zip=root.resolve("runtime.zip"),target=Files.createDirectory(root.resolve("runtime"));
        try(var out=new ZipOutputStream(Files.newOutputStream(zip))){out.putNextEntry(new ZipEntry("../escaped"));out.write(1);out.closeEntry();}
        assertThrows(IOException.class,()->GameJavaRuntime.unpack(zip,target,true));assertFalse(Files.exists(root.resolve("escaped")));
    }
}
