package org.example.launcher;

import com.google.gson.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.util.*;
import java.util.jar.*;
import java.util.zip.*;
import static org.junit.jupiter.api.Assertions.*;

class AllVersionUpdateTest {
    @TempDir Path temporary;
    static byte[] jar(Map<String,byte[]> entries)throws Exception{
        var out=new ByteArrayOutputStream();
        try(var jar=new JarOutputStream(out)){for(var entry:entries.entrySet()){jar.putNextEntry(new JarEntry(entry.getKey()));jar.write(entry.getValue());jar.closeEntry();}}
        return out.toByteArray();
    }
    static byte[] client(String version,String build)throws Exception{
        return jar(Map.of("version.properties",("app.version="+build+"\n").getBytes(),"fabric.mod.json",("{\"id\":\"axial_cosmetics\",\"version\":\""+build+"\",\"depends\":{\"minecraft\":\""+version+"\"}}").getBytes()));
    }
    static byte[] distribution(String version,String build,boolean corrupt)throws Exception{
        byte[] payload=client(version,build);
        var manifest=new JsonObject();manifest.addProperty("minecraft",version);manifest.addProperty("build",build);manifest.addProperty("java",version.startsWith("26")?25:21);
        var file=new JsonObject();file.addProperty("name","axial-cosmetics.jar");file.addProperty("sha256",corrupt?"0".repeat(64):HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(payload)));
        var files=new JsonArray();files.add(file);manifest.add("files",files);
        var bytes=new ByteArrayOutputStream();try(var zip=new ZipOutputStream(bytes)){
            zip.putNextEntry(new ZipEntry("manifest.json"));zip.write(manifest.toString().getBytes());zip.closeEntry();
            zip.putNextEntry(new ZipEntry("mods/axial-cosmetics.jar"));zip.write(payload);zip.closeEntry();
        }return bytes.toByteArray();
    }
    Path staged(String build,boolean corrupt262)throws Exception{
        Path stage=Files.createTempDirectory(temporary,"release-");Files.createDirectories(stage.resolve("app"));
        var entries=new HashMap<String,byte[]>();entries.put("version.properties",("app.version="+build+"\n").getBytes());entries.put("axial-cosmetics.jar",client("1.21.11",build));
        for(String version:List.of("1.21","26.1","26.2"))entries.put("client-bundles/"+version+".zip",distribution(version,build,corrupt262&&version.equals("26.2")));
        Files.write(stage.resolve("app/client-all.jar"),jar(entries));return stage;
    }
    GitHubReleaseUpdater updater(){return new GitHubReleaseUpdater(new AppBuildInfo("1.0.100","release","owner","repo","app.zip"));}
    @Test void oneReleasePreparesEveryVersionAndSwitchingNeedsNoNewPayload()throws Exception{
        Path root=temporary.resolve("home");
        for(var version:MinecraftVersion.values()){
            Path game=version.gameDirectory(root);Files.createDirectories(game.resolve("saves"));Files.writeString(game.resolve("saves/keep.txt"),"world");
        }
        Path release=staged("1.0.501",false);updater().installAllClientUpdates(release,"1.0.501",root,null);
        for(var version:MinecraftVersion.values()){
            Path game=version.gameDirectory(root);assertEquals("world",Files.readString(game.resolve("saves/keep.txt")));assertEquals("1.0.501",GitHubReleaseUpdater.installedClientBuild(game));
        }
        Client121Distribution.verify(MinecraftVersion.V1_21.gameDirectory(root));Client26Distribution.verify(MinecraftVersion.V26_1.gameDirectory(root));Client262Distribution.verify(MinecraftVersion.V26_2.gameDirectory(root));
        Path record=MinecraftVersion.V26_1.gameDirectory(root).resolve(".axial-26.1-distribution.json");FileTime original=FileTime.fromMillis(123456000);Files.setLastModifiedTime(record,original);
        updater().installAllClientUpdates(release,"1.0.501",root,null);assertEquals(original,Files.getLastModifiedTime(record));
        updater().installAllClientUpdates(staged("1.0.500",false),"1.0.500",root,null);
        for(var version:MinecraftVersion.values())assertEquals("1.0.501",GitHubReleaseUpdater.installedClientBuild(version.gameDirectory(root)));
    }
    @Test void damagedVersionDoesNotReplaceItsWorkingInstallationOrStopOtherVersions()throws Exception{
        Path root=temporary.resolve("home");updater().installAllClientUpdates(staged("1.0.500",false),"1.0.500",root,null);
        assertThrows(IOException.class,()->updater().installAllClientUpdates(staged("1.0.501",true),"1.0.501",root,null));
        assertEquals("1.0.501",GitHubReleaseUpdater.installedClientBuild(MinecraftVersion.V26_1.gameDirectory(root)));
        assertEquals("1.0.500",GitHubReleaseUpdater.installedClientBuild(MinecraftVersion.V26_2.gameDirectory(root)));
        Client262Distribution.verify(MinecraftVersion.V26_2.gameDirectory(root));
    }
    @Test void lightweightAssetIsPreferredWithFullInstallerFallback()throws Exception{
        for(boolean lightweight:new boolean[]{true,false}){
            var assets=new JsonArray();var full=new JsonObject();full.addProperty("name","AxialLauncher.app.zip");full.addProperty("browser_download_url","https://example.com/full.zip");assets.add(full);
            if(lightweight){var small=new JsonObject();small.addProperty("name","AxialLauncher-mac-update.zip");small.addProperty("browser_download_url","https://example.com/small.zip");assets.add(small);}
            var release=new JsonObject();release.addProperty("tag_name","v1.0.501");release.addProperty("draft",false);release.add("assets",assets);var releases=new JsonArray();releases.add(release);
            var http=new okhttp3.OkHttpClient.Builder().addInterceptor(chain->new okhttp3.Response.Builder().request(chain.request()).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK").body(okhttp3.ResponseBody.create(releases.toString(),okhttp3.MediaType.get("application/json"))).build()).build();
            var updater=new GitHubReleaseUpdater(new AppBuildInfo("1.0.100","release","owner","repo","AxialLauncher.app.zip"),http,temporary.resolve("updates"));
            assertEquals(java.net.URI.create(lightweight?"https://example.com/small.zip":"https://example.com/full.zip"),updater.checkForLauncherUpdate().downloadUri());
        }
    }
}
