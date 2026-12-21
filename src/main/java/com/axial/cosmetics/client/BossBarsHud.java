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
    static void preview(DrawContext c,com.axial.cosmetics.client.ModMenuLayout.Rect area){
        var client=MinecraftClient.getInstance();
        if(!BossBarHudConfig.enabled()){ModMenuUi.label(c,client.textRenderer,"BOSS BARS HIDDEN",area.x()+8,area.y()+16,ModMenuUi.MUTED,.8f,area.width()-16,false);return;}
        int y=area.y()+12,width=Math.min(182,Math.max(1,area.width()-16));
        int x=area.x()+(area.width()-width)/2;boolean drawn=false;
        for(var entry:entries(client,true)){
            if(!BossBarHudConfig.visible(entry.slot())||y+18>area.bottom())continue;
            ModMenuUi.label(c,client.textRenderer,entry.bar().getName().getString(),x,y,ModMenuUi.INK,.8f,width,false);
            coloredBar(c,x,y+11,width,entry.bar().getPercent(),entry.bar().getStyle().name(),BossBarHudConfig.color(entry.slot(),nativeColor(entry)));
            y+=32;drawn=true;
        }
        if(!drawn)ModMenuUi.label(c,client.textRenderer,"ALL BARS HIDDEN",x,area.y()+16,ModMenuUi.MUTED,.8f,width,false);
    }
    static int nativeColor(Entry entry){return BossBarAppearance.color(entry.bar().getColor().name());}
    private static void coloredBar(DrawContext c,int x,int y,int width,float progress,String style,int storedColor){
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
    public static void render(DrawContext context,MinecraftClient client,boolean preview){
        if(!BossBarHudConfig.enabled())return;
        var entries=entries(client,preview);if(entries.isEmpty())return;
        context.createNewRootLayer();
        for(var entry:entries){
            if(!BossBarHudConfig.visible(entry.slot()))continue;
            var b=entry.bounds();var bar=entry.bar();
            var color=BossBarHudConfig.color(entry.slot());
            if(color==null)hud(client).axial$renderBossBar(context,b.x()+(b.width()-182)/2,b.y()+9,bar);
            else coloredBar(context,b.x()+(b.width()-182)/2,b.y()+9,182,bar.getPercent(),bar.getStyle().name(),color);
            context.drawTextWithShadow(client.textRenderer,bar.getName(),b.x()+(b.width()-client.textRenderer.getWidth(bar.getName()))/2,b.y(),0xFFFFFFFF);
        }
    }
}
