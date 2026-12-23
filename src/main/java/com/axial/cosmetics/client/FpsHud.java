package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class FpsHud {
    private FpsHud(){}
    public static HudSnap.Box bounds(MinecraftClient client){
        int width=client.textRenderer.getWidth(client.getCurrentFps()+" FPS")+1,height=client.textRenderer.fontHeight+1;
        return new HudSnap.Box(PerformanceConfig.fpsX(client.getWindow().getScaledWidth(),width),
                PerformanceConfig.fpsY(client.getWindow().getScaledHeight(),height),width,height);
    }
    public static void render(DrawContext context){
        var client=MinecraftClient.getInstance();
        if(!PerformanceConfig.displayFps()||client.player==null||client.options.hudHidden)return;
        // The editor redraws FPS above its blur alongside its selection border.
        if(client.currentScreen instanceof HudEditorAccess)return;
        draw(context,client);
    }
    public static void preview(DrawContext context,MinecraftClient client){
        if(PerformanceConfig.displayFps())draw(context,client);
    }
    private static void draw(DrawContext context,MinecraftClient client){
        var bounds=bounds(client);
        context.drawText(client.textRenderer,client.getCurrentFps()+" FPS",bounds.x(),bounds.y(),ChromaColor.resolve(PerformanceConfig.fpsColor()),true);
    }
}
