package com.axial.cosmetics.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** Shared result bars for the compact HUD and voting menu. */
final class PollVisuals {
    private int pollId=Integer.MIN_VALUE;
    private final Map<Integer,UiMotion> bars=new HashMap<>();
    static String percentage(ClientPoll poll,ClientPoll.Option option){return poll.resultsAvailable()?poll.percentage(option)+"%":"—";}
    static String votes(ClientPoll poll){return !poll.resultsAvailable()?"Results unavailable":poll.totalVotes()+(poll.totalVotes()==1?" vote":" votes");}
    static void panel(GuiGraphicsExtractor c,Rect r) {
        rounded(c,r.x()+2,r.y()+3,r.width(),r.height(),0x48000000);
        frame(c,r,0xFF4B3B5C,0xF014171B);
        c.fill(r.x()+10,r.y()+1,r.right()-10,r.y()+2,tint(BRAND));
    }
    static void choice(GuiGraphicsExtractor c,Rect r,boolean chosen,float hover) {
        frame(c,r,chosen?BRAND:mixColor(LINE,HOVER_LINE,hover),
                mixColor(chosen?0xFF30233E:FIELD,chosen?0xFF3C2B50:HOVER,hover));
        if(chosen)c.fill(r.x()+1,r.y()+5,r.x()+3,r.bottom()-5,tint(BRAND));
    }
    void bar(GuiGraphicsExtractor c,ClientPoll poll,ClientPoll.Option option,Rect r,boolean chosen) {
        if(pollId!=poll.id()){pollId=poll.id();bars.clear();}
        double target=poll.resultsAvailable()?poll.percentage(option)/100.0:0;
        double progress=bars.computeIfAbsent(option.id(),key->new UiMotion(0)).toward(target);
        rounded(c,r.x(),r.y(),r.width(),r.height(),0xFF292530);
        int fill=Math.clamp((int)Math.round(r.width()*progress),0,r.width());
        if(fill>0)rounded(c,r.x(),r.y(),fill,r.height(),chosen?BRAND:0xFF9673BC);
    }
}
