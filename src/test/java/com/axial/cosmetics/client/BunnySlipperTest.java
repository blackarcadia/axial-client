package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BunnySlipperTest {
 @Test void retainsBothBootsAndAuthoredUvs()throws Exception {
  var bones=BedrockCosmeticGeometry.load("bunny_slipper");
  assertEquals(42,bones.stream().mapToInt(b->b.cubes().size()).sum());
  var root=WhiteKicksFeatureRenderer.model("bunny_slipper");
  for(String side:List.of("left","right")){
   int[] count={0};root.getChild(side).forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;
    for(var face:cube.sides)for(var v:face.vertices()){
     assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
     assertTrue(entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f()).isFinite());
    }
   });assertEquals(21,count[0]);
  }
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/bunny_slipper.png")){
   var texture=javax.imageio.ImageIO.read(in);assertEquals(16,texture.getWidth());assertEquals(16,texture.getHeight());
  }
 }
 @Test void bunny_slipperUseBodywearAndReplaceFootwearWhileRetainingHeadwearAndPets()throws Exception {
  var id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("bunny_slipper","winter_boots","blue_snorkle","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","winter_boots,blue_snorkle,ufo");values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.BUNNY_SLIPPER);
   assertEquals(List.of(WardrobeAccessory.BLUE_SNORKLE,WardrobeAccessory.UFO,WardrobeAccessory.BUNNY_SLIPPER),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.BOOTS),WardrobeAccessory.BUNNY_SLIPPER.slots);
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.BUNNY_SLIPPER)));
   assertFalse(WardrobeItem.owned(id,WardrobeCategory.HEADWEAR).contains(WardrobeItem.of(WardrobeAccessory.BUNNY_SLIPPER)));
   field.set(null,Map.of(id,Set.of("blue_snorkle","ufo")));assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.BUNNY_SLIPPER));
  }finally{field.set(null,previous);}
 }
}
