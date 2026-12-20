package com.axial.cosmetics.client;

import com.axial.cosmetics.AxialCosmetics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Replay Mod uses its own widget library rather than vanilla PressableWidget. */
public final class ReplayMenuTheme {
    private static final Identifier BUTTON=AxialCosmetics.id("textures/gui/buttons/packbutton2.png");
    private static final FontDescription.Resource FONT=new FontDescription.Resource(Identifier.fromNamespaceAndPath("axialutils","ui_clean"));
    private static final String GUI="com.replaymod.lib.de.johni0702.minecraft.gui.";
    private ReplayMenuTheme() {}
    public static boolean replayScreen(Screen screen){return screen!=null&&screen.getClass().getName().equals(GUI+"container.AbstractGuiScreen$MinecraftGuiScreen");}
    public static boolean background(Screen screen,GuiGraphicsExtractor context) {
        if(!replayScreen(screen))return false;
        MenuBackgroundRenderer.draw(context,screen);return true;
    }
    public static boolean button(Object button,Object renderer,Object size,Object info) {
        var client=Minecraft.getInstance();if(!replayScreen(client.gui.screen()))return false;
        try {
            var api=Class.forName(GUI+"GuiRenderer");var dimensions=Class.forName(GUI+"utils.lwjgl.ReadableDimension");var points=Class.forName(GUI+"utils.lwjgl.ReadablePoint");
            var buttons=Class.forName(GUI+"element.AbstractGuiButton");var renderInfo=Class.forName(GUI+"RenderInfo");
            // Texture/icon buttons (play/pause, folders, etc.) retain their original symbols.
            if(buttons.getMethod("getTexture").invoke(button)!=null)return false;
            var label=(String)buttons.getMethod("getLabel").invoke(button);if(label==null||label.isEmpty())return false;
            int w=(int)dimensions.getMethod("getWidth").invoke(size),h=(int)dimensions.getMethod("getHeight").invoke(size);
            var offset=api.getMethod("getOpenGlOffset").invoke(renderer);int x=(int)points.getMethod("getX").invoke(offset),y=(int)points.getMethod("getY").invoke(offset);
            var context=(GuiGraphicsExtractor)api.getMethod("getContext").invoke(renderer);
            boolean enabled=(boolean)buttons.getMethod("isEnabled").invoke(button);
            int mx=renderInfo.getField("mouseX").getInt(info),my=renderInfo.getField("mouseY").getInt(info);
            boolean hovered=enabled&&mx>=0&&my>=0&&mx<w&&my<h;
            context.blit(RenderPipelines.GUI_TEXTURED,BUTTON,x,y,0f,0f,w,h,200,20,200,20,enabled?0xFFFFFFFF:0xFF808080);
            if(hovered)context.fill(x,y,x+w,y+h,0x22000000);
            Component text=Component.literal(label).withStyle(style->style.withFont(FONT));
            context.centeredText(client.font,text,x+w/2,y+(h-8)/2,enabled?0xFFFFFFFF:0xFFA0A0A0);
            return true;
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Replay Mod button API changed",ex);}
    }
}
