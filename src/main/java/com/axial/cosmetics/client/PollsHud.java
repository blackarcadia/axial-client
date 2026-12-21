package com.axial.cosmetics.client;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import static com.axial.cosmetics.client.ModMenuUi.*;

public final class PollsHud {
    private static final PollVisuals visuals=new PollVisuals();
    private PollsHud() {}
    public static Rect bounds(MinecraftClient client){
        int w=PollHudLayout.width(client.getWindow().getScaledWidth()),h=PollHudLayout.HEIGHT;
        return new Rect(PollsConfig.x(client.getWindow().getScaledWidth(),w),PollsConfig.y(client.getWindow().getScaledHeight(),h),w,h);
    }
    private static ClientPoll featured(List<ClientPoll> polls){return polls.stream().filter(p->p.voted()==null).findFirst().orElse(polls.getFirst());}
    public static void render(DrawContext c){
        var client=MinecraftClient.getInstance();
        if(!PollsConfig.enabled()||client.player==null||client.options.hudHidden||client.currentScreen!=null)return;
        var polls=PollService.active();if(polls.isEmpty())return;
        draw(c,bounds(client),featured(polls),polls.size());
    }
    public static void preview(DrawContext c,MinecraftClient client){
        if(!PollsConfig.enabled())return;
        var polls=PollService.active();
        var sample=new ClientPoll(0,"What should we add to Axial next?",List.of(
                new ClientPoll.Option(1,"Prisons features",64),new ClientPoll.Option(2,"New cosmetics",36)),null,System.nanoTime()+86_340_000_000_000L);
        draw(c,bounds(client),polls.isEmpty()?sample:featured(polls),Math.max(1,polls.size()));
    }
    private static void draw(DrawContext c,Rect b,ClientPoll poll,int count){
        var font=MinecraftClient.getInstance().textRenderer;
        PollVisuals.panel(c,b);
        // A small results mark keeps the compact HUD recognisable without a full wordmark.
        c.fill(b.x()+9,b.y()+10,b.x()+11,b.y()+15,BRAND);
        c.fill(b.x()+13,b.y()+7,b.x()+15,b.y()+15,BRAND);
        c.fill(b.x()+17,b.y()+9,b.x()+19,b.y()+15,BRAND);
        label(c,font,(b.width()<190?"POLL":"COMMUNITY POLL")+(count>1?" · "+count:""),b.x()+25,b.y()+7,BRAND,.7f,Math.max(1,b.width()-108),true);
        var timer=UiTypography.text(poll.timeLeft(),.7f,false);
        c.drawText(font,timer,b.right()-9-font.getWidth(timer),b.y()+7,MUTED,false);
        c.fill(b.x()+9,b.y()+20,b.right()-9,b.y()+21,tint(DIVIDER));
        var lines=font.wrapLines(UiTypography.text(poll.question(),.9f,true),Math.max(1,b.width()-18));
        for(int i=0;i<Math.min(2,lines.size());i++)c.drawText(font,lines.get(i),b.x()+9,b.y()+25+i*9,INK,false);
        for(int i=0;i<Math.min(2,poll.options().size());i++) {
            var option=poll.options().get(i);var row=PollHudLayout.option(b,i);
            boolean chosen=poll.voted()!=null&&poll.voted()==option.id();
            rounded(c,row.x()-2,row.y()-2,row.width()+4,row.height()+2,chosen?0xFF30233E:FIELD);
            label(c,font,option.label(),row.x()+4,row.y(),chosen?BRAND:INK,.8f,Math.max(1,row.width()-43),chosen);
            var percent=UiTypography.text(PollVisuals.percentage(poll,option),.8f,true);
            c.drawText(font,percent,row.right()-4-font.getWidth(percent),row.y(),chosen?BRAND:INK,false);
            visuals.bar(c,poll,option,PollHudLayout.bar(row),chosen);
        }
        c.fill(b.x()+9,b.bottom()-18,b.right()-9,b.bottom()-17,tint(DIVIDER));
        String action=poll.voted()!=null?"VOTE RECORDED":PollService.keyLabel()+" · VOTE";
        String more=poll.options().size()>2?" +"+(poll.options().size()-2):"";
        label(c,font,action+more,b.x()+9,b.bottom()-12,BRAND,.7f,Math.max(1,b.width()/2-12),true);
        var votes=UiTypography.text(PollVisuals.votes(poll),.7f,false);
        String trimmed=font.trimToWidth(votes,Math.max(1,b.width()/2-12)).getString();
        var total=UiTypography.text(trimmed,.7f,false);
        c.drawText(font,total,b.right()-9-font.getWidth(total),b.bottom()-12,MUTED,false);
    }
}
