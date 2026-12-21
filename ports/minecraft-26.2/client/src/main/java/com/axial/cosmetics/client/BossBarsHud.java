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
    static void preview(GuiGraphicsExtractor c,com.axial.cosmetics.client.ModMenuLayout.Rect area){
        var client=Minecraft.getInstance();
        if(!BossBarHudConfig.enabled()){ModMenuUi.label(c,client.font,"BOSS BARS HIDDEN",area.x()+8,area.y()+16,ModMenuUi.MUTED,.8f,area.width()-16,false);return;}
        int y=area.y()+12,width=Math.min(182,Math.max(1,area.width()-16));
        int x=area.x()+(area.width()-width)/2;boolean drawn=false;
        for(var entry:entries(client,true)){
            if(!BossBarHudConfig.visible(entry.slot())||y+18>area.bottom())continue;
            ModMenuUi.label(c,client.font,entry.bar().getName().getString(),x,y,ModMenuUi.INK,.8f,width,false);
            coloredBar(c,x,y+11,width,entry.bar().getProgress(),entry.bar().getOverlay().name(),BossBarHudConfig.color(entry.slot(),nativeColor(entry)));
            y+=32;drawn=true;
        }
        if(!drawn)ModMenuUi.label(c,client.font,"ALL BARS HIDDEN",x,area.y()+16,ModMenuUi.MUTED,.8f,width,false);
    }
    static int nativeColor(Entry entry){return BossBarAppearance.color(entry.bar().getColor().name());}
    private static void coloredBar(GuiGraphicsExtractor c,int x,int y,int width,float progress,String style,int storedColor){
        int color=ChromaColor.resolve(storedColor),fill=BossBarAppearance.filledWidth(progress,width);
        c.fill(x,y,x+width,y+5,ModMenuUi.mixColor(0xFF14171B,color,.2f));
        if(fill>0){
            c.fill(x,y,x+fill,y+5,color);
            c.fill(x,y,x+fill,y+1,ModMenuUi.mixColor(color,0xFFFFFFFF,.3f));
            c.fill(x,y+4,x+fill,y+5,ModMenuUi.mixColor(color,0xFF000000,.35f));
        }
        int divisions=BossBarAppearance.divisions(style);
        for(int i=1;i<divisions;i++){int notch=x+i*width/divisions;c.fill(notch,y,notch+1,y+5,0xA0000000);}
    }
    public static void move(int slot,int x,int y){BossBarHudConfig.setPosition(slot,x,y);}
    public static void render(GuiGraphicsExtractor context,Minecraft client,boolean preview){
        if(!BossBarHudConfig.enabled())return;
        var entries=entries(client,preview);if(entries.isEmpty())return;
        context.nextStratum();
        for(var entry:entries){
            if(!BossBarHudConfig.visible(entry.slot()))continue;
            var b=entry.bounds();var bar=entry.bar();
            var color=BossBarHudConfig.color(entry.slot());
            if(color==null)hud(client).axial$renderBossBar(context,b.x()+(b.width()-182)/2,b.y()+9,bar);
            else coloredBar(context,b.x()+(b.width()-182)/2,b.y()+9,182,bar.getProgress(),bar.getOverlay().name(),color);
            context.text(client.font,bar.getName(),b.x()+(b.width()-client.font.width(bar.getName()))/2,b.y(),0xFFFFFFFF);
        }
    }
}
