package org.example.launcher;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Remote content only: fetching and image decoding never run on the UI thread. */
final class LauncherPromotion implements AutoCloseable {
    static final URI ENDPOINT = URI.create("https://api.axialclient.com/launcher/promotion.json");
    record Content(String eyebrow, String title, String description, String button, URI link, URI banner) {}
    record Loaded(Content content, BufferedImage image) {}
    static final Content DEFAULT = new Content("AXIAL COSMETICS", "Make your mark.",
            "Stand out with pets, headwear, backpacks & nametags.", "Explore cosmetics ↗",
            URI.create("https://axialclient.com/store/"), null);
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "axial-launcher-promotion"); t.setDaemon(true); return t;
    });
    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(Duration.ofSeconds(5)).readTimeout(Duration.ofSeconds(10))
            .callTimeout(Duration.ofSeconds(15)).followRedirects(false).followSslRedirects(false).build();
    private final Path cache = ClientPaths.appRoot().resolve("promotion-cache");
    private volatile boolean closed;

    void start(Consumer<Loaded> update) {
        worker.execute(() -> {
            try {
                Path snapshot = cache.resolve("snapshot.json");
                if (Files.size(snapshot) > 12 * 1024 * 1024) return;
                JsonObject saved = JsonParser.parseString(Files.readString(snapshot)).getAsJsonObject();
                Content content = parse(saved.get("configuration").toString(), ENDPOINT);
                byte[] bytes = java.util.Base64.getDecoder().decode(saved.get("image").getAsString());
                deliver(update, new Loaded(content, content.banner() == null ? null : decode(bytes)));
            } catch (Exception ignored) { /* Bundled promotion stays visible. */ }
        });
        worker.scheduleWithFixedDelay(() -> {
            try {
                String json = new String(fetch(ENDPOINT, 16_384), StandardCharsets.UTF_8);
                Content content = parse(json, ENDPOINT);
                byte[] bytes = content.banner() == null ? null : fetch(content.banner(), 8 * 1024 * 1024);
                BufferedImage image = bytes == null ? null : decode(bytes);
                deliver(update, new Loaded(content, image));
                // Publish the cache only after both the configuration and image validate.
                Files.createDirectories(cache);
                JsonObject snapshot = new JsonObject();
                snapshot.add("configuration", JsonParser.parseString(json));
                snapshot.addProperty("image", bytes == null ? "" : java.util.Base64.getEncoder().encodeToString(bytes));
                write(cache.resolve("snapshot.json"), snapshot.toString().getBytes(StandardCharsets.UTF_8));
            } catch (Exception ignored) { /* Keep the last working promotion; never interrupt Play. */ }
        }, 0, 5, TimeUnit.MINUTES);
    }

    private void deliver(Consumer<Loaded> update, Loaded loaded) {
        if (!closed) update.accept(loaded);
    }

    private byte[] fetch(URI uri, int limit) throws IOException, InterruptedException {
        var request = new Request.Builder().url(uri.toString()).header("Cache-Control", "no-cache").build();
        try (var response = http.newCall(request).execute()) {
            if (response.code() != 200 || response.body() == null) throw new IOException("Promotion unavailable");
            byte[] bytes = response.body().byteStream().readNBytes(limit + 1);
            if (bytes.length > limit) throw new IOException("Promotion exceeds size limit");
            return bytes;
        }
    }

    static Content parse(String json, URI base) {
        JsonObject object = JsonParser.parseString(json).getAsJsonObject();
        URI link = https(base.resolve(text(object, "link", DEFAULT.link().toString(), 2048)));
        String banner = text(object, "banner", "", 2048);
        return new Content(text(object, "eyebrow", DEFAULT.eyebrow(), 40),
                text(object, "title", DEFAULT.title(), 80),
                text(object, "description", DEFAULT.description(), 180),
                text(object, "button", DEFAULT.button(), 32), link,
                banner.isBlank() ? null : https(base.resolve(banner)));
    }

    private static String text(JsonObject object, String key, String fallback, int max) {
        if (!object.has(key)) return fallback;
        if (!object.get(key).isJsonPrimitive() || !object.get(key).getAsJsonPrimitive().isString())
            throw new IllegalArgumentException("Invalid promotion text");
        String value = object.get(key).getAsString().strip();
        if (value.length() > max || (!key.equals("banner") && value.isBlank()))
            throw new IllegalArgumentException("Invalid promotion text length");
        return value;
    }

    private static URI https(URI uri) {
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null)
            throw new IllegalArgumentException("Promotion URLs must use HTTPS");
        return uri;
    }

    static BufferedImage decode(byte[] bytes) throws IOException {
        try (var stream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IOException("Invalid promotion image");
            var reader = readers.next();
            try {
                reader.setInput(stream);
                int w = reader.getWidth(0), h = reader.getHeight(0);
                if (w < 1 || h < 1 || w > 4096 || h > 2048 || (long) w * h > 8_388_608)
                    throw new IOException("Promotion image dimensions exceed limit");
                return reader.read(0);
            } finally { reader.dispose(); }
        }
    }

    private static void write(Path destination, byte[] bytes) throws IOException {
        Path temporary = destination.resolveSibling(destination.getFileName() + ".tmp");
        Files.write(temporary, bytes);
        Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    @Override public void close() { closed = true; worker.shutdownNow(); }
}
