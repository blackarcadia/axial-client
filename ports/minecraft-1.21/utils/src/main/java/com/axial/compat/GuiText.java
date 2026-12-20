package com.axial.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class GuiText {
    private GuiText() {}
    public static void text(DrawContext context,Text text,int left,int right,int top,int bottom) {
        var font=MinecraftClient.getInstance().textRenderer;
        context.drawTextWithShadow(font,text,(left+right-font.getWidth(text))/2,(top+bottom-font.fontHeight)/2,0xFFFFFFFF);
    }
    public static void marquee(DrawContext context,Text text,int start,int left,int right,int top,int bottom) {
        var font=MinecraftClient.getInstance().textRenderer;int overflow=Math.max(0,font.getWidth(text)-(right-left));
        double progress=.5-.5*Math.cos((System.nanoTime()/1_000_000_000d)%6/6*Math.PI*2);
        context.enableScissor(left,top,right,bottom);
        try {context.drawTextWithShadow(font,text,start-(int)(overflow*progress),(top+bottom-font.fontHeight)/2,0xFFFFFFFF);}
        finally {context.disableScissor();}
    }
}
