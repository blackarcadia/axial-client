package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class SkinManagerLayoutTest {
    @Test void skinControlsAndPreviewRemainSeparateAcrossGuiSizes(){
        for(int w:new int[]{220,280,320,427,640,854,1280})for(int h:new int[]{160,180,240,360,480,720}){
            var l=new SkinManagerLayout(w,h);var p=l.panel;
            var boxes=List.of(l.preview,l.name,l.source,l.path,l.browse,l.variant,l.apply,l.reset,l.back);
            for(var r:boxes){assertTrue(r.width()>0&&r.height()>0);assertTrue(r.x()>=p.x()&&r.y()>=p.y());assertTrue(r.right()<=p.right()&&r.bottom()<=p.bottom());}
            for(int i=0;i<boxes.size();i++)for(int j=i+1;j<boxes.size();j++){
                var a=boxes.get(i);var b=boxes.get(j);
                assertTrue(a.right()<=b.x()||b.right()<=a.x()||a.bottom()<=b.y()||b.bottom()<=a.y(),"Controls overlap at "+w+"x"+h);
            }
        }
    }
}
