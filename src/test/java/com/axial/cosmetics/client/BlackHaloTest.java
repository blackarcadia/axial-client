package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BlackHaloTest {
 @Test void suppliedGeometryAndAnimationBindToTheNativeHead(){
  assertEquals(java.util.Set.of(com.axial.cosmetics.data.CosmeticSlot.HEAD),WardrobeAccessory.BLACK_HALO.slots);
  var root=CowboyHatFeatureRenderer.model("black_halo");
  assertNotNull(root.getChild("head").getChild("bipedHead").getChild("armorHead").getChild("bone"));
  var animation=new ShoulderPetAnimation("black_halo");
  assertEquals(.625f,animation.sample("bone",1).position().y(),.0001f);
  assertEquals(360,animation.sample("bone",1.25f).rotation().y(),.0001f);
 }
}
