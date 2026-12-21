package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;

/** Two visible result rows; the full voting menu retains every option. */
final class PollHudLayout {
    static final int HEIGHT=104;
    static int width(int screen){return Math.min(244,Math.max(1,screen-12));}
    static Rect option(Rect box,int index){return new Rect(box.x()+9,box.y()+46+index*20,Math.max(1,box.width()-18),18);}
    static Rect bar(Rect row){return new Rect(row.x(),row.y()+12,row.width(),3);}
    private PollHudLayout(){}
}
