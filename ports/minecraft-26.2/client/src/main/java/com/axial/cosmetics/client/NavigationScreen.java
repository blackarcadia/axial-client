package com.axial.cosmetics.client;

import org.axial.axialutils.client.AxialUiTheme;
import static com.axial.cosmetics.client.ModMenuUi.*;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;

/** Shared charcoal controls and purple branding for navigation screens. */
abstract class NavigationScreen extends Screen {
    protected final Screen parent;
    protected String error="";
    NavigationScreen(String title,Screen parent){super(copy(title,1,true));this.parent=parent;}
    static Component copy(String value,float size,boolean bold){return ClientMenuText.literal(value).withStyle(s->s.withFont(new FontDescription.Resource(UiTypography.font(size,bold))));}
    static void line(GuiGraphicsExtractor c,Font font,String value,int x,int y,int color,float size,int width,boolean bold) {
        if(width<=0)return;
        String trimmed=font.substrByWidth(copy(value,size,bold),width).getString();c.text(font,copy(trimmed,size,bold),x,y,color,false);
    }
    protected void line(GuiGraphicsExtractor c,String value,int x,int y,int color,float size,int width,boolean bold){line(c,font,value,x,y,color,size,width,bold);}
    protected NavButton button(String label,Rect r,Runnable action){return addRenderableWidget(new NavButton(label,r,action));}
    protected EditBox field(String title,String value,Rect r,int length) {
        var field=new EditBox(font,r.x()+7,r.y()+7,r.width()-14,12,copy(title,1,false));
        field.setMaxLength(length);field.setValue(value);field.setBordered(false);field.setTextShadow(false);
        field.setTextColor(INK);field.setHint(copy(title,.85f,false));field.addFormatter((v,i)->copy(v,.85f,false).getVisualOrderText());
        return addRenderableWidget(field);
    }
    protected void inputFrame(GuiGraphicsExtractor c,EditBox field,Rect r){frame(c,r,field.isFocused()?BRAND:LINE,FIELD);}
    protected void attempt(Runnable action){try{action.run();error="";}catch(RuntimeException ex){error=ex.getMessage()==null?"Could not save. Try again.":ex.getMessage();org.slf4j.LoggerFactory.getLogger(getClass()).warn("Navigation action failed",ex);}}
    protected void heading(GuiGraphicsExtractor c,Rect panel,String title,String subtitle) {
        frame(c,panel,PANEL_BORDER,PANEL);
        MenuHeader.draw(c,font,new Rect(panel.x()+12,panel.y()+3,panel.width()-24,panel.height()<230?26:34),title);
        if(!subtitle.isEmpty()&&panel.height()>=230)line(c,subtitle,panel.x()+16,panel.y()+43,MUTED,.8f,panel.width()-32,false);
    }
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
    protected class NavButton extends AnimatedMenuButton {
        String label;
        boolean selected,primary,danger,toggle;
        NavButton(String label,Rect r,Runnable action){super(r.x(),r.y(),r.width(),r.height(),copy(label,.85f,false),b->attempt(action),DEFAULT_NARRATION);this.label=label;}
        void label(String value){label=value;setMessage(copy(value,.85f,false));}
        @Override public void playDownSound(SoundManager sounds){AxialUiTheme.playButtonClickSound();}
        @Override protected void drawContents(GuiGraphicsExtractor c,int mx,int my,float dt) {
            boolean hover=active&&(isHovered()||isFocused());
            frame(c,new Rect(getX(),getY(),width,height),selected?BRAND:!toggle&&hover?HOVER_LINE:LINE,
                    !active?SURFACE:hover?HOVER:primary?SELECTED:FIELD);
            int color=!active?MUTED:danger?RED:selected?BRAND:INK;
            int w=font.width(copy(label,.85f,false));
            line(c,label,getX()+Math.max(5,(width-w)/2),getY()+(height-8)/2,color,.85f,width-10,false);
        }
    }
}
