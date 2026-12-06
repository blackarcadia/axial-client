package org.example.launcher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;

class LauncherSkinFacesTest {
    @TempDir Path cache;
    private static final String A="01234567-89ab-cdef-0123-456789abcdef",B="11234567-89ab-cdef-0123-456789abcdef";
    @Test void facesLoadOffTheUiThreadAndRemainAvailableFromDiskOffline()throws Exception {
        var calls=new AtomicInteger();BufferedImage face=image(Color.GREEN);
        try(var loader=new LauncherSkinFaces(cache,uuid->{assertFalse(SwingUtilities.isEventDispatchThread());calls.incrementAndGet();return face;})){
            var first=new CompletableFuture<BufferedImage>();
            SwingUtilities.invokeAndWait(()->loader.load(A,first::complete));
            assertSame(face,first.get(5,TimeUnit.SECONDS));
            var second=new CompletableFuture<BufferedImage>();loader.load(A,second::complete);
            assertSame(face,second.get(5,TimeUnit.SECONDS));assertEquals(1,calls.get());
        }
        try(var offline=new LauncherSkinFaces(cache,uuid->{throw new IOException("Offline");})){
            var restored=new CompletableFuture<BufferedImage>();offline.load(A,restored::complete);
            assertEquals(Color.GREEN.getRGB(),restored.get(5,TimeUnit.SECONDS).getRGB(4,4));
        }
    }
    @Test void invalidAndOversizedImagesAreRejectedBeforeRendering()throws Exception {
        assertThrows(IOException.class,()->LauncherSkinFaces.decode(new byte[]{1,2,3}));
        var bytes=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(257,257,BufferedImage.TYPE_INT_RGB),"png",bytes);
        assertThrows(IOException.class,()->LauncherSkinFaces.decode(bytes.toByteArray()));
    }
    @Test void aLateFaceResponseCannotReplaceTheNewlySelectedAccount()throws Exception {
        var callbacks=new HashMap<String,Consumer<BufferedImage>>();
        LauncherAccountPicker[] picker={null};
        SwingUtilities.invokeAndWait(()->{
            picker[0]=new LauncherAccountPicker(callbacks::put);
            picker[0].setSize(292,66);
            var one=new LauncherAccounts.Entry("a.json","First",A);
            var two=new LauncherAccounts.Entry("b.json","Second",B);
            picker[0].accounts(new LauncherAccounts.Snapshot(List.of(one,two),one),entry->{},()->{});picker[0].requestFace();
            picker[0].accounts(new LauncherAccounts.Snapshot(List.of(one,two),two),entry->{},()->{});picker[0].requestFace();
        });
        callbacks.get(B).accept(image(Color.GREEN));
        callbacks.get(A).accept(image(Color.RED));
        SwingUtilities.invokeAndWait(()->{
            BufferedImage rendered=new BufferedImage(292,66,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=rendered.createGraphics();picker[0].printAll(g);g.dispose();
            assertEquals(Color.GREEN.getRGB(),rendered.getRGB(29,33));
            try{
                Path directory=Path.of("build/reports/launcher");Files.createDirectories(directory);
                ImageIO.write(rendered,"png",directory.resolve("skin-face-preview.png").toFile());
            }catch(IOException error){throw new RuntimeException(error);}
        });
    }
    private static BufferedImage image(Color color){
        BufferedImage face=new BufferedImage(8,8,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=face.createGraphics();g.setColor(color);g.fillRect(0,0,8,8);g.dispose();return face;
    }
}
