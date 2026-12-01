package com.axial.cosmetics.client;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SackOfGoodiesTest {
 @Test void wornChestSegmentHasTheBackpackGeometryAndRetainsItsBodyAnchor() throws Exception {
  try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/geckolib/models/sackofgoodies.geo.json")) {
   assertNotNull(stream);var model=JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();
   var bones=new HashMap<String,JsonObject>();
   for(var value:model.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")){
    var bone=value.getAsJsonObject();bones.put(bone.get("name").getAsString(),bone);
   }
   var body=bones.get("bipedBody");var armor=bones.get("armorBody");
   assertEquals("bipedBody",armor.get("parent").getAsString());assertEquals(body.get("pivot"),armor.get("pivot"));
   assertTrue(!body.has("cubes")||body.getAsJsonArray("cubes").isEmpty());
   assertEquals(18,armor.getAsJsonArray("cubes").size());
   assertTrue(CapeObstructionGeometry.intersectsBack(model,Set.of("armorBody")),"The visible chest segment must contain the sack behind the player");
  }
 }
}
