package org.example.launcher;

import com.google.gson.*;
import okhttp3.*;
import org.apache.commons.compress.archivers.tar.*;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;

/** Keeps Minecraft 26.1's Java 25 separate from the launcher's Java runtime. */
final class GameJavaRuntime {
    private static final OkHttpClient HTTP=new OkHttpClient.Builder().readTimeout(java.time.Duration.ofMinutes(3)).build();
    static String executable(MinecraftVersion version,java.util.function.Consumer<String> progress)throws IOException{
        String binary=ClientPaths.isWindows()?"java.exe":"java";
        if(Runtime.version().feature()>=version.javaVersion())return Path.of(System.getProperty("java.home"),"bin",binary).toString();
        if(version!=MinecraftVersion.V26_1)throw new IOException("Java "+version.javaVersion()+" is required");
        String os=ClientPaths.isWindows()?"windows":ClientPaths.isMac()?"mac":"linux";
        String cpu=System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        String arch=switch(cpu){case "aarch64","arm64"->"aarch64";case "amd64","x86_64"->"x64";default->throw new IOException("Minecraft 26.1 requires a supported 64-bit system");};
        Path runtimes=ClientPaths.appRoot().resolve("runtimes");Files.createDirectories(runtimes);
        return ClientInstallation.locked(runtimes,()->provision(runtimes,os,arch,binary,progress));
    }
    private static String provision(Path runtimes,String os,String arch,String binary,java.util.function.Consumer<String> progress)throws IOException{
        Path target=runtimes.resolve("java25-"+os+"-"+arch);
        Path cached=locate(target,binary);if(cached!=null)return cached.toString();
        progress.accept("Preparing Java 25 for Minecraft 26.1");
        String api="https://api.adoptium.net/v3/assets/latest/25/hotspot?architecture="+arch+"&image_type=jre&os="+os+"&vendor=eclipse";
        JsonObject artifact;
        try(var response=HTTP.newCall(new Request.Builder().url(api).build()).execute()){
            if(!response.isSuccessful()||response.body()==null)throw new IOException("Could not find Java 25 for this system");
            var releases=JsonParser.parseReader(response.body().charStream()).getAsJsonArray();
            if(releases.isEmpty())throw new IOException("Java 25 is unavailable for this system");
            artifact=releases.get(0).getAsJsonObject().getAsJsonObject("binary").getAsJsonObject("package");
        }
        String hash=artifact.get("checksum").getAsString(),url=artifact.get("link").getAsString();
        if(!hash.matches("[a-fA-F0-9]{64}")||!url.startsWith("https://"))throw new IOException("Invalid Java 25 download metadata");
        Path transaction=Files.createTempDirectory(runtimes,".java25-");Path archive=transaction.resolve("runtime.archive"),stage=Files.createDirectory(transaction.resolve("runtime"));
        Path previous=transaction.resolve("previous");boolean installed=false;
        try{
            try(var response=HTTP.newCall(new Request.Builder().url(url).build()).execute()){
                if(!response.isSuccessful()||response.body()==null)throw new IOException("Could not download Java 25");
                try(var in=response.body().byteStream()){Files.copy(in,archive);}
            }
            if(!Client26Distribution.sha256(archive).equalsIgnoreCase(hash))throw new IOException("Java 25 download verification failed");
            unpack(archive,stage,artifact.get("name").getAsString().endsWith(".zip"));
            Path java=locate(stage,binary);if(java==null)throw new IOException("Downloaded runtime does not contain Java 25");
            Path relative=stage.relativize(java);
            if(Files.exists(target))Files.move(target,previous);
            try{Files.move(stage,target);installed=true;}
            catch(IOException failure){if(Files.exists(previous))Files.move(previous,target);throw failure;}
            return target.resolve(relative).toString();
        }finally{
            // The previous runtime is kept if replacement could not be committed.
            if(installed||!Files.exists(previous))try{deleteTree(transaction);}catch(IOException ignored){}
        }
    }
    private static Path locate(Path root,String binary)throws IOException{
        if(!Files.isDirectory(root))return null;
        try(var files=Files.walk(root,7)){
            for(Path file:files.filter(p->p.getFileName().toString().equals(binary)&&p.getParent().getFileName().toString().equals("bin")).toList()){
                Path release=file.getParent().getParent().resolve("release");
                if(!Files.isRegularFile(file)||!Files.isRegularFile(release))continue;
                var properties=new Properties();try(var in=Files.newInputStream(release)){properties.load(in);}
                String value=properties.getProperty("JAVA_VERSION","").replace("\"","");
                if((value.equals("25")||value.startsWith("25."))&&file.toRealPath().startsWith(root.toRealPath()))return file;
            }
        }
        return null;
    }
    static Path entry(Path root,String name)throws IOException{
        Path path=root.resolve(name).normalize();
        if(!path.startsWith(root.normalize())||name.contains("\\")||name.startsWith("/"))throw new IOException("Invalid runtime archive path");
        return path;
    }
    static void unpack(Path archive,Path root,boolean zip)throws IOException{
        if(zip){
            try(var input=new ZipInputStream(Files.newInputStream(archive))){
                for(ZipEntry item;(item=input.getNextEntry())!=null;){
                    Path path=entry(root,item.getName());
                    if(item.isDirectory())Files.createDirectories(path);
                    else{Files.createDirectories(path.getParent());Files.copy(input,path);}
                }
            }
        }else{
            record Link(Path path,String target,boolean symbolic){}
            var links=new ArrayList<Link>();
            try(var input=new TarArchiveInputStream(new GzipCompressorInputStream(Files.newInputStream(archive)))){
                for(TarArchiveEntry item;(item=input.getNextTarEntry())!=null;){
                    Path path=entry(root,item.getName());
                    if(item.isSymbolicLink()||item.isLink()){links.add(new Link(path,item.getLinkName(),item.isSymbolicLink()));continue;}
                    if(item.isDirectory())Files.createDirectories(path);
                    else if(item.isFile()){
                        Files.createDirectories(path.getParent());Files.copy(input,path);
                        if((item.getMode()&0111)!=0&&!path.toFile().setExecutable(true,false))throw new IOException("Could not prepare Java executable");
                    }else throw new IOException("Unsupported runtime archive entry");
                }
            }
            for(var link:links){
                Path resolved=link.symbolic()?link.path().getParent().resolve(link.target()).normalize():entry(root,link.target());
                if(!resolved.startsWith(root.normalize()))throw new IOException("Runtime link escapes installation");
                Files.createDirectories(link.path().getParent());
                if(link.symbolic())Files.createSymbolicLink(link.path(),Path.of(link.target()));else Files.createLink(link.path(),resolved);
            }
            for(var link:links)if(!link.path().toRealPath().startsWith(root.toRealPath()))throw new IOException("Runtime link escapes installation");
        }
    }
    private static void deleteTree(Path root)throws IOException{
        if(Files.exists(root))try(var files=Files.walk(root)){for(Path file:files.sorted(Comparator.reverseOrder()).toList())Files.delete(file);}
    }
}
