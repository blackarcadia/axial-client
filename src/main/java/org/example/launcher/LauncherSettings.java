package org.example.launcher;

import com.google.gson.*;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

/** Player-owned settings, independent of account credentials and remote promotion feeds. */
final class LauncherSettings {
    static final List<String> SOUNDS = List.of("menu_music", "ui.menu_button_press", "advent.music", "advent.opening", "advent.reveal", "advent.select");
    static final List<String> SOUND_NAMES = List.of("Menu music", "Menu clicks", "Advent music", "Advent opening", "Advent reveal", "Advent selection");
    record Value(int initialMb, int maximumMb, int width, int height, Map<String,Integer> sounds) {
        Value { sounds = Map.copyOf(sounds); }
    }
    private final Path path;
    LauncherSettings(Path path) { this.path = path; }
    static LauncherSettings player() { return new LauncherSettings(ClientPaths.appRoot().resolve("launcher-settings.json")); }
    static int memoryLimitMb() {
        long bytes = 8L * 1024 * 1024 * 1024;
        // Older installed launchers can update their JAR without replacing their
        // trimmed Java runtime. jdk.management is optional in those runtimes.
        try {
            var bean = java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            Class<?> type = Class.forName("com.sun.management.OperatingSystemMXBean");
            if (type.isInstance(bean)) {
                long detected = ((Number) type.getMethod("getTotalMemorySize").invoke(bean)).longValue();
                if (detected > 0) bytes = detected;
            }
        } catch (ReflectiveOperationException | LinkageError | SecurityException ignored) {
            // Keep the conservative default when physical memory is unavailable.
        }
        return (int) Math.max(2048, Math.min(32768, (bytes / 1024 / 1024 - 2048) / 256 * 256));
    }
    static Value defaults() { return normalize(new Value(1024,4096,1280,720,Map.of())); }
    static Value normalize(Value value) {
        int max = Math.clamp(value.maximumMb(),2048,memoryLimitMb());
        int initial = Math.clamp(value.initialMb(),512,max);
        var sounds = new LinkedHashMap<String,Integer>();
        for (String key : SOUNDS) sounds.put(key,Math.clamp(value.sounds().getOrDefault(key,100),0,100));
        return new Value(initial,max,Math.clamp(value.width(),640,7680),Math.clamp(value.height(),480,4320),sounds);
    }
    Value load() {
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            var sounds = new LinkedHashMap<String,Integer>();
            if (root.has("sounds")) for (String key : SOUNDS)
                if (root.getAsJsonObject("sounds").has(key)) sounds.put(key,root.getAsJsonObject("sounds").get(key).getAsInt());
            return normalize(new Value(number(root,"initialMb",1024),number(root,"maximumMb",4096),number(root,"width",1280),number(root,"height",720),sounds));
        } catch (Exception ignored) { return defaults(); }
    }
    private static int number(JsonObject root,String name,int fallback) { return root.has(name)?root.get(name).getAsInt():fallback; }
    void save(Value value) throws IOException {
        value = normalize(value);
        var root = new JsonObject();
        root.addProperty("initialMb",value.initialMb()); root.addProperty("maximumMb",value.maximumMb());
        root.addProperty("width",value.width()); root.addProperty("height",value.height());
        var sounds = new JsonObject(); value.sounds().forEach(sounds::addProperty); root.add("sounds",sounds);
        Files.createDirectories(path.getParent());
        Path temporary = Files.createTempFile(path.getParent(),".launcher-settings-",".tmp");
        try {
            Files.writeString(temporary,new GsonBuilder().setPrettyPrinting().create().toJson(root));
            try { Files.move(temporary,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException ignored) { Files.move(temporary,path,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
    }
    static List<String> jvmArguments(Value settings) {
        Value value = normalize(settings);
        var result = new ArrayList<String>();
        result.add("-Xms"+value.initialMb()+"M"); result.add("-Xmx"+value.maximumMb()+"M");
        for (String key : SOUNDS) result.add("-Daxial.sound."+key+"="+(value.sounds().get(key)/100f));
        return result;
    }
    static List<String> resolutionArguments(List<String> original,Value settings) {
        var result = new ArrayList<String>();
        for (int i=0;i<original.size();i++) {
            String token=original.get(i);
            if (token.equals("--width")||token.equals("--height")) { if (i+1<original.size()) i++; continue; }
            if (token.startsWith("--width=")||token.startsWith("--height=")) continue;
            result.add(token);
        }
        Value value = normalize(settings);
        result.addAll(List.of("--width",Integer.toString(value.width()),"--height",Integer.toString(value.height())));
        return result;
    }
}
