package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public final class AdventButton extends AbstractWidget {
    private final UiMotion hover=new UiMotion(0);
    private final int screenWidth;
    private int captionTextWidth=90;
    private float expansion;
    public AdventButton(int screenWidth){
        super(Math.max(4,screenWidth-238),24,26,26,UiTypography.text("2026 ADVENT CALENDAR",1,false));
        this.screenWidth=screenWidth;visible=active=AdventAccess.allowed();
    }
    private Rect caption(){return AdventHoverLayout.caption(getX(),getY(),screenWidth,captionTextWidth,expansion);}
    private boolean contains(double x,double y){
        if(x>=getX()&&x<getX()+width&&y>=getY()&&y<getY()+height)return true;
        var box=caption();
        return expansion>.05f&&(AdventHoverLayout.inside(box,x,y)
                ||x>=getX()&&x<getX()+width&&y>=getY()+height&&y<box.y());
    }
    private void open(){if(AdventAccess.allowed()){var c=Minecraft.getInstance();c.gui.setScreen(new AdventCalendarScreen(c.gui.screen()));}}
    @Override public void onClick(MouseButtonEvent click,boolean twice){if(click.button()==0)open();}
    @Override public boolean isMouseOver(double x,double y){return visible&&active&&contains(x,y);}
    @Override public boolean mouseClicked(MouseButtonEvent click,boolean twice){
        if(click.button()!=0||!isMouseOver(click.x(),click.y()))return false;
        playDownSound(Minecraft.getInstance().getSoundManager());open();return true;
    }
    @Override public boolean keyPressed(KeyEvent key){if(active&&isFocused()&&(key.key()==257||key.key()==32||key.key()==335)){open();return true;}return super.keyPressed(key);}
    @Override protected void extractWidgetRenderState(GuiGraphicsExtractor c,int mx,int my,float delta){
        var font=Minecraft.getInstance().font;
        captionTextWidth=UiTypography.width(font,"ADVENT CALENDAR",.8f,true);
        expansion=(float)hover.toward(contains(mx,my)||isFocused()?1:0);
        var box=caption();
        if(box.height()>0){
            // Extend downward rather than painting over Replay Viewer or the music slider.
            ModMenuUi.rounded(c,box.x(),box.y(),box.width(),box.height(),0xFF173E2C);
            c.fill(getX(),getY()+21,getX()+width,Math.min(box.bottom(),box.y()+8),0xFF173E2C);
            c.enableScissor(box.x(),box.y(),box.right(),box.bottom());
            float previous=ModMenuUi.opacity(expansion);
            try{
                var year=UiTypography.text("2026",.75f,true);
                var label=UiTypography.text("ADVENT CALENDAR",.8f,true);
                c.text(font,year,box.x()+(box.width()-font.width(year))/2,box.y()+6,ModMenuUi.tint(0xFFE4BF72),false);
                c.text(font,label,box.x()+(box.width()-font.width(label))/2,box.y()+18,ModMenuUi.tint(0xFFFFF1D6),false);
            }finally{ModMenuUi.opacity(previous);c.disableScissor();}
        }
        ModMenuUi.rounded(c,getX(),getY(),width,height,ModMenuUi.mixColor(0xFF173126,0xFF173E2C,expansion));
        AdventCalendarScreen.gift(c,getX()+13,getY()+13,23,0);
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput b){defaultButtonNarrationText(b);}
}
