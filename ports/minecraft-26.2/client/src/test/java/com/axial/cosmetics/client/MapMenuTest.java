package com.axial.cosmetics.client;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class MapMenuTest {
    @BeforeAll static void bootstrap(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void missingLegacyAnchorsStillExposeBothMapFeaturesAndRemoveTheOldSettingsTile() {
        var entries=new ArrayList<ModMenuEntry>();
        entries.add(new ModMenuEntry("Waypoint Settings","Legacy meteor controls",ModMenuEntry.Category.WORLD,"globe",null,null,()->{}));
        ModMenuCatalog.addMapEntriesIfMissing(entries,null);
        assertEquals(2,entries.size());
        var minimap=entries.stream().filter(e->e.title().equals("Minimap")).findFirst().orElseThrow();
        assertTrue(minimap.matches(ModMenuEntry.Category.ALL,"minimap",false));
        assertEquals("map",minimap.icon());
        assertNotNull(minimap.enabled());assertNotNull(minimap.toggle());assertNotNull(minimap.configure());
        var waypoints=entries.stream().filter(e->e.title().equals("Waypoints")).findFirst().orElseThrow();
        assertTrue(waypoints.matches(ModMenuEntry.Category.WORLD,"waypoints",false));
        assertEquals("waypoints",waypoints.icon());assertNotNull(waypoints.configure());
    }
    @Test void existingInjectedEntriesRemainAndRepeatedReadsNeverDuplicateThem() {
        var minimap=new ModMenuEntry("MINIMAP","Existing map",ModMenuEntry.Category.WORLD,"map",()->false,()->{},()->{});
        var waypoints=new ModMenuEntry("Waypoints","Existing library",ModMenuEntry.Category.WORLD,"waypoints",null,null,()->{});
        var entries=new ArrayList<ModMenuEntry>();entries.add(minimap);entries.add(waypoints);
        ModMenuCatalog.addMapEntriesIfMissing(entries,null);
        ModMenuCatalog.addMapEntriesIfMissing(entries,null);
        assertEquals(2,entries.size());assertSame(minimap,entries.get(0));assertSame(waypoints,entries.get(1));
    }
}
