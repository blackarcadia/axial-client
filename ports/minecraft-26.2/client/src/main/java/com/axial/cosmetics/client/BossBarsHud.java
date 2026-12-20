package com.axial.cosmetics.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import com.axial.cosmetics.mixin.BossBarHudAccessor;

/** Reuses native bar textures/progress and keeps each label with its own draggable bar. */
public final class BossBarsHud {
    public record Entry(int slot,LerpingBossEvent bar,HudSnap.Box bounds) {}
    private static final BossBarSlots SLOTS=new BossBarSlots();
    private static final List<LerpingBossEvent> SAMPLES=List.of(sample(1,BossEvent.BossBarColor.PURPLE,.7f),sample(2,BossEvent.BossBarColor.BLUE,.45f));
    private BossBarsHud() {}
    private static LerpingBossEvent sample(int number,BossEvent.BossBarColor color,float percent){return new LerpingBossEvent(new UUID(0,number),Component.literal("Boss bar "+number),percent,color,BossEvent.BossBarOverlay.PROGRESS,false,false,false);}
    private static BossBarHudAccessor hud(Minecraft client){return (BossBarHudAccessor)client.gui.hud.getBossOverlay();}
    public static List<Entry> entries(Minecraft client,boolean preview){
        var bars=hud(client).axial$bossBars();var slots=SLOTS.sync(bars.keySet());var result=new ArrayList<Entry>();
        if(bars.isEmpty()&&preview){for(int i=0;i<SAMPLES.size();i++)result.add(entry(client,i,SAMPLES.get(i)));}
        else for(var bar:bars.values())result.add(entry(client,slots.get(bar.getId()),bar));
        return List.copyOf(result);
    }
    private static Entry entry(Minecraft client,int slot,LerpingBossEvent bar){
        return new Entry(slot,bar,BossBarHudConfig.bounds(slot,client.font.width(bar.getName()),client.getWindow().getGuiScaledWidth(),client.getWindow().getGuiScaledHeight()));
    }
    public static void move(int slot,int x,int y){BossBarHudConfig.setPosition(slot,x,y);}
    public static void render(GuiGraphicsExtractor context,Minecraft client,boolean preview){
        var entries=entries(client,preview);if(entries.isEmpty())return;
        context.nextStratum();
        for(var entry:entries){
            var b=entry.bounds();var bar=entry.bar();
            hud(client).axial$renderBossBar(context,b.x()+(b.width()-182)/2,b.y()+9,bar);
            context.text(client.font,bar.getName(),b.x()+(b.width()-client.font.width(bar.getName()))/2,b.y(),0xFFFFFFFF);
        }
    }
}
