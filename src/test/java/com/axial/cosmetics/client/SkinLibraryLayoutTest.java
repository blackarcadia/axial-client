package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SkinLibraryLayoutTest {
    @Test void cardsControlsAndMenusFitAcrossGuiScales(){
        for(int w:new int[]{220,280,320,427,640,854,1280})for(int h:new int[]{160,180,240,360,480,720}){
            var l=new SkinLibraryLayout(w,h);assertTrue(l.pageSize>=1);
            for(var r:new SkinLibraryLayout.Rect[]{l.grid,l.upload,l.username,l.back,l.previous,l.next,l.status})inside(r,l.panel);
            assertTrue(l.upload.right()<l.username.x());
            assertTrue(l.upload.bottom()<=l.grid.y());assertTrue(l.username.bottom()<=l.grid.y());
            assertTrue(l.back.right()<l.status.x());assertTrue(l.status.right()<l.previous.x());
            for(int i=0;i<l.pageSize;i++){
                var card=l.card(i);inside(card,l.grid);inside(l.preview(card),card);inside(l.use(card),card);inside(l.more(card),card);
                assertTrue(l.preview(card).bottom()<=l.use(card).y());assertTrue(l.use(card).right()<l.more(card).x());inside(l.popup(card,4),l.panel);
            }
        }
    }
    private static void inside(SkinLibraryLayout.Rect a,SkinLibraryLayout.Rect b){assertTrue(a.width()>0&&a.height()>0);assertTrue(a.x()>=b.x()&&a.y()>=b.y());assertTrue(a.right()<=b.right()&&a.bottom()<=b.bottom());}
}
