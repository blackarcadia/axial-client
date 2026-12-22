package com.axial.cosmetics.client;

final class SkinManagerLayout {
    record Rect(int x,int y,int width,int height){int right(){return x+width;}int bottom(){return y+height;}}
    final Rect panel,preview,name,source,path,browse,variant,apply,reset,back;
    SkinManagerLayout(int width,int height){
        int w=Math.min(480,width-16),h=Math.min(280,height-12),x=(width-w)/2,y=(height-h)/2;
        panel=new Rect(x,y,w,h);
        int previewWidth=w/3,row=h<230?12:20,gap=h<230?2:8;
        preview=new Rect(x+8,y+32,previewWidth-12,h-62);
        int controls=x+previewWidth+6,cw=x+w-8-controls;
        name=new Rect(controls,y+32,cw,row);
        source=new Rect(controls,name.bottom()+gap,cw,row);
        path=new Rect(controls,source.bottom()+gap,cw,row);
        browse=new Rect(controls,path.bottom()+gap,cw,row);
        variant=new Rect(controls,browse.bottom()+gap,cw,row);
        apply=new Rect(controls,variant.bottom()+gap,(cw-6)/2,row);
        reset=new Rect(apply.right()+6,apply.y(),cw-apply.width()-6,row);
        back=new Rect(x+8,y+h-24,previewWidth-12,18);
    }
}
