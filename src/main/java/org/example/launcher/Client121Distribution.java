package org.example.launcher;

import com.google.gson.*;
import okhttp3.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.JarFile;
import java.util.zip.*;

/** Installs only the 1.21 distribution, independently of the legacy updater. */
final class Client121Distribution {
    static final String ASSET="AxialClient-1.21.zip";
    static final String RESOURCE="/client-bundles/1.21.zip";
    private static final String RECORD=".axial-1.21-distribution.json";
    private static final OkHttpClient HTTP=new OkHttpClient();
    record Artifact(String name,String sha256){}
    record Manifest(String minecraft,String build,List<Artifact> files){}

    static void ensureInstalled(Path gameDir,AppBuildInfo info,java.util.function.Consumer<String> progress)throws IOException {
        ensureInstalled(gameDir,info,progress,!Boolean.getBoolean("axial.skipUpdateCheck"));
    }
    static void ensureInstalled(Path gameDir,AppBuildInfo info,java.util.function.Consumer<String> progress,boolean checkRemote)throws IOException {
        if(gameDir.toAbsolutePath().normalize().equals(MinecraftVersion.V1_21_11.gameDirectory().toAbsolutePath().normalize())
                ||gameDir.toAbsolutePath().normalize().equals(MinecraftVersion.V26_2.gameDirectory().toAbsolutePath().normalize())
                ||gameDir.toAbsolutePath().normalize().equals(MinecraftVersion.V26_1.gameDirectory().toAbsolutePath().normalize()))
            throw new IOException("Minecraft 1.21 requires its separate installation directory");
        ClientInstallation.locked(gameDir,()->{
            Manifest installed=installed(gameDir);
            boolean healthy=healthy(gameDir);
            Manifest bundled=null;
            try(var in=Client121Distribution.class.getResourceAsStream(RESOURCE)){if(in!=null)bundled=readZipManifest(in);}
            if(bundled!=null && (installed==null||newer(bundled.build(),installed.build())||(!healthy&&bundled.build().equals(installed.build())))){
                progress.accept("Installing Minecraft 1.21 client");
                try(var in=Client121Distribution.class.getResourceAsStream(RESOURCE)){install(in,gameDir,bundled.build());}
                installed=installed(gameDir);
                healthy=healthy(gameDir);
            }
            if(checkRemote){
                try {
                    JsonObject release=latest(info);
                    if(release!=null){
                        String build=release.get("tag_name").getAsString().replaceFirst("^[vV]", "");
                        if(GitHubReleaseUpdater.buildNumber(build)>=0 && (installed==null||newer(build,installed.build())||(!healthy&&build.equals(installed.build())))){
                            String url=null;
                            for(var asset:release.getAsJsonArray("assets"))if(ASSET.equals(asset.getAsJsonObject().get("name").getAsString()))url=asset.getAsJsonObject().get("browser_download_url").getAsString();
                            if(url!=null){
                                progress.accept("Updating Minecraft 1.21 client");
                                try(var response=HTTP.newCall(new Request.Builder().url(url).build()).execute()){
                                    if(!response.isSuccessful()||response.body()==null)throw new IOException("Could not download Minecraft 1.21 update");
                                    install(response.body().byteStream(),gameDir,build);
                                }
                            }
                        }
                    }
                }catch(IOException|RuntimeException failure){progress.accept("Using the installed Minecraft 1.21 client");}
            }
            if(installed(gameDir)==null){
                if(bundled==null)throw new IOException("This launcher has no Minecraft 1.21 client bundle. Update the launcher and retry.");
                try(var in=Client121Distribution.class.getResourceAsStream(RESOURCE)){install(in,gameDir,bundled.build());}
            }
            verify(gameDir);
            return null;
        });
    }
    static boolean needsUpdate(Path game,String build){
        var current=installed(game);
        return current==null||newer(build,current.build())||(!healthy(game)&&build.equals(current.build()));
    }
    private static boolean newer(String candidate,String installed){
        long a=GitHubReleaseUpdater.buildNumber(candidate),b=GitHubReleaseUpdater.buildNumber(installed);
        return a>=0&&a>b;
    }
    private static JsonObject latest(AppBuildInfo info)throws IOException{
        String url="https://api.github.com/repos/"+info.githubOwner()+"/"+info.githubRepo()+"/releases?per_page=100";
        try(var response=HTTP.newCall(new Request.Builder().url(url).header("Accept","application/vnd.github+json").build()).execute()){
            if(!response.isSuccessful()||response.body()==null)return null;
            JsonObject best=null;long highest=-1;
            for(var entry:JsonParser.parseReader(response.body().charStream()).getAsJsonArray()){
                var release=entry.getAsJsonObject();if(release.has("draft")&&release.get("draft").getAsBoolean())continue;
                long build=GitHubReleaseUpdater.buildNumber(release.get("tag_name").getAsString());
                if(build<=highest)continue;
                for(var asset:release.getAsJsonArray("assets"))if(ASSET.equals(asset.getAsJsonObject().get("name").getAsString())){best=release;highest=build;break;}
            }
            return best;
        }
    }
    static Manifest parseManifest(String json)throws IOException{
        try{
            var root=JsonParser.parseString(json).getAsJsonObject();
            if(!"1.21".equals(root.get("minecraft").getAsString())||root.get("java").getAsInt()!=21)throw new IOException("Incorrect Minecraft 1.21 distribution metadata");
            var files=new ArrayList<Artifact>();var names=new HashSet<String>();
            for(var value:root.getAsJsonArray("files")){
                var file=value.getAsJsonObject();String name=file.get("name").getAsString(),hash=file.get("sha256").getAsString();
                if(!name.matches("[A-Za-z0-9._+\\-]+\\.jar")||!hash.matches("[a-f0-9]{64}")||!names.add(name))throw new IOException("Invalid Minecraft 1.21 artifact");
                files.add(new Artifact(name,hash));
            }
            if(!names.contains("axial-cosmetics.jar"))throw new IOException("Minecraft 1.21 client payload is missing");
            return new Manifest("1.21",root.get("build").getAsString(),List.copyOf(files));
        }catch(RuntimeException failure){throw new IOException("Unreadable Minecraft 1.21 distribution",failure);}
    }
    private static Manifest readZipManifest(InputStream input)throws IOException{
        try(var zip=new ZipInputStream(input)){
            for(ZipEntry entry;(entry=zip.getNextEntry())!=null;)if(entry.getName().equals("manifest.json"))return parseManifest(new String(zip.readNBytes(1_048_576),java.nio.charset.StandardCharsets.UTF_8));
        }
        throw new IOException("Minecraft 1.21 distribution manifest is missing");
    }
    private static Manifest installed(Path root){
        try{return parseManifest(Files.readString(root.resolve(RECORD)));}catch(IOException ignored){return null;}
    }
    private static boolean healthy(Path root){try{verify(root);return true;}catch(IOException failure){return false;}}
    static void verify(Path gameDir)throws IOException{
        Manifest manifest=installed(gameDir);if(manifest==null)throw new IOException("Minecraft 1.21 installation needs repair");
        for(var file:manifest.files()){
            Path jar=gameDir.resolve("mods").resolve(file.name());
            if(!Files.isRegularFile(jar)||!sha256(jar).equals(file.sha256()))throw new IOException("Minecraft 1.21 installation needs repair: "+file.name());
        }
    }
    static void install(InputStream input,Path gameDir,String expectedBuild)throws IOException{
        if(input==null)throw new IOException("Minecraft 1.21 client bundle is missing");
        Files.createDirectories(gameDir);
        Path transaction=Files.createTempDirectory(gameDir,".1.21-install-");
        Path stage=Files.createDirectory(transaction.resolve("mods")),mods=gameDir.resolve("mods"),backup=transaction.resolve("previous-mods");
        Manifest manifest=null;boolean swapped=false,committed=false;
        try{
            try(var zip=new ZipInputStream(input)){
                long total=0;
                for(ZipEntry entry;(entry=zip.getNextEntry())!=null;){
                    if(entry.isDirectory())continue;
                    String name=entry.getName();
                    if(name.equals("manifest.json"))manifest=parseManifest(new String(zip.readNBytes(1_048_576),java.nio.charset.StandardCharsets.UTF_8));
                    else if(name.startsWith("mods/")&&name.substring(5).matches("[A-Za-z0-9._+\\-]+\\.jar")){
                        Path file=stage.resolve(name.substring(5));if(Files.exists(file))throw new IOException("Duplicate distribution artifact");
                        try(var out=Files.newOutputStream(file)){
                            byte[] bytes=new byte[65536];int n;long size=0;
                            while((n=zip.read(bytes))!=-1){size+=n;total+=n;if(size>536_870_912L||total>2_147_483_648L)throw new IOException("Distribution exceeds supported size");out.write(bytes,0,n);}
                        }
                    }else throw new IOException("Unexpected distribution entry: "+name);
                }
            }
            if(manifest==null||!manifest.build().equals(expectedBuild))throw new IOException("Minecraft 1.21 update build does not match its release");
            Manifest previous=installed(gameDir);
            if(previous!=null&&newer(previous.build(),manifest.build()))throw new IOException("Refusing to downgrade Minecraft 1.21");
            var owned=new HashSet<String>();for(var file:manifest.files()){
                owned.add(file.name());Path jar=stage.resolve(file.name());
                if(!Files.isRegularFile(jar)||!sha256(jar).equals(file.sha256()))throw new IOException("Minecraft 1.21 artifact verification failed: "+file.name());
            }
            try(var entries=Files.list(stage)){if(entries.count()!=owned.size())throw new IOException("Unlisted Minecraft 1.21 artifacts");}
            try(var client=new JarFile(stage.resolve("axial-cosmetics.jar").toFile())){
                var metadata=client.getJarEntry("fabric.mod.json");
                if(metadata==null)throw new IOException("Minecraft 1.21 mod metadata is missing");
                try(var in=client.getInputStream(metadata)){
                    var mod=JsonParser.parseReader(new InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                    if(!"axial_cosmetics".equals(mod.get("id").getAsString())||!"1.21".equals(mod.getAsJsonObject("depends").get("minecraft").getAsString()))throw new IOException("Wrong client game version in distribution");
                    if(!mod.has("version")||!manifest.build().equals(mod.get("version").getAsString()))throw new IOException("Client build does not match distribution release");
                }
            }
            // Retain user-added mods; replace only files managed by the old/new distribution.
            var managed=new HashSet<>(owned);if(previous!=null)for(var file:previous.files())managed.add(file.name());
            if(Files.isDirectory(mods))try(var old=Files.list(mods)){
                for(Path file:old.toList())if(!managed.contains(file.getFileName().toString())){
                    if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS))throw new IOException("Unsupported entry in Minecraft 1.21 mods directory");
                    Files.copy(file,stage.resolve(file.getFileName()));
                }
            }
            var json=new JsonObject();json.addProperty("minecraft","1.21");json.addProperty("java",21);json.addProperty("build",manifest.build());
            var files=new JsonArray();for(var file:manifest.files()){var item=new JsonObject();item.addProperty("name",file.name());item.addProperty("sha256",file.sha256());files.add(item);}json.add("files",files);
            Path record=transaction.resolve("manifest.json");Files.writeString(record,new Gson().toJson(json));
            if(Files.exists(mods))Files.move(mods,backup);
            try{
                Files.move(stage,mods);swapped=true;
                try{Files.move(record,gameDir.resolve(RECORD),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
                catch(AtomicMoveNotSupportedException unsupported){Files.move(record,gameDir.resolve(RECORD),StandardCopyOption.REPLACE_EXISTING);}
                committed=true;
            }catch(IOException failure){
                if(swapped)deleteTree(mods);
                if(Files.exists(backup))Files.move(backup,mods);
                throw failure;
            }
        }finally{
            if(committed||!Files.exists(backup))try{deleteTree(transaction);}catch(IOException ignored){}
        }
    }
    static String sha256(Path file)throws IOException{
        try{
            var digest=MessageDigest.getInstance("SHA-256");
            try(var in=Files.newInputStream(file)){byte[] data=new byte[65536];int count;while((count=in.read(data))!=-1)digest.update(data,0,count);}
            return HexFormat.of().formatHex(digest.digest());
        }catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
    }
    private static void deleteTree(Path root)throws IOException{
        if(Files.exists(root))try(var files=Files.walk(root)){for(Path file:files.sorted(Comparator.reverseOrder()).toList())Files.delete(file);}
    }
}
