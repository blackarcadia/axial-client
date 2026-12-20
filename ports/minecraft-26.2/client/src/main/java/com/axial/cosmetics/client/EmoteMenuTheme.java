package com.axial.cosmetics.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Shared menu colours only: wheel textures, hit regions and emote actions stay intact. */
public final class EmoteMenuTheme {
    public static final int PANEL=ModMenuUi.PANEL,FIELD=ModMenuUi.FIELD,LINE=ModMenuUi.LINE;
    public static final int BORDER=ModMenuUi.PANEL_BORDER,BRAND=ModMenuUi.BRAND,INK=ModMenuUi.INK,MUTED=ModMenuUi.MUTED;
    public static final int HOVER=ModMenuUi.HOVER,HOVER_LINE=ModMenuUi.HOVER_LINE,SELECTED=ModMenuUi.SELECTED;
    public static final RenderPipeline WHEEL=RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("axial_cosmetics","pipeline/emote_palette"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("axial_cosmetics","core/emote_palette")).build());
    private static final FontDescription.Resource UI_FONT=new FontDescription.Resource(Identifier.fromNamespaceAndPath("axialutils","ui_clean"));
    private EmoteMenuTheme(){}
    public static void initialize(){} // Register the pipeline before the shader resource reload.
    public static void button(GuiGraphicsExtractor context,AbstractWidget button,Font renderer){
        boolean hover=button.active&&(button.isHovered()||button.isFocused());
        ModMenuUi.frame(context,new ModMenuLayout.Rect(button.getX(),button.getY(),button.getWidth(),button.getHeight()),hover?HOVER_LINE:LINE,hover?HOVER:FIELD);
        Component text=ClientMenuText.literal(button.getMessage().getString()).withStyle(style->style.withFont(UI_FONT));
        context.centeredText(renderer,text,button.getX()+button.getWidth()/2,button.getY()+(button.getHeight()-renderer.lineHeight)/2,button.active?INK:MUTED);
    }
}
