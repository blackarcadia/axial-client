package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WinterBootsTest {
 @Test void retainsBothBootsAndAuthoredUvs()throws Exception {
  var bones=BedrockCosmeticGeometry.load("winter_boots");
  assertEquals(6,bones.stream().mapToInt(b->b.cubes().size()).sum());
  var root=WhiteKicksFeatureRenderer.model("winter_boots");
  for(String side:List.of("left","right")){
   int[] count={0};root.getChild(side).forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;
    for(var face:cube.sides)for(var v:face.vertices()){
     assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
     assertTrue(entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f()).isFinite());
    }
   });assertEquals(3,count[0]);
  }
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/winter_boots.png")){
   var texture=javax.imageio.ImageIO.read(in);assertEquals(32,texture.getWidth());assertEquals(32,texture.getHeight());
  }
 }
 @Test void winter_bootsUseBodywearAndReplaceFootwearWhileRetainingHeadwearAndPets()throws Exception {
  var id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("winter_boots","flippers","blue_snorkle","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","flippers,blue_snorkle,ufo");values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.WINTER_BOOTS);
   assertEquals(List.of(WardrobeAccessory.BLUE_SNORKLE,WardrobeAccessory.UFO,WardrobeAccessory.WINTER_BOOTS),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.BOOTS),WardrobeAccessory.WINTER_BOOTS.slots);
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.WINTER_BOOTS)));
   assertFalse(WardrobeItem.owned(id,WardrobeCategory.HEADWEAR).contains(WardrobeItem.of(WardrobeAccessory.WINTER_BOOTS)));
   field.set(null,Map.of(id,Set.of("blue_snorkle","ufo")));assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.WINTER_BOOTS));
  }finally{field.set(null,previous);}
 }
}
