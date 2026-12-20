package com.axial.cosmetics.client;

import io.github.kosmx.emotes.server.serializer.type.impl.BinaryFormat;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class BundledEmoteCompatibilityTest {
    @Test void everyBundledEmoteRetainsItsCatalogUuid() throws Exception {
        var ids=new HashSet<java.util.UUID>();
        for(var emote:WardrobeEmote.values()) {
            String name=emote.file+".emotecraft";
            try(var input=getClass().getResourceAsStream("/emotes/"+name)) {
                assertNotNull(input,name);
                var animations=new BinaryFormat().read(input,name);
                assertEquals(1,animations.size(),name);
                var animation=animations.values().iterator().next();
                assertEquals(emote.animation,animation.uuid(),name);
                assertTrue(ids.add(animation.uuid()),"Duplicate animation UUID: "+name);
                assertTrue(Float.isFinite(animation.length())&&animation.length()>0,name);
            }
        }
        assertEquals(19,ids.size());
    }
}
