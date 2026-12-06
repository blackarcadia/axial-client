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
    // TLS/provider initialization can be expensive; only initialize on a fetch worker.
    private static final class Network {
        private static final OkHttpClient HTTP = new OkHttpClient.Builder()
                .connectTimeout(Duration.ofSeconds(5)).readTimeout(Duration.ofSeconds(10))
                .callTimeout(Duration.ofSeconds(15)).followRedirects(false).followSslRedirects(false).build();
    }
    private final Path cache = ClientPaths.appRoot().resolve("promotion-cache");
    private volatile boolean closed;
    private final ScheduledExecutorService styleWorker = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "axial-launcher-style"); t.setDaemon(true); return t;
    });

    void start(Consumer<java.util.List<Loaded>> update, Consumer<Boolean> styleUpdate) {
        start(update);
        styleWorker.scheduleWithFixedDelay(() -> {
            try {
                boolean enabled = parseChristmas(new String(fetch(ENDPOINT.resolve("style.json"), 1024), StandardCharsets.UTF_8));
                if (!closed) styleUpdate.accept(enabled);
            } catch (Exception ignored) { /* Normal by default; retain the last valid setting during this session. */ }
        }, 0, 60, TimeUnit.SECONDS);
    }

    static boolean parseChristmas(String json) {
        var value = JsonParser.parseString(json).getAsJsonObject().get("christmas");
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean())
            throw new IllegalArgumentException("Christmas style must be a boolean");
        return value.getAsBoolean();
    }

    void start(Consumer<java.util.List<Loaded>> update) {
        worker.execute(() -> {
            try {
                Path snapshot = cache.resolve("snapshot.json");
                if (Files.size(snapshot) > 60L * 1024 * 1024) return;
                JsonObject saved = JsonParser.parseString(Files.readString(snapshot)).getAsJsonObject();
                var content = parseSlides(saved.get("configuration").toString(), ENDPOINT);
                var loaded = new java.util.ArrayList<Loaded>();
                for (int i = 0; i < content.size(); i++) {
                    String encoded = saved.has("images") ? saved.getAsJsonArray("images").get(i).getAsString()
                            : saved.get("image").getAsString();
                    byte[] bytes = java.util.Base64.getDecoder().decode(encoded);
                    loaded.add(new Loaded(content.get(i), bytes.length == 0 ? null : decode(bytes)));
                }
                if (!closed) update.accept(java.util.List.copyOf(loaded));
            } catch (Exception ignored) { /* Bundled promotion stays visible. */ }
        });
        worker.scheduleWithFixedDelay(() -> {
            try {
                String json = new String(fetch(ENDPOINT, 65_536), StandardCharsets.UTF_8);
                var content = parseSlides(json, ENDPOINT);
                var loaded = new java.util.ArrayList<Loaded>();
                var images = new com.google.gson.JsonArray();
                for (Content slide : content) {
                    byte[] bytes = slide.banner() == null ? null : fetch(slide.banner(), 8 * 1024 * 1024);
                    loaded.add(new Loaded(slide, bytes == null ? null : decode(bytes)));
                    images.add(bytes == null ? "" : java.util.Base64.getEncoder().encodeToString(bytes));
                }
                if (!closed) update.accept(java.util.List.copyOf(loaded));
                Files.createDirectories(cache);
                JsonObject snapshot = new JsonObject();
                snapshot.add("configuration", JsonParser.parseString(json));
                snapshot.add("images", images);
                write(cache.resolve("snapshot.json"), snapshot.toString().getBytes(StandardCharsets.UTF_8));
            } catch (Exception ignored) { /* Keep the last working slides; never interrupt Play. */ }
        }, 0, 5, TimeUnit.MINUTES);
    }

    static java.util.List<Content> parseSlides(String json, URI base) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        if (!root.has("slides")) return java.util.List.of(parse(json, base));
        var slides = root.getAsJsonArray("slides");
        if (slides.size() < 1 || slides.size() > 5) throw new IllegalArgumentException("Use one to five slides");
        var result = new java.util.ArrayList<Content>();
        for (var entry : slides) {
            JsonObject slide = entry.getAsJsonObject();
            if (slide.has("enabled")) {
                if (!slide.get("enabled").isJsonPrimitive() || !slide.getAsJsonPrimitive("enabled").isBoolean())
                    throw new IllegalArgumentException("Invalid slide state");
                if (!slide.get("enabled").getAsBoolean()) continue;
            }
            result.add(parse(slide.toString(), base));
        }
        if (result.isEmpty()) throw new IllegalArgumentException("Enable at least one slide");
        return java.util.List.copyOf(result);
    }

    private byte[] fetch(URI uri, int limit) throws IOException, InterruptedException {
        var request = new Request.Builder().url(uri.toString()).header("Cache-Control", "no-cache").build();
        try (var response = Network.HTTP.newCall(request).execute()) {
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
                var parameters = reader.getDefaultReadParam();
                int sample = Math.max(1, Math.max((w + 2559) / 2560, (h + 1279) / 1280));
                parameters.setSourceSubsampling(sample, sample, 0, 0);
                return reader.read(0, parameters);
            } finally { reader.dispose(); }
        }
    }

    private static void write(Path destination, byte[] bytes) throws IOException {
        Path temporary = destination.resolveSibling(destination.getFileName() + ".tmp");
        Files.write(temporary, bytes);
        Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    @Override public void close() { closed = true; worker.shutdownNow(); styleWorker.shutdownNow(); }
}
