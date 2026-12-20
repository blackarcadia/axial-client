package com.axial.cosmetics.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Shared wheel palette, registered through 1.21's core shader callback. */
public final class EmoteMenuTheme {
    public static final int PANEL=ModMenuUi.PANEL,FIELD=ModMenuUi.FIELD,LINE=ModMenuUi.LINE;
    public static final int BORDER=ModMenuUi.PANEL_BORDER,BRAND=ModMenuUi.BRAND,INK=ModMenuUi.INK,MUTED=ModMenuUi.MUTED;
    public static final int HOVER=ModMenuUi.HOVER,HOVER_LINE=ModMenuUi.HOVER_LINE,SELECTED=ModMenuUi.SELECTED;
    private static final Identifier UI_FONT=Identifier.of("axialutils","ui_clean");
    private static ShaderProgram palette;
    private EmoteMenuTheme() {}
    public static void initialize(){CoreShaderRegistrationCallback.EVENT.register(context->context.register(Identifier.of("axial_cosmetics","emote_palette"),VertexFormats.POSITION_TEXTURE_COLOR,shader->palette=shader));}
    public static void drawWheel(DrawContext context,Identifier texture,int x,int y,float u,float v,int width,int height,int regionWidth,int regionHeight,int textureWidth,int textureHeight,int color) {
        if(palette==null){com.axial.compat.GuiTextures.draw(context,texture,x,y,u,v,width,height,regionWidth,regionHeight,textureWidth,textureHeight,color);return;}
        context.draw();var previous=RenderSystem.getShader();
        RenderSystem.enableBlend();RenderSystem.setShader(()->palette);RenderSystem.setShaderTexture(0,texture);
        var matrix=context.getMatrices().peek().getPositionMatrix();
        var buffer=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        float u0=u/textureWidth,v0=v/textureHeight,u1=(u+regionWidth)/textureWidth,v1=(v+regionHeight)/textureHeight;
        buffer.vertex(matrix,x,y,0).texture(u0,v0).color(color);
        buffer.vertex(matrix,x,y+height,0).texture(u0,v1).color(color);
        buffer.vertex(matrix,x+width,y+height,0).texture(u1,v1).color(color);
        buffer.vertex(matrix,x+width,y,0).texture(u1,v0).color(color);
        try{BufferRenderer.drawWithGlobalProgram(buffer.end());}finally{if(previous!=null)RenderSystem.setShader(()->previous);}
    }
    public static void button(DrawContext context,ClickableWidget button,TextRenderer renderer){
        boolean hover=button.active&&(button.isHovered()||button.isFocused());
        ModMenuUi.frame(context,new ModMenuLayout.Rect(button.getX(),button.getY(),button.getWidth(),button.getHeight()),hover?HOVER_LINE:LINE,hover?HOVER:FIELD);
        Text text=ClientMenuText.literal(button.getMessage().getString()).styled(style->style.withFont(UI_FONT));
        context.drawCenteredTextWithShadow(renderer,text,button.getX()+button.getWidth()/2,button.getY()+(button.getHeight()-renderer.fontHeight)/2,button.active?INK:MUTED);
    }
}
