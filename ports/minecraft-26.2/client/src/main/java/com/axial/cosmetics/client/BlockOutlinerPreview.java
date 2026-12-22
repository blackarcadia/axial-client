package com.axial.cosmetics.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** One block-shaped icon and settings preview using the configured colour and line width. */
final class BlockOutlinerPreview {
    private static final int[][] POINTS={{4,8},{12,3},{20,8},{12,13},{4,17},{12,12},{20,17},{12,22}};
    private static final int[][] EDGES={{0,1},{1,2},{2,3},{3,0},{4,5},{5,6},{6,7},{7,4},{0,4},{1,5},{2,6},{3,7}};
    static void icon(GuiGraphicsExtractor context,int x,int y,int width,int height,int color){cube(context,x,y,width,height,color,Math.max(1,Math.min(width,height)/24));}
    static void draw(GuiGraphicsExtractor context,ModMenuLayout.Rect area){
        int size=Math.max(24,Math.min(area.width()-12,area.height()-28));
        int x=area.x()+(area.width()-size)/2,y=area.y()+3;
        context.fill(x,y,x+size,y+size,0xFF748077);
        cube(context,x,y,size,size,BlockOutlinerConfig.renderColor(0xFF000000),Math.max(1,Math.round(BlockOutlinerConfig.renderThickness(2))));
        ModMenuUi.label(context,net.minecraft.client.Minecraft.getInstance().font,BlockOutlinerConfig.enabled()?"CUSTOM OUTLINE":"MINECRAFT DEFAULT",area.x()+4,area.bottom()-13,ModMenuUi.MUTED,.75f,area.width()-8,false);
    }
    private static void cube(GuiGraphicsExtractor context,int x,int y,int width,int height,int color,int thickness){
        for(var edge:EDGES){var a=POINTS[edge[0]];var b=POINTS[edge[1]];
            int x0=x+a[0]*width/24,y0=y+a[1]*height/24,x1=x+b[0]*width/24,y1=y+b[1]*height/24;
            int steps=Math.max(Math.abs(x1-x0),Math.abs(y1-y0));
            for(int i=0;i<=steps;i++){
                int px=steps==0?x0:x0+(x1-x0)*i/steps,py=steps==0?y0:y0+(y1-y0)*i/steps;
                context.fill(px-thickness/2,py-thickness/2,px+(thickness+1)/2,py+(thickness+1)/2,color);
            }
        }
    }
}
