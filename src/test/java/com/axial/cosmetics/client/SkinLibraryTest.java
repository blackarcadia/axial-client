package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class SkinLibraryTest {
    @TempDir Path root;
    MinecraftSkinService.Skin skin(int color)throws Exception{
        var image=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);image.setRGB(12,12,color);
        var bytes=new ByteArrayOutputStream();ImageIO.write(image,"png",bytes);return MinecraftSkinService.read(bytes.toByteArray());
    }
    @Test void collectionPersistsCopiedPngNamesAndVariantsAcrossInstances()throws Exception{
        var library=new SkinLibrary(root.resolve("skins"));var png=skin(0xff335577);
        var entry=library.save(null,"Space suit",png,MinecraftSkinService.Variant.SLIM);
        var reopened=new SkinLibrary(root.resolve("skins"));
        assertEquals(List.of(entry),reopened.load().entries());assertArrayEquals(png.png(),reopened.skin(entry).png());
        assertEquals(MinecraftSkinService.Variant.SLIM,entry.variant());
        assertTrue(Files.exists(root.resolve("skins").resolve(entry.file())));
    }
    @Test void accountsHaveIndependentActiveSkinsAndEditingDoesNotApplyChanges()throws Exception{
        var library=new SkinLibrary(root);UUID a=UUID.randomUUID(),b=UUID.randomUUID();var png=skin(0xff779944);
        var first=library.save(null,"First",png,MinecraftSkinService.Variant.CLASSIC);
        var second=library.save(null,"Second",png,MinecraftSkinService.Variant.SLIM);
        library.used(a,first.id());library.used(b,second.id());
        var renamed=library.save(first.id(),"Renamed",png,MinecraftSkinService.Variant.CLASSIC);
        assertEquals(first.id(),renamed.id());assertEquals(first.id(),library.load().active().get(a));
        library.save(first.id(),"Changed PNG",skin(0xff884422),MinecraftSkinService.Variant.CLASSIC);
        assertFalse(library.load().active().containsKey(a));assertEquals(second.id(),library.load().active().get(b));
        library.used(a,"default_alex");assertEquals("default_alex",library.load().active().get(a));
        library.used(a,null);assertFalse(library.load().active().containsKey(a));
    }
    @Test void duplicatedSkinsAreIndependentAndDeletingDoesNotChangeOtherEntries()throws Exception{
        var library=new SkinLibrary(root);var first=library.save(null,"Original",skin(0xff334455),MinecraftSkinService.Variant.CLASSIC);
        var copy=library.save(null,SkinLibrary.copyName(first.name()),library.skin(first),first.variant());
        assertNotEquals(first.id(),copy.id());assertNotEquals(first.file(),copy.file());assertArrayEquals(library.skin(first).png(),library.skin(copy).png());
        UUID account=UUID.randomUUID();library.used(account,first.id());library.delete(first.id());
        assertEquals(List.of(copy),library.load().entries());assertFalse(library.load().active().containsKey(account));
        assertNotNull(library.skin(copy));
    }
    @Test void invalidMetadataAndNamesNeverOverwriteTheExistingLibrary()throws Exception{
        var library=new SkinLibrary(root);var png=skin(0xff123456);library.save(null,"Valid",png,MinecraftSkinService.Variant.CLASSIC);
        byte[] previous=Files.readAllBytes(root.resolve("library.json"));
        assertThrows(IllegalArgumentException.class,()->library.save(null," ",png,MinecraftSkinService.Variant.CLASSIC));
        assertThrows(IllegalArgumentException.class,()->library.save(null,"bad\nname",png,MinecraftSkinService.Variant.CLASSIC));
        assertArrayEquals(previous,Files.readAllBytes(root.resolve("library.json")));
        var json=com.google.gson.JsonParser.parseString(new String(previous,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();json.getAsJsonArray("skins").get(0).getAsJsonObject().addProperty("file","../../outside.png");
        Files.writeString(root.resolve("library.json"),json.toString());assertThrows(IOException.class,library::load);
    }
    @Test void concurrentInstancesDoNotLoseSavedSkins()throws Exception{
        var png=skin(0xff445566);var jobs=new ArrayList<java.util.concurrent.FutureTask<Void>>();
        for(int i=0;i<6;i++){
            String name="Skin "+i;var job=new java.util.concurrent.FutureTask<Void>(()->{new SkinLibrary(root).save(null,name,png,MinecraftSkinService.Variant.CLASSIC);return null;});
            jobs.add(job);Thread.ofVirtual().start(job);
        }
        for(var job:jobs)job.get(10,java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(6,new SkinLibrary(root).load().entries().size());
    }
    @Test void allNineDefaultCardsContainValidMinecraftSkinResources()throws Exception{
        assertEquals(9,SkinLibrary.DEFAULTS.size());
        for(var preset:SkinLibrary.DEFAULTS)try(var input=getClass().getResourceAsStream(preset.resource())){
            assertNotNull(input,preset.name());assertEquals(64,MinecraftSkinService.read(input.readAllBytes()).height());
        }
    }
    @Test void launcherImportCopiesEmbeddedSkinsAndDoesNotDuplicateThemOnReimport()throws Exception{
        var png=skin(0xff334455);var row=new com.google.gson.JsonObject();row.addProperty("name","From launcher");row.addProperty("slim",true);row.addProperty("skinImage","data:image/png;base64,"+Base64.getEncoder().encodeToString(png.png()));
        var skins=new com.google.gson.JsonObject();skins.add("skin_1",row);var json=new com.google.gson.JsonObject();json.add("skins",skins);
        Path file=root.resolve("launcher_skins.json");Files.writeString(file,json.toString());
        var imported=LauncherSkinImport.read(file);assertEquals(1,imported.size());assertEquals(MinecraftSkinService.Variant.SLIM,imported.getFirst().variant());
        var library=new SkinLibrary(root.resolve("collection"));assertEquals(1,LauncherSkinImport.copy(library,imported));assertEquals(0,LauncherSkinImport.copy(library,imported));
        Files.delete(file);var entry=library.load().entries().getFirst();assertArrayEquals(png.png(),library.skin(entry).png());
    }
}
