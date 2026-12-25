package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import com.axial.cosmetics.data.CosmeticSlot;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WardrobePreviewPickingTest {
    private static final WardrobeItem TAIL=WardrobeItem.of(WardrobeAccessory.STEGGY);
    private static WardrobePickBuffer.Vertex v(float x,float y,float z){return new WardrobePickBuffer.Vertex(x,y,z,.5f,.5f);}

    @Test void frontmostVisibleGeometryWinsAndThePlayerBlocksCosmeticsBehindIt() {
        var buffer=new WardrobePickBuffer();buffer.begin(new Rect(10,20,80,60));
        buffer.triangle(TAIL,v(15,25,0),v(85,25,0),v(15,75,0),null);
        assertEquals(TAIL,buffer.pick(25,35));
        buffer.triangle(null,v(15,25,1),v(85,25,1),v(15,75,1),null);
        assertNull(buffer.pick(25,35));
        buffer.triangle(TAIL,v(15,25,-1),v(85,25,-1),v(15,75,-1),null);
        assertNull(buffer.pick(25,35));
        assertNull(buffer.pick(0,0));assertNull(buffer.pick(90,40));
    }
    @Test void transparentTexelsAreNotClickableAndOnlyTheSilhouetteIsOutlined() {
        var buffer=new WardrobePickBuffer();buffer.begin(new Rect(0,0,60,60));
        var texture=new BufferedImage(1,1,BufferedImage.TYPE_INT_ARGB);
        buffer.triangle(TAIL,v(5,5,0),v(55,5,0),v(5,55,0),texture);
        assertNull(buffer.pick(10,10));
        texture.setRGB(0,0,0xFFFFFFFF);
        buffer.triangle(TAIL,v(5,5,0),v(55,5,0),v(5,55,0),texture);
        assertEquals(TAIL,buffer.pick(10,10));
        var outline=new java.util.HashSet<String>();
        buffer.outline(TAIL,(x,y,w)->{for(int i=x;i<x+w;i++)outline.add(i+","+y);});
        assertTrue(outline.contains("5,5"));assertFalse(outline.contains("10,10"));
        buffer.begin(new Rect(0,0,60,60));assertNull(buffer.pick(10,10));
    }
    @Test void rotationAndAnimationUseEveryEquippedNativeAccessoryMesh() {
        var picker=new WardrobePreviewPicking();
        var bounds=new Rect(0,0,180,220);
        for(var accessory:WardrobeAccessory.values()) {
            if(accessory.slots.contains(CosmeticSlot.NAMETAG))continue;
            boolean visible=false;
            for(float yaw:new float[]{0,90,155,270}) {
                picker.prepare(bounds,65,1.1f,yaw,20,true,List.of(accessory),null,null);
                for(int y=0;y<bounds.height();y+=2)for(int x=0;x<bounds.width();x+=2)
                    visible|=WardrobeItem.of(accessory).equals(picker.pick(x,y));
            }
            assertTrue(visible,"No selectable geometry for "+accessory.id);
        }
        picker.clear();assertNull(picker.pick(90,110));
    }
    @Test void capesAndAurasCanAlsoBeSelectedWithoutCatchingEmptySpace() {
        var picker=new WardrobePreviewPicking();var bounds=new Rect(0,0,220,240);
        picker.prepare(bounds,85,1,155,30,false,List.of(),WardrobeCape.GOLD_OWNER,null);
        assertTrue(contains(picker,bounds,WardrobeItem.of(WardrobeCape.GOLD_OWNER)));
        for(var aura:WardrobeAura.values()) {
            picker.prepare(bounds,45,1,155,30,false,List.of(),null,aura);
            assertTrue(contains(picker,bounds,WardrobeItem.of(aura)),aura.name());
        }
        picker.prepare(bounds,85,1,155,30,false,List.of(),null,null);
        assertFalse(contains(picker,bounds,TAIL));
    }
    private static boolean contains(WardrobePreviewPicking picker,Rect bounds,WardrobeItem item) {
        for(int y=bounds.y();y<bounds.bottom();y++)for(int x=bounds.x();x<bounds.right();x++)
            if(item.equals(picker.pick(x,y)))return true;
        return false;
    }

    @Test void clickAndSmallPointerJitterSelectButDraggingNeverDoes() {
        var gesture=new WardrobePreviewGesture();
        gesture.press(TAIL);assertEquals(TAIL,gesture.release());
        gesture.press(TAIL);assertFalse(gesture.drag(1,1));assertEquals(TAIL,gesture.release());
        gesture.press(TAIL);assertTrue(gesture.drag(5,0));assertNull(gesture.release());
        gesture.press(null);assertNull(gesture.release());
        assertEquals(WardrobeCategory.OUTFITS,TAIL.accessory().category());
    }
}
