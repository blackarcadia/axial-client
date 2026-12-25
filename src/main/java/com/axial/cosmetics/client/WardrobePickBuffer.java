package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import java.awt.image.BufferedImage;
import java.util.Arrays;

/** A small depth buffer for preview picking and visible cosmetic silhouettes. No GPU readback. */
final class WardrobePickBuffer {
    record Vertex(float x,float y,float depth,float u,float v) {}
    interface Span {void draw(int x,int y,int width);}
    private Rect bounds=new Rect(0,0,1,1);
    private int width,height;
    private float pixelSize;
    private float[] depth=new float[0];
    private WardrobeItem[] owners=new WardrobeItem[0];

    void begin(Rect bounds) {
        this.bounds=bounds;
        pixelSize=Math.max(1,Math.max(bounds.width(),bounds.height())/256f);
        width=Math.max(1,(int)Math.ceil(bounds.width()/pixelSize));
        height=Math.max(1,(int)Math.ceil(bounds.height()/pixelSize));
        if(depth.length!=width*height){depth=new float[width*height];owners=new WardrobeItem[width*height];}
        Arrays.fill(depth,Float.NEGATIVE_INFINITY);Arrays.fill(owners,null);
    }
    void triangle(WardrobeItem owner,Vertex a,Vertex b,Vertex c,BufferedImage texture) {
        float area=edge(a,b,c.x,c.y);if(Math.abs(area)<.00001f)return;
        int left=Math.max(0,(int)Math.floor((Math.min(a.x,Math.min(b.x,c.x))-bounds.x())/pixelSize));
        int right=Math.min(width-1,(int)Math.ceil((Math.max(a.x,Math.max(b.x,c.x))-bounds.x())/pixelSize));
        int top=Math.max(0,(int)Math.floor((Math.min(a.y,Math.min(b.y,c.y))-bounds.y())/pixelSize));
        int bottom=Math.min(height-1,(int)Math.ceil((Math.max(a.y,Math.max(b.y,c.y))-bounds.y())/pixelSize));
        for(int y=top;y<=bottom;y++)for(int x=left;x<=right;x++) {
            float px=bounds.x()+(x+.5f)*pixelSize,py=bounds.y()+(y+.5f)*pixelSize;
            float wa=edge(b,c,px,py)/area,wb=edge(c,a,px,py)/area,wc=1-wa-wb;
            if(wa<-.0001f||wb<-.0001f||wc<-.0001f)continue;
            int index=y*width+x;float z=wa*a.depth+wb*b.depth+wc*c.depth;
            if(z<depth[index])continue;
            if(texture!=null) {
                int tx=Math.clamp((int)((wa*a.u+wb*b.u+wc*c.u)*texture.getWidth()),0,texture.getWidth()-1);
                int ty=Math.clamp((int)((wa*a.v+wb*b.v+wc*c.v)*texture.getHeight()),0,texture.getHeight()-1);
                if((texture.getRGB(tx,ty)>>>24)<32)continue;
            }
            depth[index]=z;owners[index]=owner;
        }
    }
    private static float edge(Vertex a,Vertex b,float x,float y){return (b.x-a.x)*(y-a.y)-(b.y-a.y)*(x-a.x);}
    WardrobeItem pick(double x,double y) {
        if(!bounds.contains(x,y))return null;
        int px=Math.clamp((int)((x-bounds.x())/pixelSize),0,width-1),py=Math.clamp((int)((y-bounds.y())/pixelSize),0,height-1);
        return owners[py*width+px];
    }
    void outline(WardrobeItem item,Span span) {
        if(item==null)return;
        for(int y=0;y<height;y++) {
            int start=-1;
            for(int x=0;x<=width;x++) {
                boolean edge=x<width&&item.equals(owners[y*width+x])&&
                        (x==0||y==0||x==width-1||y==height-1||!item.equals(owners[y*width+x-1])||
                        !item.equals(owners[y*width+x+1])||!item.equals(owners[(y-1)*width+x])||!item.equals(owners[(y+1)*width+x]));
                if(edge&&start<0)start=x;
                if(!edge&&start>=0) {
                    int left=bounds.x()+(int)Math.floor(start*pixelSize),right=bounds.x()+(int)Math.ceil(x*pixelSize);
                    int top=bounds.y()+(int)Math.floor(y*pixelSize),bottom=bounds.y()+(int)Math.ceil((y+1)*pixelSize);
                    for(int row=top;row<Math.min(bottom,bounds.bottom());row++)span.draw(left,row,Math.min(right,bounds.right())-left);
                    start=-1;
                }
            }
        }
    }
}
