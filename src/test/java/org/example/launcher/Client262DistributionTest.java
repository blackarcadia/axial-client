package org.example.launcher;

import com.google.gson.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.jar.*;
import java.util.zip.*;
import static org.junit.jupiter.api.Assertions.*;

class Client262DistributionTest {
    @TempDir Path root;
    private byte[] client(String minecraft,String build)throws Exception{
        var bytes=new ByteArrayOutputStream();
        try(var jar=new JarOutputStream(bytes)){
            jar.putNextEntry(new JarEntry("fabric.mod.json"));
            jar.write(("{\"id\":\"axial_cosmetics\",\"version\":\""+build+"\",\"depends\":{\"minecraft\":\""+minecraft+"\"}}").getBytes(java.nio.charset.StandardCharsets.UTF_8));jar.closeEntry();
        }
        return bytes.toByteArray();
    }
    private byte[] bundle(String build,String minecraft,boolean corrupt)throws Exception{
        return bundle(build,minecraft,corrupt,build);
    }
    private byte[] bundle(String build,String minecraft,boolean corrupt,String clientBuild)throws Exception{
        byte[] client=client(minecraft,clientBuild);
        var manifest=new JsonObject();manifest.addProperty("minecraft","26.2");manifest.addProperty("java",25);manifest.addProperty("build",build);
        var files=new JsonArray();var file=new JsonObject();file.addProperty("name","axial-cosmetics.jar");
        file.addProperty("sha256",corrupt?"0".repeat(64):HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(client)));files.add(file);manifest.add("files",files);
        var out=new ByteArrayOutputStream();try(var zip=new ZipOutputStream(out)){
            zip.putNextEntry(new ZipEntry("manifest.json"));zip.write(new Gson().toJson(manifest).getBytes(java.nio.charset.StandardCharsets.UTF_8));zip.closeEntry();
            zip.putNextEntry(new ZipEntry("mods/axial-cosmetics.jar"));zip.write(client);zip.closeEntry();
        }
        return out.toByteArray();
    }
    private void install(String build,String version,boolean corrupt)throws Exception{Client262Distribution.install(new ByteArrayInputStream(bundle(build,version,corrupt)),root,build);}
    @Test void installsTheActualProductionDistribution()throws Exception{
        String archive=System.getProperty("axial.test.client262Bundle");
        org.junit.jupiter.api.Assumptions.assumeTrue(archive!=null,"Run with -Pwith262Client to verify production packaging");
        String build;
        try(var zip=new ZipFile(archive)){
            var metadata=JsonParser.parseReader(new InputStreamReader(zip.getInputStream(zip.getEntry("manifest.json")))).getAsJsonObject();
            build=metadata.get("build").getAsString();
            assertTrue(metadata.getAsJsonArray("files").size()>=23);
        }
        try(var input=Files.newInputStream(Path.of(archive))){Client262Distribution.install(input,root,build);}
        Client262Distribution.verify(root);
        try(var jar=new JarFile(root.resolve("mods/axial-cosmetics.jar").toFile())){
            assertFalse(jar.stream().anyMatch(entry->entry.getName().startsWith("client-bundles/")),"Game mods must not duplicate other versions");
            assertNull(jar.getJarEntry("loading-background.mp4"),"Launcher video must not be copied into game mods");
            assertNotNull(jar.getJarEntry("net/raphimc/minecraftauth/MinecraftAuth.class"));
            assertNotNull(jar.getJarEntry("okhttp3/OkHttpClient.class"));
            assertNotNull(jar.getJarEntry("assets/axial_cosmetics/textures/gui/title/main_menu_background.png"));
            assertTrue(jar.stream().anyMatch(entry->entry.getName().startsWith("META-INF/jars/axialutils")));
            assertFalse(jar.stream().anyMatch(entry->entry.getName().startsWith("org/example/")));
        }
    }

    @Test void installsVerifiedPayloadAndKeepsUserFiles()throws Exception{
        Files.createDirectories(root.resolve("mods"));Files.writeString(root.resolve("mods/user-mod.jar"),"user");Files.createDirectories(root.resolve("saves"));Files.writeString(root.resolve("saves/world.txt"),"world");
        install("1.0.10","26.2",false);Client262Distribution.verify(root);
        assertEquals("user",Files.readString(root.resolve("mods/user-mod.jar")));assertEquals("world",Files.readString(root.resolve("saves/world.txt")));
    }
    @Test void wrongGameVersionOrBadChecksumNeverReplaceWorkingMods()throws Exception{
        install("1.0.10","26.2",false);byte[] before=Files.readAllBytes(root.resolve("mods/axial-cosmetics.jar"));
        assertThrows(IOException.class,()->install("1.0.11","1.21.11",false));
        assertThrows(IOException.class,()->install("1.0.11","26.1",false));
        assertThrows(IOException.class,()->install("1.0.11","26.2",true));
        assertArrayEquals(before,Files.readAllBytes(root.resolve("mods/axial-cosmetics.jar")));Client262Distribution.verify(root);
    }
    @Test void neverInstallsIntoAnotherManagedVersionsDirectory() {
        for(var version:new MinecraftVersion[]{MinecraftVersion.V1_21_11,MinecraftVersion.V26_1})
            assertThrows(IOException.class,()->Client262Distribution.ensureInstalled(version.gameDirectory(),AppBuildInfo.load(),message->{}));
    }
    @Test void rejectsOlderReleaseAndMismatchedReleaseMetadata()throws Exception{
        install("1.0.10","26.2",false);
        assertThrows(IOException.class,()->install("1.0.9","26.2",false));
        assertThrows(IOException.class,()->Client262Distribution.install(new ByteArrayInputStream(bundle("1.0.11","26.2",false)),root,"1.0.12"));
        Client262Distribution.verify(root);
    }
    @Test void mismatchedClientBuildNeverReplacesWorkingInstallation()throws Exception{
        install("1.0.10","26.2",false);
        byte[] before=Files.readAllBytes(root.resolve("mods/axial-cosmetics.jar"));
        assertThrows(IOException.class,()->Client262Distribution.install(
                new ByteArrayInputStream(bundle("1.0.11","26.2",false,"1.0.9")),root,"1.0.11"));
        assertArrayEquals(before,Files.readAllBytes(root.resolve("mods/axial-cosmetics.jar")));
        Client262Distribution.verify(root);
    }
    @Test void failedManifestCommitRestoresPreviousMods()throws Exception{
        Files.createDirectories(root.resolve("mods"));Files.writeString(root.resolve("mods/axial-cosmetics.jar"),"old client");
        Files.createDirectory(root.resolve(".axial-26.2-distribution.json"));Files.writeString(root.resolve(".axial-26.2-distribution.json/block"),"block replacement");
        assertThrows(IOException.class,()->install("1.0.10","26.2",false));
        assertEquals("old client",Files.readString(root.resolve("mods/axial-cosmetics.jar")));
    }
    @Test void invalidManifestNamesAndGameVersionsAreRejected(){
        assertThrows(IOException.class,()->Client262Distribution.parseManifest("{\"minecraft\":\"1.21.11\",\"java\":25}"));
        assertThrows(IOException.class,()->Client262Distribution.parseManifest("{\"minecraft\":\"26.2\",\"java\":25,\"build\":\"1.0.1\",\"files\":[{\"name\":\"../client.jar\",\"sha256\":\""+"0".repeat(64)+"\"}]}"));
    }
}
