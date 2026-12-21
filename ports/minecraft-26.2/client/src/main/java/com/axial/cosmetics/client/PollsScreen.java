package com.axial.cosmetics.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** Explicit selection and confirmation prevent accidental one-time votes. */
public final class PollsScreen extends NavigationScreen {
    private Rect panel,viewport;
    private ClientPoll poll;
    private int index,selected,scroll,contentHeight;
    private boolean sending;
    private long revision=-1;
    private List<FormattedCharSequence> question=List.of();
    private final List<OptionButton> options=new ArrayList<>();
    private NavButton submit;
    private final PollVisuals visuals=new PollVisuals();
    private String status="";
    public PollsScreen(Screen parent){super("Community Polls",parent);PollService.refresh();}
    @Override protected void init(){rebuild();}
    private void rebuild(){
        clearWidgets();options.clear();
        var polls=PollService.active();index=Math.clamp(index,0,Math.max(0,polls.size()-1));
        var next=polls.isEmpty()?null:polls.get(index);
        if(poll==null||next==null||poll.id()!=next.id()){selected=0;scroll=0;status="";}
        poll=next;
        int w=Math.min(384,width-20);
        if(poll!=null)question=font.split(copy(poll.question(),1f,true),w-32);else question=List.of();
        var rowLines=new ArrayList<List<FormattedCharSequence>>();
        contentHeight=question.size()*11+8;
        if(poll!=null)for(var option:poll.options()) {
            var lines=font.split(copy(option.label(),.8f,false),w-112);
            rowLines.add(lines);contentHeight+=Math.max(36,lines.size()*11+23)+5;
        }
        if(!rowLines.isEmpty())contentHeight-=5;
        int h=Math.min(poll==null?168:Math.min(300,contentHeight+116),height-16);
        panel=new Rect((width-w)/2,(height-h)/2,w,h);
        int top=panel.y()+54;
        viewport=new Rect(panel.x()+16,top,w-32,Math.max(24,panel.bottom()-top-62));
        if(polls.isEmpty())button("Refresh",new Rect(panel.right()-91,panel.y()+29,75,18),PollService::refresh).active=PollsConfig.enabled()&&!PollService.loading();
        if(polls.size()>1){
            button("<",new Rect(panel.right()-70,panel.y()+29,24,18),()->change(-1)).active=!sending;
            button(">",new Rect(panel.right()-42,panel.y()+29,24,18),()->change(1)).active=!sending;
        }
        int offset=question.size()*11+8;
        if(poll!=null)for(int i=0;i<poll.options().size();i++) {
            var lines=rowLines.get(i);int rowHeight=Math.max(36,lines.size()*11+23);
            options.add(addRenderableWidget(new OptionButton(poll.options().get(i),lines,offset,rowHeight)));
            offset+=rowHeight+5;
        }
        scroll=Math.clamp(scroll,0,Math.max(0,contentHeight-viewport.height()));
        button("Back",new Rect(panel.x()+16,panel.bottom()-32,65,22),this::onClose);
        submit=button("Submit Vote",new Rect(panel.right()-132,panel.bottom()-32,116,22),this::vote);submit.primary=true;
        positionOptions();revision=PollService.revision();
    }
    @Override protected NavButton button(String title,Rect bounds,Runnable action){return addRenderableWidget(new PollButton(title,bounds,action));}
    private final class PollButton extends NavButton {
        private float hover;
        private long lastFrame=System.nanoTime();
        PollButton(String title,Rect bounds,Runnable action){super(title,bounds,action);}
        @Override protected void drawContents(GuiGraphicsExtractor c,int mx,int my,float delta){
            long now=System.nanoTime();
            hover=MenuAnimation.hover(hover,active&&(isHovered()||isFocused()),(now-lastFrame)/1_000_000_000f);lastFrame=now;
            int border=active?mixColor(primary?BRAND:LINE,primary?0xFFE3C5FF:BRAND,hover):LINE;
            int fill=active?mixColor(primary?0xFF30233E:FIELD,primary?0xFF3C2B50:HOVER,hover):0xFF202429;
            frame(c,new Rect(getX(),getY(),getWidth(),getHeight()),border,fill);
            int textWidth=font.width(copy(label,.85f,primary));
            line(c,label,getX()+Math.max(6,(getWidth()-textWidth)/2),getY()+(getHeight()-8)/2,
                    tint(active?INK:MUTED),.85f,getWidth()-12,primary);
        }
    }
    private void change(int step){int count=PollService.active().size();if(count==0){rebuild();return;}index=Math.floorMod(index+step,count);selected=0;scroll=0;status="";rebuild();}
    private void positionOptions(){
        for(var row:options){row.setY(viewport.y()+row.offset-scroll);row.visible=row.getBottom()>viewport.y()&&row.getY()<viewport.bottom();row.active=!sending&&poll!=null&&poll.voted()==null&&poll.remaining(System.nanoTime())>0;}
    }
    private void vote(){
        if(sending||poll==null||selected==0||poll.voted()!=null||poll.remaining(System.nanoTime())==0)return;
        sending=true;error="";status="Recording your vote…";
        PollService.vote(poll,selected).whenComplete((ignored,failure)->{
            sending=false;
            if(minecraft.gui.screen()!=this)return;
            if(failure==null){onClose();return;}
            status="";Throwable cause=failure;while(cause.getCause()!=null)cause=cause.getCause();
            error=cause instanceof java.io.IOException?cause.getMessage():"Could not vote. Please retry.";
            rebuild();
        });
    }
    @Override public void tick(){
        if(revision!=PollService.revision()||poll!=null&&poll.remaining(System.nanoTime())==0)rebuild();
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(viewport.contains(x,y)){scroll=Math.clamp(scroll-(int)(vertical*28),0,Math.max(0,contentHeight-viewport.height()));positionOptions();return true;}
        return super.mouseScrolled(x,y,horizontal,vertical);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor c,int mx,int my,float dt){
        PollVisuals.panel(c,panel);
        MenuHeader.draw(c,font,new Rect(panel.x()+12,panel.y()+3,panel.width()-24,30),"Community Polls");
        c.fill(panel.x()+16,panel.y()+49,panel.right()-16,panel.y()+50,tint(DIVIDER));
        c.fill(panel.x()+16,panel.bottom()-49,panel.right()-16,panel.bottom()-48,tint(DIVIDER));
        var polls=PollService.active();
        String timer=poll==null?"":poll.timeLeft()+" · "+(index+1)+" / "+polls.size();
        line(c,timer,panel.x()+16,panel.y()+34,BRAND,.75f,panel.width()-100,false);
        if(poll!=null){
            c.enableScissor(viewport.x(),viewport.y(),viewport.right(),viewport.bottom());
            for(int i=0;i<question.size();i++)c.text(font,question.get(i),viewport.x(),viewport.y()+i*11-scroll,INK,false);
            c.disableScissor();
            if(contentHeight>viewport.height())line(c,"Scroll for more choices",viewport.x(),viewport.bottom()+4,MUTED,.65f,viewport.width(),false);
        }else {
            String empty=!PollsConfig.enabled()?"Enable Polls in the mod menu to see community polls.":PollService.loading()?"Checking for polls…":!PollService.error().isBlank()?PollService.error():"No active polls. Check back soon!";
            var lines=font.split(copy(empty,.85f,false),panel.width()-32);
            for(int i=0;i<Math.min(4,lines.size());i++)c.text(font,lines.get(i),panel.x()+16,panel.y()+60+i*12,MUTED,false);
        }
        submit.active=!sending&&poll!=null&&poll.voted()==null&&selected!=0&&poll.remaining(System.nanoTime())>0;
        submit.label(sending?"Voting…":poll!=null&&poll.voted()!=null?"Voted":"Submit Vote");
        positionOptions();
        String hint=!error.isBlank()?error:!status.isBlank()?status:poll!=null&&poll.voted()!=null?"Vote recorded · "+PollVisuals.votes(poll):"Choose an option · "+(poll==null?"One vote per account":PollVisuals.votes(poll));
        line(c,hint,panel.x()+16,panel.bottom()-46,!error.isBlank()?RED:poll!=null&&poll.voted()!=null?BRAND:MUTED,.7f,panel.width()-32,false);
        for(var child:children())if(child instanceof net.minecraft.client.gui.components.Renderable drawable)drawable.extractRenderState(c,mx,my,dt);
    }
    private final class OptionButton extends NavButton {
        private final UiMotion hover=new UiMotion(0);
        final ClientPoll.Option option;final List<FormattedCharSequence> lines;final int offset;
        OptionButton(ClientPoll.Option option,List<FormattedCharSequence> lines,int offset,int height){
            super(option.label(),new Rect(viewport.x(),viewport.y()+offset,viewport.width(),height),()->PollsScreen.this.selected=option.id());
            this.option=option;this.lines=lines;this.offset=offset;
        }
        @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent click,boolean doubled){
            return viewport.contains(click.x(),click.y())&&super.mouseClicked(click,doubled);
        }
        @Override protected void drawContents(GuiGraphicsExtractor c,int mx,int my,float dt){
            c.enableScissor(viewport.x(),viewport.y(),viewport.right(),viewport.bottom());
            boolean chosen=poll.voted()!=null?poll.voted()==option.id():PollsScreen.this.selected==option.id();
            float emphasis=(float)hover.toward(active&&(isHovered()||isFocused())?1:0);
            PollVisuals.choice(c,new Rect(getX(),getY(),getWidth(),getHeight()),chosen,emphasis);
            circle(c,getX()+10,getY()+7,10,chosen?BRAND:HOVER_LINE);
            circle(c,getX()+11,getY()+8,8,chosen?0xFF30233E:FIELD);
            if(chosen)circle(c,getX()+13,getY()+10,4,BRAND);
            for(int i=0;i<lines.size();i++)c.text(font,lines.get(i),getX()+28,getY()+7+i*11,chosen?BRAND:INK,false);
            var percent=copy(PollVisuals.percentage(poll,option),.8f,true);
            c.text(font,percent,getRight()-10-font.width(percent),getY()+7,chosen?BRAND:INK,false);
            visuals.bar(c,poll,option,new Rect(getX()+10,getBottom()-10,getWidth()-20,3),chosen);
            c.disableScissor();
        }
    }
}
