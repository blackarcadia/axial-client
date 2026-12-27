package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SnowmansGoldenPotTest {
    @Test void nativePetUsesTheSuppliedRootAndBlinksOnItsTwoSecondLoop() {
        var item=WardrobeAccessory.SNOWMANS_GOLDEN_POT;
        assertEquals("Snowmans Golden Pot",item.label);
        assertEquals(WardrobeCategory.PETS,item.category());
        assertEquals(java.util.Set.of(com.axial.cosmetics.data.CosmeticSlot.PET),item.slots);
        var root=ShoulderPetFeatureRenderer.model(item.id);
        assertNotNull(root.getChild("torso").getChild("bone2").getChild("bone"));
        var bones=ShoulderPetFeatureRenderer.bones(root,item.id);
        var animation=new ShoulderPetAnimation(item.id);
        for(var name:animation.boneNames())assertNotNull(bones.get(name),name);
        assertEquals(0,animation.sample("eye1",1).scale().y(),.0001f);
        assertEquals(0,animation.sample("eye1",3).scale().y(),.0001f);
        assertEquals(.5f,animation.sample("bone5",.25f).position().y(),.0001f);
        assertEquals(-95,animation.sample("f1",.75f).rotation().x(),.0001f);
        ShoulderPetFeatureRenderer.animate(bones,animation,1);
    }
}
