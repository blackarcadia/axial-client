package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class FpsHud {
    private FpsHud(){}
    public static HudSnap.Box bounds(Minecraft client){
        int width=client.font.width(client.getFps()+" FPS")+1,height=client.font.lineHeight+1;
        return new HudSnap.Box(PerformanceConfig.fpsX(client.getWindow().getGuiScaledWidth(),width),
                PerformanceConfig.fpsY(client.getWindow().getGuiScaledHeight(),height),width,height);
    }
    public static void render(GuiGraphicsExtractor context){
        var client=Minecraft.getInstance();
        if(!PerformanceConfig.displayFps()||client.player==null||client.gui.hud.isHidden())return;
        // The editor redraws FPS above its blur alongside its selection border.
        if(client.gui.screen() instanceof HudEditorAccess)return;
        draw(context,client);
    }
    public static void preview(GuiGraphicsExtractor context,Minecraft client){
        if(PerformanceConfig.displayFps())draw(context,client);
    }
    private static void draw(GuiGraphicsExtractor context,Minecraft client){
        var bounds=bounds(client);
        context.text(client.font,client.getFps()+" FPS",bounds.x(),bounds.y(),ChromaColor.resolve(PerformanceConfig.fpsColor()),true);
    }
}
