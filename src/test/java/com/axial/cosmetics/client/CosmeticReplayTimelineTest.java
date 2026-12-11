package com.axial.cosmetics.client;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticReplayTimelineTest {
    final UUID actor=UUID.randomUUID(),other=UUID.randomUUID();
    final CosmeticReplayTimeline.Loadout on=new CosmeticReplayTimeline.Loadout("purrr","pixel_stars",List.of("snow_feathers","santa_hat","ufo"));
    final CosmeticReplayTimeline.Loadout off=CosmeticReplayTimeline.Loadout.EMPTY;
    CosmeticReplayTimeline track(){
        var track=new CosmeticReplayTimeline();track.sample(actor,0,on);track.sample(other,0,on);
        track.sample(actor,1000,off);track.sample(actor,2000,on);return track;
    }
    @Test void togglesAndEmptyLoadoutsSurviveSavingAndBackwardSeeking(){
        var saved=CosmeticReplayTimeline.decode(track().encode());
        assertEquals(on,saved.at(actor,999));assertEquals(off,saved.at(actor,1000));assertEquals(on,saved.at(actor,2000));
        assertEquals(off,saved.at(actor,1500));assertEquals(on,saved.at(actor,0));assertEquals(on,saved.at(other,1500));
        assertEquals(off,saved.at(UUID.randomUUID(),1500));
    }
    @Test void stableLoadoutsDoNotProducePerTickEvents(){
        var track=new CosmeticReplayTimeline();assertTrue(track.sample(actor,0,on));
        for(int i=1;i<1000;i++)assertFalse(track.sample(actor,i,on));
        assertTrue(track.sample(actor,1000,off));assertFalse(track.sample(actor,1001,off));assertEquals(2,track.cues().size());
    }
    @Test void trimAndSplitSeedTheCorrectLoadoutIncludingOff(){
        var saved=CosmeticReplayTimeline.retime(track(),List.of(new NpcReplayProcessing.Span(1500,2500)));
        assertEquals(off,saved.at(actor,0));assertEquals(on,saved.at(actor,500));assertEquals(on,saved.at(other,0));
        saved=CosmeticReplayTimeline.retime(track(),List.of(new NpcReplayProcessing.Span(0,500),new NpcReplayProcessing.Span(1500,2500)));
        assertEquals(on,saved.at(actor,499));assertEquals(off,saved.at(actor,500));assertEquals(on,saved.at(actor,1000));assertEquals(off,saved.at(actor,700));
    }
    @Test void sourceSpanBeforeAnActorsFirstAppearanceDoesNotLeakFutureCosmetics(){
        var track=new CosmeticReplayTimeline();track.sample(actor,1000,on);
        var saved=CosmeticReplayTimeline.retime(track,List.of(new NpcReplayProcessing.Span(500,1500)));
        assertEquals(off,saved.at(actor,0));assertEquals(on,saved.at(actor,500));
    }
    @Test void historicalRenderingSurvivesCurrentGrantRevocationWithoutChangingVanillaSkin()throws Exception {
        var grants=CosmeticAssignments.class.getDeclaredField("grants");grants.setAccessible(true);var previous=grants.get(null);
        try {
            grants.set(null,Map.of(actor,Set.of()));assertFalse(WardrobeCape.PURRR.ownedBy(actor));assertFalse(WardrobeAccessory.SNOW_FEATHERS.ownedBy(actor));
            var texture=new net.minecraft.util.AssetInfo.TextureAssetInfo(net.minecraft.util.Identifier.of("test","skin"));
            var skin=new net.minecraft.entity.player.SkinTextures(texture,texture,texture,net.minecraft.entity.player.PlayerSkinType.SLIM,true);
            var track=CosmeticReplayTimeline.decode(track().encode());
            var result=CosmeticReplay.cape(track.at(actor,0),skin,0);
            assertEquals(WardrobeCape.PURRR.asset(0),result.cape());assertSame(skin.body(),result.body());assertSame(skin.elytra(),result.elytra());assertEquals(skin.model(),result.model());
            assertEquals(List.of(WardrobeAccessory.SNOW_FEATHERS,WardrobeAccessory.SANTA_HAT,WardrobeAccessory.UFO),CosmeticReplay.accessories(track.at(actor,0)));
            assertSame(skin,CosmeticReplay.cape(track.at(actor,1500),skin,0));assertTrue(CosmeticReplay.accessories(track.at(actor,1500)).isEmpty());
        }finally{grants.set(null,previous);}
    }
    @Test void invalidDataIsRejectedRatherThanInterpretedAsLivePreferences(){
        assertThrows(IllegalArgumentException.class,()->new CosmeticReplayTimeline.Loadout("../bad","",List.of()));
        assertThrows(IllegalArgumentException.class,()->new CosmeticReplayTimeline.Loadout("","",Collections.nCopies(17,"ufo")));
        assertThrows(IllegalArgumentException.class,()->CosmeticReplayTimeline.decode("{\"version\":2,\"cues\":[]}".getBytes()));
        assertThrows(IllegalArgumentException.class,()->CosmeticReplayTimeline.decode(new byte[CosmeticReplayTimeline.MAX_BYTES+1]));
    }
}
