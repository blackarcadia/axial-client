package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FlippersTest {
 @Test void retainsBothFeetAndAllAuthoredFlatFinPlanes()throws Exception {
  var bones=BedrockCosmeticGeometry.load("flippers");
  assertEquals(20,bones.stream().mapToInt(b->b.cubes().size()).sum());
  assertEquals(16,bones.stream().flatMap(b->b.cubes().stream()).filter(c->c.size().x()==0||c.size().y()==0||c.size().z()==0).count());
  var root=WhiteKicksFeatureRenderer.model("flippers");
  for(String side:List.of("left","right")){
   int[] count={0};root.getChild(side).forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;
    for(var face:cube.sides)for(var v:face.vertices()){
     assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
     assertTrue(entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f()).isFinite());
    }
   });assertEquals(10,count[0]);
  }
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/flippers.png")){
   var texture=javax.imageio.ImageIO.read(in);assertEquals(32,texture.getWidth());assertEquals(32,texture.getHeight());
  }
 }
 @Test void flippersUseBodywearAndReplaceFootwearWhileRetainingHeadwearAndPets()throws Exception {
  var id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("flippers","santa_boots","blue_snorkle","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","santa_boots,blue_snorkle,ufo");values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.FLIPPERS);
   assertEquals(List.of(WardrobeAccessory.BLUE_SNORKLE,WardrobeAccessory.UFO,WardrobeAccessory.FLIPPERS),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.BOOTS),WardrobeAccessory.FLIPPERS.slots);
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.FLIPPERS)));
   assertFalse(WardrobeItem.owned(id,WardrobeCategory.HEADWEAR).contains(WardrobeItem.of(WardrobeAccessory.FLIPPERS)));
   field.set(null,Map.of(id,Set.of("blue_snorkle","ufo")));assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.FLIPPERS));
  }finally{field.set(null,previous);}
 }
}
