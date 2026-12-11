package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BlueSnorkleTest {
 @Test void preservesAllFourteenCubesAndAuthoredTextureUv()throws Exception {
  assertEquals(14,BedrockCosmeticGeometry.load("blue_snorkle").stream().mapToInt(b->b.cubes().size()).sum());
  var head=CowboyHatFeatureRenderer.model("blue_snorkle").getChild("head");assertNotNull(head.getChild("bipedHead"));int[] count={0};
  head.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;for(var face:cube.sides)for(var v:face.vertices()){
   assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
   assertTrue(entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f()).isFinite());
  }});assertEquals(14,count[0]);
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/blue_snorkle.png")){
   var image=javax.imageio.ImageIO.read(in);assertEquals(64,image.getWidth());assertEquals(64,image.getHeight());
  }
 }
 @Test void grantedSnorkleAppearsInHeadwearAndReplacesOnlyTheHeadSlot()throws Exception {
  UUID id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("blue_snorkle","red_snorkle","santa_boots","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","red_snorkle,santa_boots,ufo");
   values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.BLUE_SNORKLE);
   assertEquals(List.of(WardrobeAccessory.SANTA_BOOTS,WardrobeAccessory.UFO,WardrobeAccessory.BLUE_SNORKLE),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.HEAD),WardrobeAccessory.BLUE_SNORKLE.slots);
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.HEADWEAR).contains(WardrobeItem.of(WardrobeAccessory.BLUE_SNORKLE)));
   assertFalse(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.BLUE_SNORKLE)));
   field.set(null,Map.of(id,Set.of("santa_boots","ufo")));
   assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.BLUE_SNORKLE));
  }finally{field.set(null,previous);}
 }
}
