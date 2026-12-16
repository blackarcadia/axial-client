package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DuckHandsTest {
 @Test void preservesBothGlovesTheirUvsAndAllFourteenCubes()throws Exception {
  assertEquals(14,BedrockCosmeticGeometry.load("duck_hands").stream().mapToInt(b->b.cubes().size()).sum());
  var root=DuckHandsFeatureRenderer.model();
  for(String side:List.of("left","right")){
   int[] count={0};root.getChild(side).forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;
    for(var face:cube.sides)for(var v:face.vertices()){
     assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
     assertTrue(entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f()).isFinite());
    }
   });assertEquals(7,count[0]);
  }
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/duck_hands.png")){
   var texture=javax.imageio.ImageIO.read(in);assertEquals(32,texture.getWidth());assertEquals(32,texture.getHeight());
  }
 }
 @Test void authoredBlinkAndBeakMotionPlayOnBothHandsAndResetOnLoop(){
  var root=DuckHandsFeatureRenderer.model();var bones=DuckHandsFeatureRenderer.bones(root);var animation=new ShoulderPetAnimation("duck_hands");
  assertEquals(.3f,animation.sample("eye1",1).scale().y(),.0001f);assertEquals(.5f,animation.sample("eye4",1).position().y(),.0001f);
  assertEquals(10,animation.sample("bone",1.0417f).rotation().z(),.001f);assertEquals(10,animation.sample("bone5",1.0417f).rotation().z(),.001f);
  ShoulderPetFeatureRenderer.animate(bones,animation,1);assertEquals(.3f,bones.get("eye3").yScale,.001f);
  ShoulderPetFeatureRenderer.animate(bones,animation,2);assertEquals(1,bones.get("eye3").yScale,.001f);assertEquals(0,bones.get("bone").roll,.001f);
 }
 @Test void firstPersonGlovesFollowEachVanillaArmAndKeepTheirAnimation(){
  var gloves=new DuckHandsFeatureRenderer.GlovesModel();
  var arm=new net.minecraft.client.model.ModelPart(List.of(),Map.of());
  var rightPose=net.minecraft.client.model.ModelTransform.of(-5,2,0,.2f,-.3f,.1f);
  arm.setTransform(rightPose);
  assertSame(gloves.right,gloves.firstPersonArm(net.minecraft.util.Arm.RIGHT,arm,20));
  assertEquals(rightPose,gloves.right.getTransform());
  assertEquals(.3f,gloves.bones.get("eye3").yScale,.001f);
  var leftPose=net.minecraft.client.model.ModelTransform.of(5,2,0,-.4f,.2f,-.1f);
  arm.setTransform(leftPose);
  assertSame(gloves.left,gloves.firstPersonArm(net.minecraft.util.Arm.LEFT,arm,40));
  assertEquals(leftPose,gloves.left.getTransform());
  assertEquals(rightPose,gloves.right.getTransform());
  assertEquals(1,gloves.bones.get("eye3").yScale,.001f);
 }
 @Test void armSlotReplacesSwimBandsAndRetainsBootsHeadwearAndPets()throws Exception {
  var id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("duck_hands","swim_bands","winter_boots","blue_snorkle","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","swim_bands,winter_boots,blue_snorkle,ufo");values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.DUCK_HANDS);
   assertEquals(List.of(WardrobeAccessory.WINTER_BOOTS,WardrobeAccessory.BLUE_SNORKLE,WardrobeAccessory.UFO,WardrobeAccessory.DUCK_HANDS),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.LEFT_ARM,CosmeticSlot.RIGHT_ARM),WardrobeAccessory.DUCK_HANDS.slots);
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.DUCK_HANDS)));
   field.set(null,Map.of(id,Set.of("winter_boots","blue_snorkle","ufo")));assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.DUCK_HANDS));
  }finally{field.set(null,previous);}
 }
}
