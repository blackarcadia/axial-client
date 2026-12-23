package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** Account-manager button styling for every skin-library and skin-editor action. */
public final class SkinMenuButton extends AnimatedMenuButton {
    private final Tone tone;
    private enum Tone { PRIMARY, OUTLINE, DANGER, SELECTED, MORE }
    SkinMenuButton(int x,int y,int width,int height,String label,Runnable action){
        super(x,y,width,height,UiTypography.text(label,1,false),ignored->action.run(),DEFAULT_NARRATION_SUPPLIER);
        tone=switch(label){
            case "+ New skin","Upload Skin","Import from username","Save current","Use","Save","Save & Use","Fetch skin" -> Tone.PRIMARY;
            case "Delete","Confirm delete","Reset to default","Confirm reset" -> Tone.DANGER;
            case "In use" -> Tone.SELECTED;
            case "..." -> Tone.MORE;
            default -> Tone.OUTLINE;
        };
    }
    @Override protected void drawContents(DrawContext context,int mouseX,int mouseY,float delta){
        boolean hovered=active&&(isHovered()||isFocused());
        boolean primary=tone==Tone.PRIMARY,selected=tone==Tone.SELECTED,danger=tone==Tone.DANGER;
        int border=selected?GREEN:!active?LINE:primary?GREEN:danger?RED:hovered?HOVER_LINE:LINE;
        int fill=selected?0xFF193426:!active?SURFACE:primary?(hovered?0xFF6FE298:GREEN):hovered?HOVER:FIELD;
        ModMenuUi.frame(context,new ModMenuLayout.Rect(getX(),getY(),getWidth(),getHeight()),border,fill);
        int foreground=selected?GREEN:!active?MUTED:primary?0xFF14171B:danger?RED:INK;
        if(tone==Tone.MORE){
            int cx=getX()+getWidth()/2,cy=getY()+getHeight()/2;
            for(int offset:new int[]{-4,0,4})ModMenuUi.circle(context,cx+offset-1,cy-1,2,foreground);
            return;
        }
        var renderer=MinecraftClient.getInstance().textRenderer;
        float scale=getHeight()<20?.85f:1f;
        var label=UiTypography.text(getMessage().getString(),scale,false);
        String visible=renderer.trimToWidth(label,Math.max(1,getWidth()-10)).getString();
        var text=UiTypography.text(visible,scale,false);
        context.drawText(renderer,text,getX()+(getWidth()-renderer.getWidth(text))/2,getY()+(getHeight()-renderer.fontHeight)/2,foreground,false);
    }
}
