package com.axial.cosmetics.client;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WardrobePreviewStateTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void mannequinCarriesTheBundledSpaceManSkinOnTheRenderState() {
        var state = WardrobePreviewState.mannequin(0,25);
        assertEquals(WardrobePreviewState.CARD_SKIN.body(),state.skin.body());
        assertEquals("axial_cosmetics:textures/entity/wardrobe_mannequin.png",state.skin.body().texturePath().toString());
        assertNull(state.skin.cape());
        assertFalse(state.showCape);
        assertNotNull(getClass().getResource("/assets/axial_cosmetics/textures/entity/wardrobe_mannequin.png"));
    }

    @Test void everyCapePreviewCarriesItsAnimatedTextureAndVisibleCape() {
        for (var cape : WardrobeCape.values()) {
            for (float age : new float[]{0,5,75,80}) {
                var state = new WardrobePreviewState(WardrobeItem.of(cape),WardrobePreviewState.CARD_SKIN,age,155);
                assertEquals(WardrobePreviewState.CARD_SKIN.body(),state.skin.body(),cape.id);
                assertEquals(cape.asset(age),state.skin.cape(),cape.id);
                assertTrue(state.showCape,cape.id);
                var texture = state.skin.cape().texturePath();
                assertNotNull(getClass().getResource("/assets/"+texture.getNamespace()+"/"+texture.getPath()),texture.toString());
            }
        }
    }

    @Test void playerCapeDoesNotRequireAMojangCapeOrReplaceThePlayerSkin() {
        var original = new PlayerSkin(WardrobePreviewState.CARD_SKIN.body(),null,null,PlayerModelType.SLIM,true);
        var equipped = WardrobeCape.GOLD_OWNER.apply(CreatorCosmetics.OWNER,original,10);
        assertEquals(WardrobeCape.GOLD_OWNER.asset(10),equipped.cape());
        assertSame(original.body(),equipped.body());
        assertEquals(original.model(),equipped.model());
        assertEquals(original.secure(),equipped.secure());
        assertSame(original,WardrobeCape.GOLD_OWNER.apply(new java.util.UUID(0,0),original,10));
    }
}
