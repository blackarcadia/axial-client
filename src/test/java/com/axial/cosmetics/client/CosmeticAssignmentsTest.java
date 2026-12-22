package com.axial.cosmetics.client;

import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticAssignmentsTest {
    @Test void acceptsNewGrantsEmptyRevocationsAndUnknownFutureCosmeticIds() throws Exception {
        UUID recipient=UUID.fromString("12345678-1234-4234-8234-123456789012");
        var snapshot=CosmeticAssignments.parse("{\"version\":1,\"players\":{\""+recipient+"\":[\"staff\",\"future_cape\"]}}");
        assertEquals(java.util.Set.of("staff"),snapshot.get(recipient));
        assertEquals(java.util.Set.of(),CosmeticAssignments.parse("{\"version\":1,\"players\":{\""+recipient+"\":[]}}").get(recipient));
        assertTrue(CosmeticAssignments.parse("{\"version\":1,\"players\":{}}").isEmpty());
        assertEquals(java.util.Set.of("halloween_hexwind"),CosmeticAssignments.parse("{\"version\":1,\"players\":{\""+recipient+"\":[\"halloween_hexwind\"]}}").get(recipient));
        assertThrows(UnsupportedOperationException.class,()->snapshot.clear());
        assertThrows(UnsupportedOperationException.class,()->snapshot.get(recipient).clear());
    }
    @Test void completeCatalogueGrantsDoNotDiscardBunnyHandsOrOtherPlayers() throws Exception {
        UUID recipient=UUID.fromString("12345678-1234-4234-8234-123456789012");
        UUID other=UUID.fromString("12345678-1234-4234-8234-123456789013");
        var ids=new java.util.LinkedHashSet<String>();
        for(var item:WardrobeCape.values())ids.add(item.id);
        for(var item:WardrobeAura.values())ids.add(item.id);
        for(var item:WardrobeAccessory.values())ids.add(item.id);
        for(var item:WardrobeEmote.values())ids.add(item.id);
        assertTrue(ids.size()>64,"The current catalogue exceeds the obsolete per-player limit");
        var root=new com.google.gson.JsonObject();root.addProperty("version",1);
        var players=new com.google.gson.JsonObject();var owned=new com.google.gson.JsonArray();ids.forEach(owned::add);
        players.add(recipient.toString(),owned);var second=new com.google.gson.JsonArray();second.add("staff");players.add(other.toString(),second);root.add("players",players);
        var result=CosmeticAssignments.parse(root.toString());
        assertEquals(ids,result.get(recipient));
        assertTrue(result.get(recipient).contains("bunny_hands"));
        assertEquals(java.util.Set.of("staff"),result.get(other));
    }
    @Test void growingCatalogueRetainsBoundedGrantValidation() throws Exception {
        var ids=new com.google.gson.JsonArray();ids.add("bunny_hands");
        for(int i=1;i<CosmeticAssignments.MAX_IDS_PER_PLAYER;i++)ids.add("future_cosmetic_"+i);
        var players=new com.google.gson.JsonObject();String uuid="12345678-1234-4234-8234-123456789012";
        players.add(uuid,ids);var root=new com.google.gson.JsonObject();root.addProperty("version",1);root.add("players",players);
        assertEquals(java.util.Set.of("bunny_hands"),CosmeticAssignments.parse(root.toString()).get(UUID.fromString(uuid)));
        ids.add("over_limit");assertThrows(IOException.class,()->CosmeticAssignments.parse(root.toString()));
    }
    @Test void malformedSnapshotsCannotAccidentallyRevokeValidCachedAssignments() {
        for(String json:new String[]{"null","[]","{}","{\"version\":2,\"players\":{}}","{\"version\":1.5,\"players\":{}}",
                "{\"version\":1,\"players\":{\"bad\":[\"staff\"]}}","{\"version\":1,\"players\":{\"12345678-1234-4234-8234-123456789012\":[7]}}"})
            assertThrows(IOException.class,()->CosmeticAssignments.parse(json),json);
    }
    @Test void bundledGrantsRemainAvailableBeforeFirstSuccessfulSync() {
        assertTrue(CosmeticAssignments.owns(CreatorCosmetics.OWNER,"gold_owner",true));
        assertFalse(CosmeticAssignments.owns(new UUID(0,1),"staff",false));
    }
}
