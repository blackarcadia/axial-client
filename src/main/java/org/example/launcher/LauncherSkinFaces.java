package org.example.launcher;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Small, cached avatars; all disk, network and image decoding work stays off Swing. */
final class LauncherSkinFaces implements AutoCloseable {
    @FunctionalInterface interface Fetcher { BufferedImage fetch(String uuid) throws IOException; }
    private record Face(BufferedImage image,long savedAt) {}
    private static final long MAX_AGE=Duration.ofHours(6).toMillis();
    private static final class Player {
        static final LauncherSkinFaces FACES=new LauncherSkinFaces(ClientPaths.appRoot().resolve("account-faces"),LauncherSkinFaces::download);
    }
    private static final class Network {
        static final OkHttpClient HTTP=new OkHttpClient.Builder().connectTimeout(Duration.ofSeconds(3))
                .readTimeout(Duration.ofSeconds(5)).callTimeout(Duration.ofSeconds(8))
                .followRedirects(false).followSslRedirects(false).build();
    }
    private final Path cache;
    private final Fetcher fetcher;
    private final ConcurrentMap<String,Face> memory=new ConcurrentHashMap<>();
    private final ExecutorService worker=Executors.newFixedThreadPool(2,r->{
        Thread thread=new Thread(r,"axial-account-face");thread.setDaemon(true);return thread;
    });

    LauncherSkinFaces(Path cache,Fetcher fetcher){this.cache=cache;this.fetcher=fetcher;}
    static void loadPlayer(String uuid,Consumer<BufferedImage> receive){Player.FACES.load(uuid,receive);}

    void load(String id,Consumer<BufferedImage> receive){
        String uuid=UUID.fromString(id).toString();
        worker.execute(()->{
            Face face=memory.get(uuid);
            Path file=cache.resolve(uuid+".png");
            if(face==null)try{
                if(Files.size(file)<=131072){
                    face=new Face(decode(Files.readAllBytes(file)),Files.getLastModifiedTime(file).toMillis());
                    memory.put(uuid,face);
                }
            }catch(IOException | RuntimeException ignored){/* Fetch a missing or damaged cache entry. */}
            if(face!=null){
                receive.accept(face.image());
                if(System.currentTimeMillis()-face.savedAt()<MAX_AGE)return;
            }
            try {
                BufferedImage image=fetcher.fetch(uuid);
                if(image==null) return;
                memory.put(uuid,new Face(image,System.currentTimeMillis()));
                try{save(file,image);}catch(IOException ignored){/* Session cache still works if disk is unavailable. */}
                receive.accept(image);
            }catch(IOException | RuntimeException ignored){/* Keep the cached face or initial while offline. */}
        });
    }
    private void save(Path file,BufferedImage image)throws IOException {
        Files.createDirectories(cache);
        Path temporary=Files.createTempFile(cache,".face-",".png");
        try{
            ImageIO.write(image,"png",temporary.toFile());
            try{Files.move(temporary,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ignored){Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temporary);}
    }
    private static BufferedImage download(String uuid)throws IOException {
        // Same avatar service as the launcher's existing account UI; no account tokens are sent.
        var request=new Request.Builder().url("https://mc-heads.net/avatar/"+uuid+"/64").build();
        try(var response=Network.HTTP.newCall(request).execute()){
            if(response.code()!=200||response.body()==null)throw new IOException("Face unavailable");
            byte[] bytes=response.body().byteStream().readNBytes(131073);
            if(bytes.length>131072)throw new IOException("Face exceeds size limit");
            return decode(bytes);
        }
    }
    static BufferedImage decode(byte[] bytes)throws IOException {
        try(var stream=ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))){
            var readers=ImageIO.getImageReaders(stream);
            if(!readers.hasNext())throw new IOException("Invalid face image");
            var reader=readers.next();
            try{
                reader.setInput(stream);
                int width=reader.getWidth(0),height=reader.getHeight(0);
                if(width<1||width>256||height!=width)throw new IOException("Invalid face dimensions");
                return reader.read(0);
            }finally{reader.dispose();}
        }
    }
    @Override public void close(){worker.shutdownNow();}
}
