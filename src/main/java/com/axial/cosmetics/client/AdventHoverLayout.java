package com.axial.cosmetics.client;
import com.axial.cosmetics.client.ModMenuLayout.Rect;

/** The caption grows below the icon, leaving neighbouring main-menu controls clear. */
final class AdventHoverLayout {
    static Rect caption(int x,int y,int screenWidth,int textWidth,float progress){
        int width=Math.min(Math.max(80,textWidth+20),Math.max(1,screenWidth-8));
        int left=Math.clamp(x+13-width/2,4,Math.max(4,screenWidth-width-4));
        return new Rect(left,y+28,width,Math.round(34*Math.clamp(progress,0,1)));
    }
    static boolean inside(Rect rect,double x,double y){return rect.height()>0&&x>=rect.x()&&x<rect.right()&&y>=rect.y()&&y<rect.bottom();}
}
