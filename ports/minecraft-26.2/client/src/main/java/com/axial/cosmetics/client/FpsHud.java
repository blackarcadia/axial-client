package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class FpsHud {
    private FpsHud(){}
    public static void render(GuiGraphicsExtractor context){
        var client=Minecraft.getInstance();
        if(!PerformanceConfig.displayFps()||client.player==null||client.gui.hud.isHidden())return;
        context.text(client.font,client.getFps()+" FPS",8,8,ChromaColor.resolve(PerformanceConfig.fpsColor()),true);
    }
}
