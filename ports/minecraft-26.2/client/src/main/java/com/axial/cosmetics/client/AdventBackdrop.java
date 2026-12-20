package com.axial.cosmetics.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Slow diagonal texture motion; a full tile wraps without a visible reset. */
final class AdventBackdrop {
    static final int TILE=128,BACKGROUND=0xFF123126;
    static final double LOOP_SECONDS=30;
    private static final Identifier TREES=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/gui/advent/trees.png");
    private AdventBackdrop() {}
    static float phase(double seconds){return (float)(((seconds%LOOP_SECONDS+LOOP_SECONDS)%LOOP_SECONDS)*TILE/LOOP_SECONDS);}
    static void render(GuiGraphicsExtractor c,int width,int height,double seconds){
        c.fill(0,0,width,height,BACKGROUND);
        float offset=phase(seconds);c.pose().pushMatrix();
        try{
            c.pose().translate(offset,-offset);
            for(int y=-TILE;y<height+TILE;y+=TILE)for(int x=-TILE;x<width+TILE;x+=TILE)
                c.blit(RenderPipelines.GUI_TEXTURED,TREES,x,y,0,0,TILE,TILE,TILE,TILE,0xFFFFFFFF);
        }finally{c.pose().popMatrix();}
    }
}
