package com.axial.cosmetics.client;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class CrosshairMenuTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void missingLegacyTileStillGetsASearchableConfigurableCrosshairEntry() {
        var entries = new ArrayList<ModMenuEntry>();
        ModMenuCatalog.addCrosshairEntryIfMissing(entries,null);
        assertEquals(1,entries.size());
        var entry = entries.getFirst();
        assertEquals("Crosshair",entry.title());
        assertTrue(entry.matches(ModMenuEntry.Category.ALL,"crosshair",false));
        assertNotNull(entry.enabled());
        assertNotNull(entry.toggle());
        assertNotNull(entry.configure());
    }

    @Test void existingInjectedEntryIsRetainedWithoutAddingADuplicate() {
        var original = new ModMenuEntry("Crosshair","Existing editor",ModMenuEntry.Category.VISUALS,"crosshair",
                () -> false,() -> {},() -> {});
        var entries = new ArrayList<ModMenuEntry>(); entries.add(original);
        ModMenuCatalog.addCrosshairEntryIfMissing(entries,null);
        ModMenuCatalog.addCrosshairEntryIfMissing(entries,null);
        assertEquals(1,entries.size());
        assertSame(original,entries.getFirst());
    }
}
