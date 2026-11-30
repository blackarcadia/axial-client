package com.axial.cosmetics.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** A developer-gated Christmas calendar with a verified-grant gift reveal. */
public final class AdventCalendarScreen extends NavigationScreen {
    private final MenuAnimation opening=new MenuAnimation();
    private final long backgroundStarted=System.nanoTime();
    private final UiMotion[] doors=new UiMotion[12];
    private final java.util.UUID account;
    private AdventService.Status status;
    private boolean loading,busy,preview,revealSound;
    private int selected=1;
    private long revealedAt,receivedAt;
    private WardrobeItem reward;
    private float scale=1,ox,oy;
    private WardrobeScreen cards;
    private static final int GOLD=0xFFE4BF72,CREAM=0xFFFFF1D6,SOFT=0xFFBEBFA9,FIR=0xFF10251F;
    private static final Rect CLAIM=new Rect(440,277,177,29),PREVIEW=new Rect(440,315,177,22),CLOSE=new Rect(607,12,22,22);
    public AdventCalendarScreen(Screen parent){super("12 Days of Axial",parent);account=net.minecraft.client.MinecraftClient.getInstance().getSession().getUuidOrNull();for(int i=0;i<12;i++)doors[i]=new UiMotion(0);}
    @Override protected void init(){clearChildren();cards=new WardrobeScreen(this);load();}
    private void load(){
        if(loading||!DeveloperAccess.allowed())return;loading=true;error="";
        AdventService.status().whenComplete((value,failure)->client.execute(()->{
            loading=false;if(!sameAccount())return;
            if(failure!=null){error=message(failure);return;}
            if(!account.equals(value.account())){error="Account changed. Reopen the calendar.";return;}
            status=value;receivedAt=System.nanoTime();
        }));
    }
    private boolean sameAccount(){return java.util.Objects.equals(account,client.getSession().getUuidOrNull());}
    private static String message(Throwable failure){while(failure.getCause()!=null)failure=failure.getCause();return failure instanceof java.io.IOException?failure.getMessage():"Could not load the calendar. Try again.";}
    private boolean canClaim(){return status!=null&&!busy&&!loading&&selected<=status.available()&&!status.claimed().contains(selected)&&WardrobeItem.fromId(status.rewards().get(selected-1))!=null;}
    private void claim(){
        if(!canClaim()||!DeveloperAccess.allowed()||!sameAccount())return;busy=true;error="";
        AdventService.claim(selected).whenComplete((value,failure)->client.execute(()->{
            busy=false;if(!sameAccount())return;
            if(failure!=null){error=message(failure);return;}
            if(!account.equals(value.account()))return;
            CosmeticAssignments.acceptRedemption(value.account(),value.owned(),value.revision());
            if(client.currentScreen==this)start(value.item(),false);
        }));
    }
    private void start(WardrobeItem item,boolean demonstration){reward=item;preview=demonstration;revealedAt=System.nanoTime();revealSound=false;AdventSounds.play("opening");}
    @Override public void tick(){
        if(!DeveloperAccess.allowed()||!sameAccount()){client.setScreen(parent);return;}
        if(reward!=null){double t=elapsed();if(t>=AdventMotion.REVEAL&&!revealSound){revealSound=true;AdventSounds.play("reveal");}if(AdventMotion.finished(t)){reward=null;if(!preview)load();}}
    }
    private double elapsed(){return (System.nanoTime()-revealedAt)/1_000_000_000.0;}
    @Override public void renderBackground(DrawContext c,int mx,int my,float delta){
        if(DeveloperAccess.allowed())AdventBackdrop.render(c,width,height,(System.nanoTime()-backgroundStarted)/1_000_000_000.0);
    }
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){if(!busy&&reward==null)super.close();}
    private Rect door(int day){return new Rect(20+(day-1)%4*101,93+(day-1)/4*86,94,78);}
    @Override public boolean mouseClicked(Click click,boolean twice){
        if(!DeveloperAccess.allowed()||busy||reward!=null)return true;
        double x=(click.x()-ox)/scale,y=(click.y()-oy)/scale;if(click.button()!=0)return false;
        if(hit(CLOSE,x,y)){close();return true;}
        for(int i=1;i<=12;i++)if(hit(door(i),x,y)){selected=i;AdventSounds.play("select");return true;}
        if(hit(CLAIM,x,y)){if(error.isEmpty())claim();else load();return true;}
        if(hit(PREVIEW,x,y)){start(WardrobeItem.of(WardrobeAccessory.WHITE_GHOST),true);return true;}
        return false;
    }
    private static boolean hit(Rect r,double x,double y){return x>=r.x()&&x<r.right()&&y>=r.y()&&y<r.bottom();}
    @Override public boolean keyPressed(KeyInput key){if(busy||reward!=null)return true;if(key.key()==257||key.key()==335){claim();return true;}if(key.key()==265){selected=Math.max(1,selected-4);return true;}if(key.key()==264){selected=Math.min(12,selected+4);return true;}if(key.key()==263){selected=Math.max(1,selected-1);return true;}if(key.key()==262){selected=Math.min(12,selected+1);return true;}return super.keyPressed(key);}
    @Override public void render(DrawContext c,int mx,int my,float delta){
        if(!DeveloperAccess.allowed()||!sameAccount())return;
        scale=Math.min(1,Math.min((width-16)/640f,(height-16)/400f));ox=(width-640*scale)/2;oy=(height-400*scale)/2;
        c.getMatrices().pushMatrix();float previous=opacity(opening.progress());
        try{
            c.getMatrices().translate(ox,oy+(1-opening.progress())*12*scale);c.getMatrices().scale(scale,scale);
            frame(c,new Rect(0,0,640,400),0xFF90733F,0xFE101D19);
            frame(c,new Rect(5,5,630,390),0xFF2A4134,0xFE101D19);
            c.fill(20,83,620,84,0xFF6B5837);
            greenery(c,470,18);
            text(c,"AXIAL · CHRISTMAS",20,16,GOLD,.75f,240,true);text(c,"12 DAYS OF AXIAL",20,36,CREAM,1.6f,550,true);
            text(c,"14–25 DECEMBER · A LITTLE MAGIC, EVERY DAY",21,61,SOFT,.7f,390,false);text(c,"X",613,18,CREAM,1,20,true);
            text(c,"DEVELOPER PREVIEW",440,38,GOLD,.8f,180,true);
            if(reward!=null){renderGift(c);return;}
            int claimed=status==null?0:status.claimed().size();text(c,claimed+" / 12 REWARDS CLAIMED",440,63,SOFT,.7f,180,false);
            double mouseX=(mx-ox)/scale,mouseY=(my-oy)/scale;
            for(int i=1;i<=12;i++){
                Rect r=door(i);boolean done=status!=null&&status.claimed().contains(i),available=status!=null&&i<=status.available();
                float hover=(float)doors[i-1].toward(hit(r,mouseX,mouseY)||i==selected?1:0);
                int lift=Math.round(hover*3);int border=i==12?GOLD:mixColor(0xFF385244,GOLD,hover);
                Rect tile=new Rect(r.x(),r.y()-lift,r.width(),r.height());
                frame(c,tile,border,mixColor(done?0xFF18392C:FIR,0xFF4D2426,hover));
                text(c,"DAY "+i,r.x()+8,r.y()+7-lift,done?SOFT:CREAM,.8f,80,true);
                if(done)text(c,"✓",r.right()-17,r.y()+7-lift,0xFFA9D5AB,.8f,12,true);
                gift(c,r.x()+r.width()/2,r.y()+40-lift,38,done?1:0);
                if(!done&&!available)text(c,"LOCKED",r.x()+29,r.y()+42-lift,CREAM,.6f,60,true);
                if(!done&&available&&i==selected)text(c,"READY",r.right()-32,r.y()+9-lift,GOLD,.55f,29,true);
                text(c,(i+13)+" DEC"+(i==12?" · FINALE":""),r.x()+8,r.bottom()-13-lift,i==12?GOLD:SOFT,.6f,83,false);
            }
            frame(c,new Rect(439,92,179,177),0xFF3D5140,0xFF14271F);
            text(c,"DAY "+selected+"’S SURPRISE",450,103,GOLD,.85f,165,true);
            gift(c,528,172,102,status!=null&&status.claimed().contains(selected)?1:0);
            String id=status==null?"":status.rewards().get(selected-1);var item=WardrobeItem.fromId(id);
            text(c,item==null?"A festive surprise":item.label(),449,232,CREAM,.95f,165,true);
            text(c,item==null?"Reward not configured yet.":"A new addition to your wardrobe.",449,251,SOFT,.6f,165,false);
            frame(c,CLAIM,canClaim()?GOLD:0xFF415345,canClaim()?0xFF97312C:0xFF172B22);
            String label=busy?"CLAIMING…":loading?"LOADING…":!error.isEmpty()?"RETRY":status!=null&&status.claimed().contains(selected)?"CLAIMED":canClaim()?"CLAIM REWARD":"NOT AVAILABLE";
            text(c,label,CLAIM.x()+10,CLAIM.y()+10,canClaim()?CREAM:SOFT,.8f,158,true);
            frame(c,PREVIEW,0xFF415345,0xFF172B22);text(c,"Preview opening · no grant",448,322,SOFT,.65f,163,false);
            if(status!=null&&!status.preview()&&status.nextUnlock()>0){long left=Math.max(0,status.nextUnlock()-status.serverTime()-(System.nanoTime()-receivedAt)/1_000_000_000L);text(c,String.format(java.util.Locale.ROOT,"Next door in %02d:%02d:%02d",left/3600,(left/60)%60,left%60),440,344,SOFT,.65f,177,false);}
            text(c,status!=null&&status.preview()?"Test dates unlocked. Claims grant real configured rewards.":"Earlier doors remain available until the event ends.",20,357,SOFT,.75f,600,false);
            text(c,error.isEmpty()?"Developer accounts only · 12 gifts, finishing on Christmas Day.":error,20,379,error.isEmpty()?SOFT:RED,.65f,600,false);
        }finally{opacity(previous);c.getMatrices().popMatrix();}
    }
    private void text(DrawContext c,String value,int x,int y,int colour,float size,int max,boolean bold){label(c,textRenderer,value,x,y,colour,size,max,bold);}
    private void renderGift(DrawContext c){
        double t=elapsed();
        if(t<AdventMotion.REVEAL){
            float lid=AdventMotion.lid(t),shake=AdventMotion.shake(t);gift(c,320+Math.round(shake),224,154,lid);
            for(int i=0;i<16;i++){double a=i*Math.PI/8;float travel=lid*115;int x=320+(int)(Math.cos(a)*travel),y=180+(int)(Math.sin(a)*travel);c.fill(x,y,x+2,y+2,(Math.round((1-lid)*180)<<24)|0xF5D28B);}
            text(c,"UNWRAPPING YOUR GIFT…",212,339,GOLD,1,280,true);return;
        }
        double reveal=t-AdventMotion.REVEAL;float appear=CosmeticUnlockAnimation.appear(reveal),stamp=CosmeticUnlockAnimation.stamp(reveal);
        c.getMatrices().pushMatrix();
        try{c.getMatrices().translate(320,211+(1-appear)*28);float s=.8f+.2f*appear;c.getMatrices().scale(s,s);c.getMatrices().translate(-320,-211);cards.drawRewardCard(c,reward,new Rect(245,103,150,205));}finally{c.getMatrices().popMatrix();}
        if(stamp>0){c.getMatrices().pushMatrix();try{c.getMatrices().translate(320+CosmeticUnlockAnimation.shake(reveal),257-(1-stamp)*60);float s=CosmeticUnlockAnimation.stampScale(reveal);c.getMatrices().scale(s,s);c.getMatrices().rotate(-.09f);frame(c,new Rect(-85,-10,170,31),0xFFB6F5C8,0xF0152C21);text(c,preview?"PREVIEW":"UNLOCKED",-69,-1,0xFFB6F5C8,1.35f,150,true);}finally{c.getMatrices().popMatrix();}}
        text(c,preview?"Animation preview — no cosmetic granted":"Added to your wardrobe",204,341,MUTED,.8f,300,false);
    }
    private static void greenery(DrawContext c,int x,int y){
        c.getMatrices().pushMatrix();
        try{c.getMatrices().translate(x,y);c.getMatrices().rotate(-.06f);c.fill(0,0,100,1,tint(0xFF557149));
            for(int i=0;i<9;i++){c.getMatrices().pushMatrix();try{c.getMatrices().translate(i*10f,0);c.getMatrices().rotate(-.55f);c.fill(0,-2,13,1,tint(0xFF3D7148));c.getMatrices().rotate(1.1f);c.fill(0,-1,13,2,tint(0xFF284E35));}finally{c.getMatrices().popMatrix();}}
            for(int i=0;i<3;i++)rounded(c,30+i*7,-3+(i%2)*3,4,4,0xFFB33D32);
        }finally{c.getMatrices().popMatrix();}
    }
    static void gift(DrawContext c,int x,int y,int size,float open){AdventPresent.draw(c,x,y,size,open);}
}
