package com.axial.cosmetics.client;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AdventDoorMotionTest {
    @Test void allTwelveRibbonsHaveTheRequestedLabelsAndStaggerIntoView(){
        var labels=new HashSet<String>();
        for(int day=1;day<=12;day++){
            assertEquals("DAY "+day,AdventMotion.dayLabel(day));labels.add(AdventMotion.dayLabel(day));
            assertEquals(0,AdventMotion.doorAppear(day,0));assertEquals(1,AdventMotion.doorAppear(day,.6));
            float previous=0;
            for(int frame=0;frame<=60;frame++){float value=AdventMotion.doorAppear(day,frame/100.0);assertTrue(value>=previous&&value<=1);previous=value;}
        }
        assertEquals(12,labels.size());assertTrue(AdventMotion.doorAppear(1,.15)>AdventMotion.doorAppear(12,.15));
        assertThrows(IllegalArgumentException.class,()->AdventMotion.dayLabel(0));assertThrows(IllegalArgumentException.class,()->AdventMotion.dayLabel(13));
    }
    @Test void detailCrossfadeAndSubtleFloatingRemainBounded(){
        assertEquals(0,AdventMotion.detail(0));assertEquals(1,AdventMotion.detail(.22));
        for(int day=1;day<=12;day++)for(int i=0;i<300;i++)assertTrue(Math.abs(AdventMotion.bob(i/30.0,day))<=1.201f);
    }
    @Test void closingDuringEntranceStartsAtTheVisiblePositionAndFinishesSmoothly(){
        var clock=new AtomicLong();var animation=new MenuAnimation(clock::get);
        clock.set(90_000_000);float visible=animation.progress();animation.close();assertEquals(visible,animation.progress());
        clock.addAndGet(70_000_000);assertTrue(animation.progress()<visible&&animation.progress()>0);assertFalse(animation.finished());
        clock.addAndGet(70_000_000);assertEquals(0,animation.progress());assertTrue(animation.finished());
    }
}
