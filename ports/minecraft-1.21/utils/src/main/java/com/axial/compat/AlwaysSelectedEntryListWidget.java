package com.axial.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Bridges Emotecraft's content rectangles to 1.21's row-based list callbacks. */
public abstract class AlwaysSelectedEntryListWidget<E extends AlwaysSelectedEntryListWidget.Entry<E>> extends net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget<E> {
    protected AlwaysSelectedEntryListWidget(MinecraftClient client,int width,int height,int y,int rowHeight){super(client,width,height,y,rowHeight);}
    public void setScrollY(double amount){setScrollAmount(amount);}
    public boolean overflows(){return getMaxScroll()>0;}
    public void position(int width,int height,int x,int y){setDimensionsAndPosition(width,height,x,y);refreshScroll();}
    @Override protected void renderEntry(DrawContext context,int mouseX,int mouseY,float delta,int index,int x,int y,int width,int height) {
        getEntry(index).bounds(x,y,width,height);
        super.renderEntry(context,mouseX,mouseY,delta,index,x,y,width,height);
    }
    @Override protected void drawSelectionHighlight(DrawContext context,int y,int width,int height,int outerColor,int innerColor) {
        E entry=getSelectedOrNull();
        if(entry==null)super.drawSelectionHighlight(context,y,width,height,outerColor,innerColor);
        else renderSelection(context,entry,outerColor);
    }
    protected void renderSelection(DrawContext context,E entry,int color){drawSelectionHighlight(context,entry,color);}
    protected final void drawSelectionHighlight(DrawContext context,E entry,int color){super.drawSelectionHighlight(context,entry.getY(),entry.getWidth(),entry.getHeight(),color,0xFF000000);}
    public abstract static class Entry<E extends Entry<E>> extends net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget.Entry<E> {
        private int x,y,width,height;
        public final void bounds(int x,int y,int width,int height){this.x=x;this.y=y;this.width=width;this.height=height;}
        public final int getX(){return x;} public final int getY(){return y;}
        public final int getWidth(){return width;} public final int getHeight(){return height;}
        public final int getContentX(){return x;} public final int getContentY(){return y;}
        public final int getContentRightEnd(){return x+width;} public final int getContentBottomEnd(){return y+height;}
        @Override public final void render(DrawContext context,int index,int y,int x,int width,int height,int mouseX,int mouseY,boolean hovered,float delta) {
            bounds(x,y,width,height);render(context,mouseX,mouseY,hovered,delta);
        }
        public abstract void render(DrawContext context,int mouseX,int mouseY,boolean hovered,float delta);
    }
}
