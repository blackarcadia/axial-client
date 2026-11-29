package com.axial.cosmetics.client;
import java.util.*;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class WhiteGhostTest {
 @Test void importsAllCubesAndPlaysTheFullAnimationAtTheUfoShoulder()throws Exception {
  var root=ShoulderPetFeatureRenderer.model("white_ghost");var count=new int[1];
  root.forEachCuboid(new MatrixStack(),(m,p,i,c)->{count[0]++;assertInstanceOf(FaceMappedCosmeticCuboid.class,c);});assertEquals(35,count[0]);
  var bones=ShoulderPetFeatureRenderer.bones(root,"white_ghost");var animation=new ShoulderPetAnimation("white_ghost");
  assertEquals(16,animation.boneNames().size());
  // Authored arm X translation must remain positive, and Z rotation flips with Y-down.
  assertEquals(1.375f*.65f,animation.sample("arm1",0).position().x(),.00001f);
  assertEquals(-22.5f,animation.sample("arm1",0).rotation().z(),.00001f);
  assertEquals(7.5f,animation.sample("root",.5f).rotation().x(),.00001f);
  assertEquals(-10f,animation.sample("root",.5f).rotation().z(),.00001f);
  for(int frame=0;frame<=336;frame++) {
   ShoulderPetFeatureRenderer.animate(bones,animation,frame/24f);
   root.collectVertices(new MatrixStack(),p->{assertTrue(Float.isFinite(p.x())&&Float.isFinite(p.y())&&Float.isFinite(p.z()));assertTrue(p.x()>.25f,"Shoulder clearance");});
  }
  for(var name:animation.boneNames())assertEquals(animation.sample(name,0),animation.sample(name,14));
  ShoulderPetFeatureRenderer.animate(bones,animation,0);float y=bones.get("root").originY;
  ShoulderPetFeatureRenderer.animate(bones,animation,0);assertEquals(y,bones.get("root").originY);
 }
    @Test void privateGrantEquipsWhiteGhostReplacingOnlyAnotherPet()throws Exception {
        var uuid=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
        try {
            field.set(null,Map.of(uuid,Set.of("pink_slime","ribcage","black_sneakers")));assertFalse(WardrobeAccessory.WHITE_GHOST.ownedBy(uuid));
            field.set(null,Map.of(uuid,Set.of("white_ghost","pink_slime","ribcage","black_sneakers")));
            var props=new Properties();props.setProperty(uuid+".accessories","ribcage,black_sneakers,pink_slime");
            var updated=WardrobePreferences.accessoryToggle(props,uuid,WardrobeAccessory.WHITE_GHOST);
            assertEquals(List.of(WardrobeAccessory.RIBCAGE,WardrobeAccessory.BLACK_SNEAKERS,WardrobeAccessory.WHITE_GHOST),WardrobePreferences.accessorySelections(updated,uuid));
            assertTrue(WardrobeItem.owned(uuid,WardrobeCategory.PETS).contains(WardrobeItem.of(WardrobeAccessory.WHITE_GHOST)));
            field.set(null,Map.of(uuid,Set.of("ribcage","black_sneakers")));
            assertEquals(List.of(WardrobeAccessory.RIBCAGE,WardrobeAccessory.BLACK_SNEAKERS),WardrobePreferences.accessorySelections(updated,uuid));
        }finally{field.set(null,previous);}
    }
}
