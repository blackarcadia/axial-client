package com.axial.cosmetics.client;

import java.util.*;
import com.axial.cosmetics.data.CosmeticSlot;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BunnyHandsTest {
 @Test void preservesBothGlovesTheirUvsAndAllTwentyEightCubes()throws Exception {
  assertEquals(28,BedrockCosmeticGeometry.load("bunny_hands").stream().mapToInt(b->b.cubes().size()).sum());
  var root=BunnyHandsFeatureRenderer.model();
  for(String side:List.of("left","right")){
   int[] count={0};root.getChild(side).forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{count[0]++;
    for(var face:cube.sides)for(var v:face.vertices()){
     assertTrue(v.u()>=0&&v.u()<=1);assertTrue(v.v()>=0&&v.v()<=1);
     assertTrue(entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new org.joml.Vector3f()).isFinite());
    }
   });assertEquals(14,count[0]);
  }
  try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/bunny_hands.png")){
   var texture=javax.imageio.ImageIO.read(in);assertEquals(16,texture.getWidth());assertEquals(16,texture.getHeight());
  }
 }
 @Test void authoredBlinksAndEarMotionPlayOnBothHandsAndResetOnLoop(){
  var root=BunnyHandsFeatureRenderer.model();var bones=BunnyHandsFeatureRenderer.bones(root);var animation=new ShoulderPetAnimation("bunny_hands");
  assertEquals(Set.of("bone","bone2","bone3","bone4","bone5","bone8","bone9","bone10","bone11","bone12"),animation.boneNames());
  for(String eye:List.of("bone","bone2","bone10","bone11"))assertEquals(.4f,animation.sample(eye,.75f).scale().y(),.0001f);
  assertEquals(5.9946f,animation.sample("bone3",1).rotation().x(),.001f);
  assertEquals(animation.sample("bone3",1),animation.sample("bone8",1));
  assertEquals(-4,animation.sample("bone5",.5f).rotation().x(),.001f);
  assertEquals(animation.sample("bone5",.5f),animation.sample("bone12",.5f));
  ShoulderPetFeatureRenderer.animate(bones,animation,.75f);
  assertEquals(.4f,bones.get("bone10").yScale,.001f);
  ShoulderPetFeatureRenderer.animate(bones,animation,2);
  assertEquals(1,bones.get("bone10").yScale,.001f);assertEquals(0,bones.get("bone3").pitch,.001f);
  for(String bone:animation.boneNames())assertEquals(animation.sample(bone,0),animation.sample(bone,2));
 }
 @Test void firstPersonGlovesFollowEachVanillaArmAndKeepTheirAnimation(){
  var gloves=new BunnyHandsFeatureRenderer.GlovesModel();
  var arm=new net.minecraft.client.model.ModelPart(List.of(),Map.of());
  var rightPose=net.minecraft.client.model.ModelTransform.of(-5,2,0,.2f,-.3f,.1f);
  arm.setTransform(rightPose);
  assertSame(gloves.right,gloves.firstPersonArm(net.minecraft.util.Arm.RIGHT,arm,15));
  assertEquals(rightPose,gloves.right.getTransform());
  assertEquals(.4f,gloves.bones.get("bone10").yScale,.001f);
  var leftPose=net.minecraft.client.model.ModelTransform.of(5,2,0,-.4f,.2f,-.1f);
  arm.setTransform(leftPose);
  assertSame(gloves.left,gloves.firstPersonArm(net.minecraft.util.Arm.LEFT,arm,40));
  assertEquals(leftPose,gloves.left.getTransform());
  assertEquals(rightPose,gloves.right.getTransform());
  assertEquals(1,gloves.bones.get("bone10").yScale,.001f);
 }
 @Test void armSlotReplacesDuckHandsAndRetainsBootsHeadwearAndPets()throws Exception {
  var id=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(id,Set.of("bunny_hands","duck_hands","winter_boots","blue_snorkle","ufo")));
   var values=new Properties();values.setProperty(id+".accessories","duck_hands,winter_boots,blue_snorkle,ufo");values=WardrobePreferences.accessoryToggle(values,id,WardrobeAccessory.BUNNY_HANDS);
   assertEquals(List.of(WardrobeAccessory.WINTER_BOOTS,WardrobeAccessory.BLUE_SNORKLE,WardrobeAccessory.UFO,WardrobeAccessory.BUNNY_HANDS),WardrobePreferences.accessorySelections(values,id));
   assertEquals(Set.of(CosmeticSlot.LEFT_ARM,CosmeticSlot.RIGHT_ARM),WardrobeAccessory.BUNNY_HANDS.slots);
   assertFalse(WardrobeAccessory.BUNNY_HANDS.ownedBy(new UUID(0,1)));
   assertTrue(WardrobeItem.owned(id,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.BUNNY_HANDS)));
   field.set(null,Map.of(id,Set.of("winter_boots","blue_snorkle","ufo")));assertFalse(WardrobePreferences.accessorySelections(values,id).contains(WardrobeAccessory.BUNNY_HANDS));
  }finally{field.set(null,previous);}
 }
}
