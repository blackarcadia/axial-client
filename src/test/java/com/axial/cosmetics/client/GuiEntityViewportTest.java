package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Vector2f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuiEntityViewportTest {
    @Test void modelViewportFollowsTheRewardCardAtEveryCalendarScaleAndRevealPhase() {
        var local=WardrobeLayout.modelStage(new Rect(245,103,150,205));
        for(int width:new int[]{260,320,480,640,960,1512})for(int height:new int[]{180,260,400,540,840})for(float appear:new float[]{0,.25f,.5f,1}) {
            var matrix=new org.joml.Matrix3x2f();
            float panel=Math.min(1,Math.min((width-16)/640f,(height-16)/400f));
            float pop=.8f+.2f*appear;
            matrix.translate((width-640*panel)/2,(height-400*panel)/2);
            matrix.scale(panel,panel);
            matrix.translate(320,211+(1-appear)*28);matrix.scale(pop,pop);matrix.translate(-320,-211);
            float modelScale=WardrobeModelView.fit(WardrobeItem.of(WardrobeAccessory.WHITE_GHOST),local,true).scale();
            var viewport=GuiEntityViewport.transformed(matrix,local,modelScale);
            var state=viewport.bounds();
            var topLeft=matrix.transformPosition(local.x(),local.y(),new Vector2f());
            var bottomRight=matrix.transformPosition(local.right(),local.bottom(),new Vector2f());
            assertEquals(topLeft.x,state.x(),1.01f);assertEquals(topLeft.y,state.y(),1.01f);
            assertEquals(bottomRight.x,state.right(),1.01f);assertEquals(bottomRight.y,state.bottom(),1.01f);
            assertEquals(modelScale*panel*pop,viewport.scale(),.0001f);
            var clip=new ScreenRect(local.x(),local.y(),local.width(),local.height()).transform(matrix);
            assertTrue(state.x()<=clip.getLeft()&&state.y()<=clip.getTop());
            assertTrue(state.right()>=clip.getRight()&&state.bottom()>=clip.getBottom());
            assertEquals((topLeft.x+bottomRight.x)/2,(state.x()+state.right())/2f,.51f);
        }
    }
    @Test void normalWardrobeCoordinatesStayUnchangedWithoutATransform() {
        var r=new Rect(100,80,150,160);
        var viewport=GuiEntityViewport.transformed(new org.joml.Matrix3x2f(),r,50);
        assertEquals(r,viewport.bounds());assertEquals(50,viewport.scale());
    }
    @Test void resizingANonSquarePanelKeepsTheModelInsideItsVisibleStage() {
        var r=new Rect(40,60,140,170);var matrix=new org.joml.Matrix3x2f().translate(120,90).scale(.5f,.8f);
        var viewport=GuiEntityViewport.transformed(matrix,r,100);
        assertEquals(new Rect(140,138,70,136),viewport.bounds());assertEquals(50,viewport.scale());
    }
}
