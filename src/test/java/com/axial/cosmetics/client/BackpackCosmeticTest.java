package com.axial.cosmetics.client;
import com.axial.cosmetics.data.CosmeticSlot;
import java.util.*;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BackpackCosmeticTest {
 @Test void snowFeathersVisibleFacesDoNotSamplePinkPixels() throws Exception {
  try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/geo/snow_feathers.geo.json");
      var texture=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/snow_feathers.png")) {
   var image=javax.imageio.ImageIO.read(texture);
   var geometry=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream)).getAsJsonObject();
   for(var element:geometry.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
    var bone=element.getAsJsonObject();if(!bone.has("cubes"))continue;
    for(var cube:bone.getAsJsonArray("cubes"))for(var entry:cube.getAsJsonObject().getAsJsonObject("uv").entrySet()) {
     var face=entry.getValue().getAsJsonObject();var uv=face.getAsJsonArray("uv");var size=face.getAsJsonArray("uv_size");
     float u=uv.get(0).getAsFloat(),v=uv.get(1).getAsFloat(),u1=u+size.get(0).getAsFloat(),v1=v+size.get(1).getAsFloat();
     for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++) {
      if(x+.5f<Math.min(u,u1)||x+.5f>=Math.max(u,u1)||y+.5f<Math.min(v,v1)||y+.5f>=Math.max(v,v1))continue;
      int color=image.getRGB(x,y),r=(color>>16)&255,g=(color>>8)&255,b=color&255;
      assertFalse((color>>>24)>0&&r>g+30&&r>b+30,bone.get("name")+" "+entry.getKey()+" samples pink at "+x+","+y);
     }
    }
   }
  }
 }
 @Test void snowFeathersRetainsGeometryAndAnimatedWings() {
  var model=BackpackFeatureRenderer.model("snow_feathers");
  assertNotNull(model.getChild("body").getChild("bipedBody"));
  var animation=new ShoulderPetAnimation("snow_feathers");
  assertEquals(-22.5f,animation.sample("spine1",1).rotation().z(),.001f);
  assertEquals(0,animation.sample("spine1",2).rotation().z(),.001f);
  assertEquals(Set.of(CosmeticSlot.BACKPACK),WardrobeAccessory.SNOW_FEATHERS.slots);
  assertEquals(WardrobeCategory.WINGS,WardrobeAccessory.SNOW_FEATHERS.category());
  assertEquals("Wings",WardrobeCategory.WINGS.label);
  assertEquals(155,WardrobeModelView.yaw(WardrobeItem.of(WardrobeAccessory.SNOW_FEATHERS)));
 }

 @Test void nativeBackpackRetainsAllCubesAndIts64PixelTexture() throws Exception {
  assertEquals(17,BedrockCosmeticGeometry.load("sack_of_presents").stream().mapToInt(b->b.cubes().size()).sum());
  var model=BackpackFeatureRenderer.model();int[] count={0};boolean[] behind={false};
  model.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{
   count[0]++;
   for(var face:cube.sides)for(var vertex:face.vertices()){
    assertTrue(vertex.u()>=0&&vertex.u()<=1);assertTrue(vertex.v()>=0&&vertex.v()<=1);
    var point=entry.getPositionMatrix().transformPosition(vertex.worldX(),vertex.worldY(),vertex.worldZ(),new org.joml.Vector3f());assertTrue(point.isFinite());if(point.z()>.5f)behind[0]=true;
   }
  });assertEquals(17,count[0]);assertTrue(behind[0]);assertNotNull(model.getChild("body").getChild("bipedBody"));
  try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/sack_of_presents.png")){
   assertNotNull(stream);var image=javax.imageio.ImageIO.read(stream);assertEquals(64,image.getWidth());assertEquals(64,image.getHeight());
  }
 }
 @Test void backpackCategoryAndSlotAreIndependentAndCapeOverlapIsHandled() throws Exception {
  UUID uuid=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
  try {
   field.set(null,Map.of(uuid,Set.of("sack_of_presents","santa_hat","santa_boots","ufo","purrr")));
   var values=new Properties();values.setProperty(uuid.toString(),"purrr");values.setProperty(uuid+".accessories","santa_hat,santa_boots,ufo");
   values=WardrobePreferences.accessoryToggle(values,uuid,WardrobeAccessory.SACK_OF_PRESENTS);
   assertEquals(4,WardrobePreferences.accessorySelections(values,uuid).size());assertEquals(Set.of(CosmeticSlot.BACKPACK),WardrobeAccessory.SACK_OF_PRESENTS.slots);
   assertTrue(WardrobeItem.owned(uuid,WardrobeCategory.WINGS).isEmpty());
   assertTrue(WardrobeItem.owned(uuid,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.SACK_OF_PRESENTS)));
   assertTrue(CapeObstruction.wardrobeBlocks(List.of(WardrobeAccessory.SACK_OF_PRESENTS)));
   var cape=WardrobePreferences.capeToggle(values,uuid,WardrobeCape.PURRR);
   assertEquals(List.of(WardrobeAccessory.SANTA_HAT,WardrobeAccessory.SANTA_BOOTS,WardrobeAccessory.UFO),WardrobePreferences.accessorySelections(cape,uuid));
   assertEquals(WardrobeCape.PURRR,WardrobePreferences.selection(cape,uuid));
   field.set(null,Map.of(uuid,Set.of("santa_hat","santa_boots","ufo","purrr")));
   assertEquals(3,WardrobePreferences.accessorySelections(values,uuid).size());
  }finally{field.set(null,previous);}
 }
 @Test void backpackPreviewFacesThePlayersBack() {
  var item=WardrobeItem.of(WardrobeAccessory.SACK_OF_PRESENTS);
  assertEquals(155,WardrobeModelView.yaw(item));assertEquals(335,WardrobeModelView.cardYaw(item));
 }
}
