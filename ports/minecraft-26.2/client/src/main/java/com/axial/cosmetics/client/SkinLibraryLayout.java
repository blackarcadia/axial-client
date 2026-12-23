package com.axial.cosmetics.client;

final class SkinLibraryLayout {
    record Rect(int x,int y,int width,int height){int right(){return x+width;}int bottom(){return y+height;}}
    final Rect panel,grid,upload,username,back,previous,next,status;
    final int columns,rows,pageSize;
    SkinLibraryLayout(int width,int height){
        int w=Math.min(800,width-16),h=Math.min(480,height-12),x=(width-w)/2,y=(height-h)/2;
        panel=new Rect(x,y,w,h);int bh=h<200?16:20;
        int actionWidth=(w-22)/2;
        upload=new Rect(x+8,y+32,actionWidth,bh);
        username=new Rect(upload.right()+6,upload.y(),w-16-actionWidth-6,bh);
        grid=new Rect(x+8,y+58,w-16,h-90);
        columns=Math.max(1,Math.min(5,grid.width()/128));rows=Math.max(1,Math.min(2,grid.height()/150));pageSize=columns*rows;
        back=new Rect(x+8,y+h-24,Math.min(70,w/4),18);
        previous=new Rect(x+w-52,y+h-24,20,18);next=new Rect(x+w-28,y+h-24,20,18);
        status=new Rect(back.right()+6,back.y()+4,Math.max(1,previous.x()-back.right()-12),12);
    }
    Rect card(int index){int w=grid.width()/columns,h=grid.height()/rows;return new Rect(grid.x()+(index%columns)*w,grid.y()+(index/columns)*h,w-6,h-6);}
    Rect preview(Rect card){return new Rect(card.x()+4,card.y()+3,card.width()-8,Math.max(8,card.height()-46));}
    Rect use(Rect card){return new Rect(card.x()+5,card.bottom()-21,Math.max(1,card.width()-32),16);}
    Rect more(Rect card){return new Rect(card.right()-23,card.bottom()-21,18,16);}
    Rect popup(Rect card,int count){int h=count*20+4;return new Rect(Math.max(panel.x()+8,card.right()-110),Math.max(grid.y(),Math.min(card.bottom()-20,grid.bottom()-h)),106,h);}
}
