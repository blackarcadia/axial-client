package com.axial.cosmetics.client;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

/** Persisted opt-in low-health overlay settings. */
public final class HitVignetteConfig {
    static final int DEFAULT_COLOR = 0xFFFF0000;
    record Settings(boolean enabled, int color, boolean pulse) {
        Settings { color = ChromaColor.opaque(color); }
    }
    private static volatile Settings settings = defaults();
    private HitVignetteConfig() {}
    private static Settings defaults() { return new Settings(false, DEFAULT_COLOR, true); }
    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("axial-cosmetics-hit-vignette.json");
    }
    public static boolean enabled() { return settings.enabled(); }
    public static int color() { return settings.color(); }
    public static boolean pulse() { return settings.pulse(); }
    public static void toggle() { setEnabled(!enabled()); }
    public static void setEnabled(boolean value) {
        settings = new Settings(value, color(), pulse());
        if (!value) HitVignette.clear();
        save();
    }
    public static void setColor(int value) { settings = new Settings(enabled(), value, pulse()); save(); }
    public static void setPulse(boolean value) { settings = new Settings(enabled(), color(), value); save(); }
    public static void reset() { settings = defaults(); HitVignette.clear(); save(); }
    public static void load() { load(path()); }
    static void load(Path path) {
        try { settings = Files.exists(path) ? parse(Files.readString(path)) : defaults(); }
        catch (IOException | RuntimeException ex) { settings = defaults(); }
    }
    static Settings parse(String json) {
        var value = JsonParser.parseString(json).getAsJsonObject();
        return new Settings(value.has("enabled") && value.get("enabled").getAsBoolean(),
                value.has("color") ? value.get("color").getAsInt() : DEFAULT_COLOR,
                !value.has("pulse") || value.get("pulse").getAsBoolean());
    }
    private static void save() {
        try { save(path()); }
        catch (IOException ex) { throw new UncheckedIOException("Could not save hit vignette settings", ex); }
    }
    static void save(Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "hit-vignette-", ".tmp");
        try {
            Files.writeString(temp, new GsonBuilder().setPrettyPrinting().create().toJson(settings));
            try { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temp); }
    }
}
