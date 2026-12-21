package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DualWieldVisualPolicyTest {
    @Test void effectIsScopedToTheOfficialAxialSkyEndpoint(){
        assertTrue(DualWieldVisualPolicy.isAxialSky("37.230.138.62",25603));
        assertFalse(DualWieldVisualPolicy.isAxialSky("37.230.138.62",25565));
        assertFalse(DualWieldVisualPolicy.isAxialSky("mc.axialprisons.com",25565));
        assertFalse(DualWieldVisualPolicy.isAxialSky("37.230.138.62.example.com",25603));
        assertFalse(DualWieldVisualPolicy.isAxialSky(null,25603));
    }
    @Test void meleeWeaponsQualifyButToolsShieldsAndEmptyHandsDoNot(){
        for(String item:new String[]{"minecraft:wooden_sword","minecraft:netherite_axe","minecraft:trident","minecraft:mace","minecraft:iron_spear"})
            assertTrue(DualWieldVisualPolicy.weapon(item),item);
        for(String item:new String[]{"minecraft:air","minecraft:shield","minecraft:bow","minecraft:crossbow","minecraft:diamond_pickaxe","minecraft:diamond_shovel","minecraft:bread"})
            assertFalse(DualWieldVisualPolicy.weapon(item),item);
        assertFalse(DualWieldVisualPolicy.weapon(null));
    }
    @Test void onlyTheOffHandMirrorsAMainHandSwingWithTwoWeapons(){
        String sword="minecraft:diamond_sword",axe="minecraft:diamond_axe";
        assertTrue(DualWieldVisualPolicy.mirror(true,true,true,false,sword,axe));
        assertFalse(DualWieldVisualPolicy.mirror(false,true,true,false,sword,axe));
        assertFalse(DualWieldVisualPolicy.mirror(true,false,true,false,sword,axe));
        assertFalse(DualWieldVisualPolicy.mirror(true,true,false,false,sword,axe));
        assertFalse(DualWieldVisualPolicy.mirror(true,true,true,true,sword,axe));
        assertFalse(DualWieldVisualPolicy.mirror(true,true,true,false,sword,"minecraft:shield"));
        assertFalse(DualWieldVisualPolicy.mirror(true,true,true,false,"minecraft:air",axe));
    }
}
