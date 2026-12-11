package com.axial.cosmetics.client;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.text.Text;
import com.axial.cosmetics.mixin.BossBarHudAccessor;

/** Reuses native bar textures/progress and keeps each label with its own draggable bar. */
public final class BossBarsHud {
    public record Entry(int slot,ClientBossBar bar,HudSnap.Box bounds) {}
    private static final BossBarSlots SLOTS=new BossBarSlots();
    private static final List<ClientBossBar> SAMPLES=List.of(sample(1,BossBar.Color.PURPLE,.7f),sample(2,BossBar.Color.BLUE,.45f));
    private BossBarsHud() {}
    private static ClientBossBar sample(int number,BossBar.Color color,float percent){return new ClientBossBar(new UUID(0,number),Text.literal("Boss bar "+number),percent,color,BossBar.Style.PROGRESS,false,false,false);}
    private static BossBarHudAccessor hud(MinecraftClient client){return (BossBarHudAccessor)client.inGameHud.getBossBarHud();}
    public static List<Entry> entries(MinecraftClient client,boolean preview){
        var bars=hud(client).axial$bossBars();var slots=SLOTS.sync(bars.keySet());var result=new ArrayList<Entry>();
        if(bars.isEmpty()&&preview){for(int i=0;i<SAMPLES.size();i++)result.add(entry(client,i,SAMPLES.get(i)));}
        else for(var bar:bars.values())result.add(entry(client,slots.get(bar.getUuid()),bar));
        return List.copyOf(result);
    }
    private static Entry entry(MinecraftClient client,int slot,ClientBossBar bar){
        return new Entry(slot,bar,BossBarHudConfig.bounds(slot,client.textRenderer.getWidth(bar.getName()),client.getWindow().getScaledWidth(),client.getWindow().getScaledHeight()));
    }
    public static void move(int slot,int x,int y){BossBarHudConfig.setPosition(slot,x,y);}
    public static void render(DrawContext context,MinecraftClient client,boolean preview){
        var entries=entries(client,preview);if(entries.isEmpty())return;
        context.createNewRootLayer();
        for(var entry:entries){
            var b=entry.bounds();var bar=entry.bar();
            hud(client).axial$renderBossBar(context,b.x()+(b.width()-182)/2,b.y()+9,bar);
            context.drawTextWithShadow(client.textRenderer,bar.getName(),b.x()+(b.width()-client.textRenderer.getWidth(bar.getName()))/2,b.y(),0xFFFFFFFF);
        }
    }
}
