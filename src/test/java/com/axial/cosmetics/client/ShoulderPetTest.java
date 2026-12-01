package com.axial.cosmetics.client;

import com.axial.cosmetics.data.CosmeticSlot;
import java.util.*;
import net.minecraft.client.util.math.MatrixStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShoulderPetTest {
    private static final List<String> SLIMES=List.of("pink_slime","green_slime","red_slime","blue_slime");
    @Test void suppliedSlimesRetainGeometryTexturesAndShoulderClearance() throws Exception {
        var hashes=new HashSet<Integer>();
        for(var id:SLIMES) {
            var model=ShoulderPetFeatureRenderer.model(id);var count=new int[1];
            model.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{
                count[0]++;
                for(var face:cube.sides)for(var vertex:face.vertices()) {
                    assertTrue(vertex.u()>=0&&vertex.u()<=1);assertTrue(vertex.v()>=0&&vertex.v()<=1);
                }
            });assertEquals(4,count[0]);
            try(var in=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/"+id+".png")) {
                assertNotNull(in);byte[] bytes=in.readAllBytes();assertTrue(hashes.add(Arrays.hashCode(bytes)));
                var image=javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(bytes));assertEquals(64,image.getWidth());assertEquals(64,image.getHeight());
            }
            var bones=ShoulderPetFeatureRenderer.bones(model,id);var animation=new ShoulderPetAnimation(id);
            assertEquals(Set.of("body2","body","eye1","eye2","bone4"),animation.boneNames());
            for(int frame=0;frame<216;frame++) {
                ShoulderPetFeatureRenderer.animate(bones,animation,frame/24f);
                model.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{
                    assertTrue(Float.isFinite(entry.getNormalMatrix().determinant()));
                    for(var face:cube.sides)for(var vertex:face.vertices()) {
                        var v=entry.getPositionMatrix().transformPosition(vertex.worldX(),vertex.worldY(),vertex.worldZ(),new org.joml.Vector3f());
                        assertTrue(v.isFinite());assertTrue(v.x()>.3f&&v.y()<-.1f,id+" must stay above the shoulder and outside the head");
                    }
                });
            }
        }
    }
    @Test void authoredNineSecondAnimationsInterpolateAndLoop() {
        for(var id:SLIMES) {
            var animation=new ShoulderPetAnimation(id);
            assertEquals(1,animation.sample("body2",2).position().x(),.0001f);
            assertEquals(1,animation.sample("body2",2).position().y(),.0001f);
            assertEquals(1.0875f,animation.sample("body",1).scale().x(),.0001f);
            assertEquals(.95f,animation.sample("body",1).scale().y(),.0001f);
            assertEquals(-180,animation.sample("body2",6.16667f).rotation().y(),.01f);
            assertEquals(animation.sample("body2",1.25f).position(),animation.sample("body2",10.25f).position());
        }
    }
    @Test void slimeVariantsReplaceOnlyThePetAndRequireTheirOwnGrant() throws Exception {
        var uuid=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
        try {
            var grants=new HashSet<String>(SLIMES);grants.addAll(List.of("ufo","ribcage"));field.set(null,Map.of(uuid,grants));
            var props=new Properties();props.setProperty(uuid+".accessories","ribcage,ufo");
            for(var id:SLIMES) {
                var item=WardrobeAccessory.fromId(id);props=WardrobePreferences.accessoryToggle(props,uuid,item);
                assertEquals(List.of(WardrobeAccessory.RIBCAGE,item),WardrobePreferences.accessorySelections(props,uuid));
                assertEquals(Set.of(CosmeticSlot.PET),item.slots);
            }
            assertEquals(5,WardrobeItem.owned(uuid,WardrobeCategory.PETS).size());
            grants.remove("blue_slime");field.set(null,Map.of(uuid,Set.copyOf(grants)));
            assertEquals(List.of(WardrobeAccessory.RIBCAGE),WardrobePreferences.accessorySelections(props,uuid));
        }finally{field.set(null,previous);}
    }
    @Test void petGrantStacksWithOutfitAndAppearsInPetsRatherThanOutfits()throws Exception {
        var uuid=UUID.randomUUID();var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
        try {
            field.set(null,Map.of(uuid,Set.of("pink_slime","ribcage","black_sneakers")));
            var props=new Properties();props.setProperty(uuid+".accessories","ribcage,black_sneakers");
            var changed=WardrobePreferences.accessoryToggle(props,uuid,WardrobeAccessory.PINK_SLIME);
            assertEquals(3,WardrobePreferences.accessorySelections(changed,uuid).size());
            assertEquals(Set.of(CosmeticSlot.PET),WardrobeAccessory.PINK_SLIME.slots);
            assertEquals(List.of(WardrobeItem.of(WardrobeAccessory.PINK_SLIME)),WardrobeItem.owned(uuid,WardrobeCategory.PETS));
            assertEquals(2,WardrobeItem.owned(uuid,WardrobeCategory.OUTFITS).size());
            field.set(null,Map.of(uuid,Set.of("ribcage","black_sneakers")));
            assertEquals(2,WardrobePreferences.accessorySelections(changed,uuid).size());
        }finally{field.set(null,previous);}
    }
}
