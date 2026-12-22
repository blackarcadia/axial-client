package com.axial.cosmetics.client;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class VisualSettingsMenuTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void missingLegacyTilesStillExposeBothSettings() {
        var entries = new ArrayList<ModMenuEntry>();
        ModMenuCatalog.addVisualSettingsEntriesIfMissing(entries, null);
        assertEquals(2, entries.size());
        var items = entries.stream().filter(e -> e.title().equals("Item Scaler")).findFirst().orElseThrow();
        assertTrue(items.matches(ModMenuEntry.Category.VISUALS, "item scaler", false));
        assertEquals("scale", items.icon()); assertNotNull(items.configure());
        assertNull(items.enabled()); assertNull(items.toggle());
        var titles = entries.stream().filter(e -> e.title().equals("Title Overlay")).findFirst().orElseThrow();
        assertTrue(titles.matches(ModMenuEntry.Category.VISUALS, "title overlay", false));
        assertEquals("title_overlay", titles.icon());
        assertNotNull(titles.enabled()); assertNotNull(titles.toggle()); assertNotNull(titles.configure());
    }
    @Test void existingEntriesAreRetainedAndRepeatedReadsDoNotDuplicateThem() {
        for (String title : new String[]{"ITEM SCALER", "Title Overlay"}) {
            var original = new ModMenuEntry(title, "Existing settings", ModMenuEntry.Category.VISUALS, "scale", null, null, () -> {});
            var entries = new ArrayList<ModMenuEntry>(); entries.add(original);
            ModMenuCatalog.addVisualSettingsEntriesIfMissing(entries, null);
            ModMenuCatalog.addVisualSettingsEntriesIfMissing(entries, null);
            assertEquals(2, entries.size()); assertSame(original, entries.getFirst());
        }
    }
    @Test void nativeSettingsModelsContainTheExistingControls() throws Exception {
        var itemFactory = ModFeatureSettings.class.getDeclaredMethod("items"); itemFactory.setAccessible(true);
        var items = (FeatureSettingsScreen.Model)itemFactory.invoke(null);
        assertEquals("ITEM SCALER", items.title()); assertNotNull(items.reset());
        assertEquals(java.util.List.of("MAIN HAND", "OFF HAND"), items.settings().stream()
                .filter(s -> s instanceof FeatureSettingsScreen.Range).map(FeatureSettingsScreen.Setting::label).toList());
        var titleFactory = ModFeatureSettings.class.getDeclaredMethod("titles"); titleFactory.setAccessible(true);
        var titles = (FeatureSettingsScreen.Model)titleFactory.invoke(null);
        assertNotNull(titles.enabled()); assertNotNull(titles.toggle()); assertNotNull(titles.reset());
        assertTrue(titles.settings().stream().anyMatch(s -> s instanceof FeatureSettingsScreen.Toggle && s.label().equals("CENTERED")));
        assertTrue(titles.settings().stream().anyMatch(s -> s instanceof FeatureSettingsScreen.Range && s.label().equals("SCALE")));
    }
}
