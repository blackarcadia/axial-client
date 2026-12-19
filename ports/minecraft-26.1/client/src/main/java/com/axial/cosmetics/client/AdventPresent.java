package com.axial.cosmetics.client;

import static com.axial.cosmetics.client.ModMenuUi.tint;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Matched transparent box/lid sprites: the box stays put while the lid flies away. */
final class AdventPresent {
    static final Identifier TEXTURE=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/gui/advent/present_layers.png");
    static final int TEXTURE_WIDTH=1855,TEXTURE_HEIGHT=848,SPLIT=928;
    enum Variant {
        RED("present_layers"), PURPLE("present_purple_layers"), YELLOW("present_yellow_layers");
        final Identifier texture;
        Variant(String name){texture=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/gui/advent/"+name+".png");}
    }
    static Variant forDay(int day){return day==12?Variant.YELLOW:day%3==0?Variant.PURPLE:Variant.RED;}
    private AdventPresent() {}
    static void draw(GuiGraphicsExtractor c,int x,int y,int height,float open){
        draw(c,x,y,height,open,1);
    }
    static void draw(GuiGraphicsExtractor c,int x,int y,int height,float open,int day){
        var texture=forDay(day).texture;
        int width=Math.round(height*SPLIT/(float)TEXTURE_HEIGHT);
        layer(c,texture,0,x-width/2,y-height/2,width,height,0xFFFFFFFF);
        float alpha=AdventMotion.lidOpacity(open);
        if(alpha<=0)return;
        c.pose().pushMatrix();
        try {
            c.pose().translate(x+AdventMotion.lidDrift(open)*height,y-height*.25f+height*.035f+AdventMotion.lidRise(open)*height);
            c.pose().rotate(AdventMotion.lidRotation(open));
            layer(c,texture,1,-width/2,-Math.round(height*.25f),width,height,(Math.round(alpha*255)<<24)|0xFFFFFF);
        }finally{c.pose().popMatrix();}
    }
    private static void layer(GuiGraphicsExtractor c,Identifier texture,int part,int x,int y,int w,int h,int color){
        c.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,part==0?0:SPLIT,0,w,h,
                part==0?SPLIT:TEXTURE_WIDTH-SPLIT,TEXTURE_HEIGHT,TEXTURE_WIDTH,TEXTURE_HEIGHT,tint(color));
    }
}
