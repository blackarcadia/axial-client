package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BossBarAppearanceTest {
    @Test void coloredBarsKeepServerProgressAndSegmentCounts(){
        assertEquals(0,BossBarAppearance.filledWidth(-1,182));
        assertEquals(91,BossBarAppearance.filledWidth(.5f,182));
        assertEquals(182,BossBarAppearance.filledWidth(2,182));
        assertEquals(0,BossBarAppearance.filledWidth(Float.NaN,182));
        assertEquals(0,BossBarAppearance.divisions("PROGRESS"));
        for(int count:new int[]{6,10,12,20})assertEquals(count,BossBarAppearance.divisions("NOTCHED_"+count));
    }
}
