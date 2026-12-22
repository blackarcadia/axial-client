package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SteggyTest {
 @Test void preservesElevenCubesTheirUvsAndTheTorsoAttachment()throws Exception {
  assertEquals(11,BedrockCosmeticGeometry.load("steggy").stream().mapToInt(b->b.cubes().size()).sum());
  var root=RibcageFeatureRenderer.model("steggy");assertNotNull(root.getChild("body").getChild("bipedBody"));int[] count={0};boolean[] behind={false};
  root.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;
   for(var face:cube.sides)for(var v:face.vertices()){
    assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
    var point=entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f());assertTrue(point.isFinite());if(point.z()>.7f)behind[0]=true;
   }
  });assertEquals(11,count[0]);assertTrue(behind[0]);
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/steggy.png")){
   var texture=javax.imageio.ImageIO.read(in);assertEquals(32,texture.getWidth());assertEquals(32,texture.getHeight());
  }
 }
 @Test void grantedTailUsesBodywearWhileSnowFeathersStaysInWings()throws Exception {
  var id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("steggy","snow_feathers","ribcage","yuletide_boots","blue_snorkle","duck_hands","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","ribcage,snow_feathers,yuletide_boots,blue_snorkle,duck_hands,ufo");values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.STEGGY);
   assertEquals(List.of(WardrobeAccessory.RIBCAGE,WardrobeAccessory.YULETIDE_BOOTS,WardrobeAccessory.BLUE_SNORKLE,WardrobeAccessory.DUCK_HANDS,WardrobeAccessory.UFO,WardrobeAccessory.STEGGY),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.BACKPACK),WardrobeAccessory.STEGGY.slots);
   assertEquals(List.of(WardrobeItem.of(WardrobeAccessory.SNOW_FEATHERS)),WardrobeItem.owned(id,WardrobeCategory.WINGS));
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.STEGGY)));
   assertTrue(CapeObstruction.wardrobeBlocks(List.of(WardrobeAccessory.STEGGY)));
   field.set(null,Map.of(id,Set.of("yuletide_boots","blue_snorkle","duck_hands","ufo")));assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.STEGGY));
  }finally{field.set(null,previous);}
 }
 @Test void swayMovesAllTailSegmentsAndLoopsWithoutResettingTheTorso(){
  var root=RibcageFeatureRenderer.model("steggy");var bones=RibcageFeatureRenderer.bones(root,"steggy");var animation=new ShoulderPetAnimation("steggy");
  assertEquals(Set.of("bone","bone2","bone3"),animation.boneNames());
  assertEquals(-8,animation.sample("bone",.6f).rotation().y(),.001f);assertEquals(8,animation.sample("bone",1.8f).rotation().y(),.001f);
  for(String bone:animation.boneNames())assertEquals(animation.sample(bone,0),animation.sample(bone,2.4f));
  root.getChild("body").originX=7;
  ShoulderPetFeatureRenderer.animate(bones,animation,.6f);float first=bones.get("bone").yaw;
  ShoulderPetFeatureRenderer.animate(bones,animation,1.8f);assertEquals(-first,bones.get("bone").yaw,.0001f);assertEquals(7,root.getChild("body").originX,.0001f);
  ShoulderPetFeatureRenderer.animate(bones,animation,2.4f);assertEquals(0,bones.get("bone").yaw,.0001f);
 }
 @Test void wardrobePreviewFacesTheTail(){var item=WardrobeItem.of(WardrobeAccessory.STEGGY);assertEquals(155,WardrobeModelView.yaw(item));assertEquals(335,WardrobeModelView.cardYaw(item));}
}
