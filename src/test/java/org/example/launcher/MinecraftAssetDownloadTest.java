package org.example.launcher;

import com.google.gson.JsonObject;
import okhttp3.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class MinecraftAssetDownloadTest {
    @TempDir Path directory;

    @Test void assetsDownloadConcurrentlyRetryCorruptionAndReuseVerifiedCache() throws Exception {
        byte[] first = "first asset".getBytes(), second = "second asset".getBytes();
        String a = hash(first), b = hash(second);
        var layout = new FileLayout(directory);
        var version = index(layout, Map.of(a,first,b,second));
        var attempts = new ConcurrentHashMap<String,AtomicInteger>();
        var active = new CountDownLatch(2);
        var messages = new CopyOnWriteArrayList<String>();
        var http = new OkHttpClient.Builder().addInterceptor(chain -> {
            String asset = chain.request().url().pathSegments().getLast();
            int attempt = attempts.computeIfAbsent(asset, k -> new AtomicInteger()).incrementAndGet();
            active.countDown();
            try { if (!active.await(5,TimeUnit.SECONDS)) throw new IOException("Downloads ran serially"); }
            catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new IOException(ex); }
            byte[] payload = asset.equals(a) ? (attempt == 1 ? "bad".getBytes() : first) : second;
            return response(chain.request(),200,payload);
        }).build();
        var launcher = new MinecraftLauncher(messages::add,AppBuildInfo.load(),http);
        download(launcher,layout,version);
        assertArrayEquals(first,Files.readAllBytes(layout.assetObject(a)));
        assertArrayEquals(second,Files.readAllBytes(layout.assetObject(b)));
        assertEquals(2,attempts.get(a).get());
        assertEquals(1,attempts.get(b).get());
        assertTrue(messages.contains("Downloading Minecraft assets (2 of 2)"));
        download(launcher,layout,version);
        assertEquals(2,attempts.get(a).get());
        assertEquals(1,attempts.get(b).get());
        assertEquals("Minecraft assets ready",messages.getLast());
        try (var files = Files.walk(directory)) { assertFalse(files.anyMatch(p -> p.toString().endsWith(".part"))); }
    }

    @Test void failedAssetStopsAfterThreeAttemptsAndKeepsCompletedCache() throws Exception {
        byte[] good = "cached".getBytes(), bad = "missing".getBytes();
        String a = hash(good), b = hash(bad);
        var layout = new FileLayout(directory);
        var version = index(layout,Map.of(a,good,b,bad));
        Files.createDirectories(layout.assetObject(a).getParent());
        Files.write(layout.assetObject(a),good);
        var attempts = new AtomicInteger();
        var http = new OkHttpClient.Builder().addInterceptor(chain -> {
            attempts.incrementAndGet();
            return response(chain.request(),503,new byte[0]);
        }).build();
        var launcher = new MinecraftLauncher(message -> {},AppBuildInfo.load(),http);
        var error = assertThrows(IOException.class, () -> download(launcher,layout,version));
        assertTrue(error.getMessage().contains("Retry to continue"));
        assertEquals(3,attempts.get());
        assertArrayEquals(good,Files.readAllBytes(layout.assetObject(a)));
        assertFalse(Files.exists(layout.assetObject(b)));
        assertFalse(Files.exists(layout.assetObject(b).resolveSibling(b+".part")));
    }

    @Test void stalledResponseTimesOutRetriesAndRemovesPartialFile() throws Exception {
        var server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1",0),0);
        var handlers = Executors.newCachedThreadPool(task -> {
            var thread = new Thread(task,"stalled-asset-test"); thread.setDaemon(true); return thread;
        });
        var release = new CountDownLatch(1);
        var attempts = new AtomicInteger();
        server.setExecutor(handlers);
        server.createContext("/", exchange -> {
            attempts.incrementAndGet();
            try (exchange) {
                exchange.sendResponseHeaders(200,100);
                exchange.getResponseBody().write(1); exchange.getResponseBody().flush();
                try { release.await(5,TimeUnit.SECONDS); }
                catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
            }
        });
        server.start();
        try {
            byte[] payload = new byte[100]; String hash = hash(payload);
            var layout = new FileLayout(directory);
            var version = index(layout,Map.of(hash,payload));
            var http = new OkHttpClient.Builder().readTimeout(150,TimeUnit.MILLISECONDS)
                    .callTimeout(1,TimeUnit.SECONDS).addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                            .url("http://127.0.0.1:"+server.getAddress().getPort()+"/").build())).build();
            var launcher = new MinecraftLauncher(message -> {},AppBuildInfo.load(),http);
            assertTimeoutPreemptively(java.time.Duration.ofSeconds(5), () ->
                    assertThrows(IOException.class, () -> download(launcher,layout,version)));
            assertEquals(3,attempts.get());
            assertFalse(Files.exists(layout.assetObject(hash)));
            assertFalse(Files.exists(layout.assetObject(hash).resolveSibling(hash+".part")));
        } finally { release.countDown(); server.stop(0); handlers.shutdownNow(); }
    }

    private static String hash(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes));
    }
    private static JsonObject index(FileLayout layout, Map<String,byte[]> assets) throws Exception {
        var objects = new JsonObject();
        assets.forEach((hash,bytes) -> {
            var file = new JsonObject(); file.addProperty("hash",hash); file.addProperty("size",bytes.length);
            objects.add(hash,file);
        });
        var index = new JsonObject(); index.add("objects",objects);
        Files.createDirectories(layout.assetIndex("test").getParent());
        Files.writeString(layout.assetIndex("test"),index.toString());
        var info = new JsonObject(); info.addProperty("id","test");
        var version = new JsonObject(); version.add("assetIndex",info); return version;
    }
    private static Response response(Request request,int code,byte[] bytes) {
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code).message("test")
                .body(ResponseBody.create(bytes,MediaType.parse("application/octet-stream"))).build();
    }
    private static void download(MinecraftLauncher launcher,FileLayout layout,JsonObject version) throws Exception {
        var method = MinecraftLauncher.class.getDeclaredMethod("downloadAssets",FileLayout.class,JsonObject.class);
        method.setAccessible(true);
        try { method.invoke(launcher,layout,version); }
        catch (InvocationTargetException error) { throw (Exception)error.getCause(); }
    }
}
