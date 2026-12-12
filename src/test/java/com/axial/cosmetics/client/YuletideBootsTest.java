package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class YuletideBootsTest {
 @Test void retainsBothBootsAndAuthoredUvs()throws Exception {
  var bones=BedrockCosmeticGeometry.load("yuletide_boots");
  assertEquals(24,bones.stream().mapToInt(b->b.cubes().size()).sum());
  var root=WhiteKicksFeatureRenderer.model("yuletide_boots");
  for(String side:List.of("left","right")){
   int[] count={0};root.getChild(side).forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;
    for(var face:cube.sides)for(var v:face.vertices()){
     assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
     assertTrue(entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f()).isFinite());
    }
   });assertEquals(12,count[0]);
  }
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/yuletide_boots.png")){
   var texture=javax.imageio.ImageIO.read(in);assertEquals(32,texture.getWidth());assertEquals(32,texture.getHeight());
  }
 }
 @Test void yuletide_bootsUseBodywearAndReplaceFootwearWhileRetainingHeadwearAndPets()throws Exception {
  var id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("yuletide_boots","winter_boots","blue_snorkle","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","winter_boots,blue_snorkle,ufo");values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.YULETIDE_BOOTS);
   assertEquals(List.of(WardrobeAccessory.BLUE_SNORKLE,WardrobeAccessory.UFO,WardrobeAccessory.YULETIDE_BOOTS),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.BOOTS),WardrobeAccessory.YULETIDE_BOOTS.slots);
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.YULETIDE_BOOTS)));
   assertFalse(WardrobeItem.owned(id,WardrobeCategory.HEADWEAR).contains(WardrobeItem.of(WardrobeAccessory.YULETIDE_BOOTS)));
   field.set(null,Map.of(id,Set.of("blue_snorkle","ufo")));assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.YULETIDE_BOOTS));
  }finally{field.set(null,previous);}
 }
}
