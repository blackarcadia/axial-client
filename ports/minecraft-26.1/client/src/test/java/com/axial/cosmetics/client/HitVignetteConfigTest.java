package com.axial.cosmetics.client;

import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class HitVignetteConfigTest {
    @TempDir Path directory;
    @AfterEach void restoreDefaults() { HitVignetteConfig.load(directory.resolve("missing.json")); }
    @Test void defaultIsDisabledRedAndPulsing() {
        var settings = HitVignetteConfig.parse("{}");
        assertFalse(settings.enabled()); assertTrue(settings.pulse()); assertEquals(0xFFFF0000, settings.color());
    }
    @Test void customColorAndStaticSelectionSurviveReload() throws Exception {
        Path input = directory.resolve("settings.json");
        Files.writeString(input, "{\"enabled\":true,\"color\":-16711936,\"pulse\":false}");
        HitVignetteConfig.load(input);
        Path output = directory.resolve("nested/saved.json"); HitVignetteConfig.save(output);
        HitVignetteConfig.load(directory.resolve("missing.json")); assertFalse(HitVignetteConfig.enabled());
        HitVignetteConfig.load(output);
        assertTrue(HitVignetteConfig.enabled()); assertFalse(HitVignetteConfig.pulse());
        assertEquals(0xFF00FF00, HitVignetteConfig.color());
    }
    @Test void invalidFilesFallBackSafely() throws Exception {
        Path file = directory.resolve("broken.json"); Files.writeString(file, "invalid");
        HitVignetteConfig.load(file);
        assertFalse(HitVignetteConfig.enabled()); assertTrue(HitVignetteConfig.pulse());
        assertEquals(0xFFFF0000, HitVignetteConfig.color());
    }
    @Test void colorIsOpaqueAndRetainsChromaSupport() {
        assertEquals(0xFF123456, new HitVignetteConfig.Settings(true, 0x00123456, false).color());
        int chroma = ChromaColor.withChroma(0xFF123456, true);
        assertEquals(chroma, new HitVignetteConfig.Settings(true, chroma, true).color());
    }
}
