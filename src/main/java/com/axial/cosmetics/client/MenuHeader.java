package com.axial.cosmetics.client;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** Shared menu branding. The quick bar deliberately retains its independent logo. */
public final class MenuHeader {
    private static final Identifier MARK=Identifier.of("axial_cosmetics","textures/gui/branding/menu_mark.png");
    private static final Identifier WORDMARK=Identifier.of("axial_cosmetics","textures/gui/branding/text_logo.png");
    private MenuHeader(){}
    public static void draw(DrawContext c,TextRenderer font,int x,int y,int width,int height,String context){
        draw(c,font,new Rect(x,y,Math.max(1,width),Math.max(1,height)),context);
    }
    static void draw(DrawContext c,TextRenderer font,Rect area,String context){
        if(area.width()<12||area.height()<8)return;
        var layout=new MenuHeaderLayout(area);var mark=layout.mark;
        c.drawTexture(RenderPipelines.GUI_TEXTURED,MARK,mark.x(),mark.y(),101,23,mark.width(),mark.height(),317,276,512,302,tint(0xFFFFFFFF));
        int brandWidth=Math.min(layout.textWidth,56);
        int brandHeight=Math.max(1,brandWidth*170/529);
        if(brandWidth>0) c.drawTexture(RenderPipelines.GUI_TEXTURED,WORDMARK,layout.textX,layout.textY(brandHeight),247,3,brandWidth,brandHeight,529,170,1024,173,tint(0xFFFFFFFF));
        int remaining=area.right()-(layout.textX+brandWidth+16);
        if(!context.isBlank()&&remaining>=24){
            int measured=Math.min(remaining,UiTypography.width(font,context,.8f,false));
            label(c,font,context,area.right()-measured,layout.textY(8),MUTED,.8f,remaining,false);
        }
    }
}
