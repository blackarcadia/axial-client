package com.axial.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Region-scaled and tinted GUI texture blits on the original 1.21 API. */
public final class GuiTextures {
    private GuiTextures() {}
    public static void quad(DrawContext context,Identifier texture,int left,int top,int right,int bottom,float u0,float u1,float v0,float v1) {
        context.draw();var previous=RenderSystem.getShader();
        RenderSystem.enableBlend();RenderSystem.setShader(net.minecraft.client.render.GameRenderer::getPositionTexProgram);RenderSystem.setShaderTexture(0,texture);
        var matrix=context.getMatrices().peek().getPositionMatrix();
        var buffer=net.minecraft.client.render.Tessellator.getInstance().begin(net.minecraft.client.render.VertexFormat.DrawMode.QUADS,net.minecraft.client.render.VertexFormats.POSITION_TEXTURE);
        buffer.vertex(matrix,left,top,0).texture(u0,v0);buffer.vertex(matrix,left,bottom,0).texture(u0,v1);
        buffer.vertex(matrix,right,bottom,0).texture(u1,v1);buffer.vertex(matrix,right,top,0).texture(u1,v0);
        try{net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(buffer.end());}finally{if(previous!=null)RenderSystem.setShader(()->previous);}
    }
    public static void draw(DrawContext context,Identifier texture,int x,int y,float u,float v,int width,int height,int textureWidth,int textureHeight) {
        draw(context,texture,x,y,u,v,width,height,width,height,textureWidth,textureHeight,0xFFFFFFFF);
    }
    public static void draw(DrawContext context,Identifier texture,int x,int y,float u,float v,int width,int height,int textureWidth,int textureHeight,int color) {
        draw(context,texture,x,y,u,v,width,height,width,height,textureWidth,textureHeight,color);
    }
    public static void draw(DrawContext context,Identifier texture,int x,int y,float u,float v,int width,int height,int regionWidth,int regionHeight,int textureWidth,int textureHeight) {
        draw(context,texture,x,y,u,v,width,height,regionWidth,regionHeight,textureWidth,textureHeight,0xFFFFFFFF);
    }
    public static void draw(DrawContext context,Identifier texture,int x,int y,float u,float v,int width,int height,int regionWidth,int regionHeight,int textureWidth,int textureHeight,int color) {
        context.draw();
        float[] previous=RenderSystem.getShaderColor().clone();
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(((color>>>16)&255)/255f,((color>>>8)&255)/255f,(color&255)/255f,(color>>>24)/255f);
        try {context.drawTexture(texture,x,y,width,height,u,v,regionWidth,regionHeight,textureWidth,textureHeight);}
        finally {RenderSystem.setShaderColor(previous[0],previous[1],previous[2],previous[3]);}
    }
}
