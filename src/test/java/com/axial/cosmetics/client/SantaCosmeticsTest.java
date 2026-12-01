package com.axial.cosmetics.client;
import com.axial.cosmetics.data.CosmeticSlot;
import java.util.*;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SantaCosmeticsTest {
 @Test void suppliedHatAndBootsRetainTheirCubesUvsAndTextures() throws Exception {
  for(var id:List.of("santa_hat","santa_boots")) {
   var bones=BedrockCosmeticGeometry.load(id);int expected=id.equals("santa_hat")?5:14;
   assertEquals(expected,bones.stream().mapToInt(b->b.cubes().size()).sum());
   var root=id.equals("santa_hat")?CowboyHatFeatureRenderer.model(id):WhiteKicksFeatureRenderer.model(id);
   int[] count={0};root.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{
    count[0]++;
    for(var face:cube.sides)for(var vertex:face.vertices()) {
     assertTrue(vertex.u()>=0&&vertex.u()<=1);assertTrue(vertex.v()>=0&&vertex.v()<=1);
     assertTrue(entry.getPositionMatrix().transformPosition(vertex.worldX(),vertex.worldY(),vertex.worldZ(),new org.joml.Vector3f()).isFinite());
    }
   });assertEquals(expected,count[0]);
   try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/"+id+".png")) {
    assertNotNull(stream);var image=javax.imageio.ImageIO.read(stream);int size=id.equals("santa_hat")?64:32;
    assertEquals(size,image.getWidth());assertEquals(size,image.getHeight());
   }
  }
  var boots=WhiteKicksFeatureRenderer.model("santa_boots");
  for(var side:List.of("left","right")){int[] count={0};boots.getChild(side).forEachCuboid(new MatrixStack(),(m,p,i,c)->count[0]++);assertEquals(7,count[0]);}
  assertNotNull(CowboyHatFeatureRenderer.model("santa_hat").getChild("head").getChild("bipedHead"));
 }
 @Test void independentSlotsAndCorrectCategoriesRemainOwnershipChecked() throws Exception {
  UUID uuid=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(uuid,Set.of("santa_hat","santa_boots","cowboy_hat","white_sneakers","ufo")));
   var values=new Properties();values.setProperty(uuid+".accessories","cowboy_hat,white_sneakers,ufo");
   values=WardrobePreferences.accessoryToggle(values,uuid,WardrobeAccessory.SANTA_HAT);
   values=WardrobePreferences.accessoryToggle(values,uuid,WardrobeAccessory.SANTA_BOOTS);
   assertEquals(List.of(WardrobeAccessory.UFO,WardrobeAccessory.SANTA_HAT,WardrobeAccessory.SANTA_BOOTS),WardrobePreferences.accessorySelections(values,uuid));
   assertEquals(Set.of(CosmeticSlot.HEAD),WardrobeAccessory.SANTA_HAT.slots);assertEquals(Set.of(CosmeticSlot.BOOTS),WardrobeAccessory.SANTA_BOOTS.slots);
   assertTrue(WardrobeItem.owned(uuid,WardrobeCategory.HEADWEAR).contains(WardrobeItem.of(WardrobeAccessory.SANTA_HAT)));
   assertTrue(WardrobeItem.owned(uuid,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.SANTA_BOOTS)));
   field.set(null,Map.of(uuid,Set.of("santa_boots","ufo")));
   assertEquals(List.of(WardrobeAccessory.UFO,WardrobeAccessory.SANTA_BOOTS),WardrobePreferences.accessorySelections(values,uuid));
  }finally{field.set(null,previous);}
 }
 @Test void santaHatFramingLeavesRoomForTheTallTip() {
  var bounds=new com.axial.cosmetics.client.ModMenuLayout.Rect(0,0,140,168);
  var view=WardrobeModelView.fit(WardrobeItem.of(WardrobeAccessory.SANTA_HAT),bounds,true);
  CowboyHatFeatureRenderer.model("santa_hat").collectVertices(new MatrixStack(),point->{
   float worldY=1.5f-point.y();assertTrue(Math.abs(worldY-view.centerY())*view.scale()<bounds.height()/2f-2);
  });
 }
}
