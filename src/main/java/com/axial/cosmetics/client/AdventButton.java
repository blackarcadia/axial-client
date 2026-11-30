package com.axial.cosmetics.client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.KeyInput;
public final class AdventButton extends ClickableWidget {
    private final UiMotion hover=new UiMotion(0);
    public AdventButton(int width,boolean title){super(Math.max(4,width-(title?238:40)),title?24:12,26,26,ClientMenuText.literal("Advent Calendar"));setTooltip(Tooltip.of(ClientMenuText.literal("12 Days of Axial · Developer Preview")));visible=active=DeveloperAccess.allowed();}
    private void open(){if(DeveloperAccess.allowed()){var c=MinecraftClient.getInstance();c.setScreen(new AdventCalendarScreen(c.currentScreen));}}
    @Override public void onClick(Click click,boolean twice){if(click.button()==0)open();}
    @Override public boolean keyPressed(KeyInput key){if(active&&isFocused()&&(key.key()==257||key.key()==32||key.key()==335)){open();return true;}return super.keyPressed(key);}
    @Override protected void renderWidget(DrawContext c,int mx,int my,float delta){float t=(float)hover.toward(isHovered()||isFocused()?1:0);ModMenuUi.rounded(c,getX(),getY(),width,height,ModMenuUi.mixColor(0xFF211B2A,0xFF4A315F,t));AdventCalendarScreen.gift(c,getX()+13,getY()+15,15,0);}
    @Override protected void appendClickableNarrations(NarrationMessageBuilder b){appendDefaultNarrations(b);}
}
