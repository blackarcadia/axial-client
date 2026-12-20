package com.axial.cosmetics.client;

import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import com.axial.compat.KeyInput;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** A public Christmas calendar with a verified-grant gift reveal. */
public final class AdventCalendarScreen extends NavigationScreen {
    private final MenuAnimation opening=new MenuAnimation();
    private final long backgroundStarted=System.nanoTime();
    private final UiMotion[] doors=new UiMotion[12];
    private final float[] doorOffsets=new float[12];
    private final UiMotion claimHover=new UiMotion(0),previewHover=new UiMotion(0),claimProgress=new UiMotion(0);
    private long gridStarted=System.nanoTime(),selectionStarted=System.nanoTime();
    private int previousSelected=1;
    private final java.util.UUID account;
    private AdventService.Status status;
    private boolean loading,busy,preview,lidSound;
    private int selected=1;
    private long revealedAt,receivedAt,statusRequestedAt;
    private WardrobeItem reward;
    private float scale=1,ox,oy;
    private WardrobeScreen cards;
    private static final net.minecraft.util.Identifier BANNER=net.minecraft.util.Identifier.of("axial_cosmetics","textures/gui/advent/calendar_banner.png");
    private static final int GOLD=0xFFE4BF72,CREAM=0xFFFFF1D6,SOFT=0xFFBEBFA9,FIR=0xFF10251F;
    private static final Rect CLAIM=new Rect(440,277,177,29),PREVIEW=new Rect(440,315,177,22),CLOSE=new Rect(607,12,22,22);
    public AdventCalendarScreen(Screen parent){super("12 Days of Axial",parent);account=net.minecraft.client.MinecraftClient.getInstance().getSession().getUuidOrNull();for(int i=0;i<12;i++)doors[i]=new UiMotion(0,14,System::nanoTime);}
    @Override protected void init(){clearChildren();cards=new WardrobeScreen(this);load();}
    private void load(){
        if(loading||!AdventAccess.allowed())return;loading=true;statusRequestedAt=System.nanoTime();error="";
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
        if(!canClaim()||!AdventAccess.allowed()||!sameAccount())return;busy=true;error="";
        AdventService.claim(selected).whenComplete((value,failure)->client.execute(()->{
            busy=false;if(!sameAccount())return;
            if(failure!=null){error=message(failure);return;}
            if(!account.equals(value.account()))return;
            CosmeticAssignments.acceptRedemption(value.account(),value.owned(),value.revision());
            if(client.currentScreen==this)start(value.item(),false);
        }));
    }
    private void start(WardrobeItem item,boolean demonstration){reward=item;preview=demonstration;revealedAt=System.nanoTime();lidSound=false;AdventSounds.play("opening");}
    @Override public void tick(){
        if(!AdventAccess.allowed()||!sameAccount()){client.setScreen(parent);return;}
        if(opening.finished()){client.setScreen(parent);return;}
        if(status!=null&&!loading&&!busy&&reward==null&&System.nanoTime()-statusRequestedAt>=5_000_000_000L&&(System.nanoTime()-statusRequestedAt>=60_000_000_000L||(status.nextUnlock()>0&&status.serverTime()+(System.nanoTime()-receivedAt)/1_000_000_000L>=status.nextUnlock())))load();
        if(reward!=null){double t=elapsed();if(t>=AdventMotion.LID_POP&&!lidSound){lidSound=true;AdventSounds.play("reveal");}if(AdventMotion.finished(t)){reward=null;gridStarted=selectionStarted=System.nanoTime();previousSelected=selected;if(!preview)load();}}
    }
    private double elapsed(){return (System.nanoTime()-revealedAt)/1_000_000_000.0;}
    @Override public void renderBackground(DrawContext c,int mx,int my,float delta){
        if(AdventAccess.allowed())AdventBackdrop.render(c,width,height,(System.nanoTime()-backgroundStarted)/1_000_000_000.0);
    }
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){if(!busy&&reward==null)opening.close();}
    private void select(int day){
        day=Math.clamp(day,1,12);if(day==selected)return;
        previousSelected=selected;selected=day;selectionStarted=System.nanoTime();AdventSounds.play("select");
    }
    private boolean hitDoor(int day,double x,double y){var r=door(day);float offset=doorOffsets[day-1];return x>=r.x()&&x<r.right()&&y>=r.y()+offset&&y<r.bottom()+offset;}
    private Rect door(int day){return new Rect(20+(day-1)%4*101,93+(day-1)/4*86,94,78);}
    @Override public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click click,boolean twice) {
        if(!AdventAccess.allowed()||busy||reward!=null||opening.closing())return true;
        double x=(click.x()-ox)/scale,y=(click.y()-oy)/scale;if(click.button()!=0)return false;
        if(hit(CLOSE,x,y)){close();return true;}
        for(int i=1;i<=12;i++)if(hitDoor(i,x,y)){select(i);return true;}
        if(hit(CLAIM,x,y)){if(error.isEmpty())claim();else load();return true;}
        if(DeveloperAccess.allowed()&&hit(PREVIEW,x,y)){start(WardrobeItem.of(WardrobeAccessory.WHITE_GHOST),true);return true;}
        return false;
    }
    private static boolean hit(Rect r,double x,double y){return x>=r.x()&&x<r.right()&&y>=r.y()&&y<r.bottom();}
    @Override public boolean keyPressed(int axialKey, int axialScan, int axialMods) { return keyPressed(new KeyInput(axialKey,axialScan,axialMods)); }
    public boolean keyPressed(KeyInput key) {if(busy||reward!=null||opening.closing())return true;if(key.key()==257||key.key()==335){claim();return true;}if(key.key()==265){select(selected-4);return true;}if(key.key()==264){select(selected+4);return true;}if(key.key()==263){select(selected-1);return true;}if(key.key()==262){select(selected+1);return true;}return super.keyPressed(key.key(),key.scancode(),key.modifiers());}
    @Override public void render(DrawContext c,int mx,int my,float delta){
        if(!AdventAccess.allowed()||!sameAccount())return;
        scale=Math.min(1,Math.min((width-16)/640f,(height-16)/400f));ox=(width-640*scale)/2;oy=(height-400*scale)/2;
        c.getMatrices().push();float panelAlpha=opening.progress(),previous=opacity(panelAlpha);
        oy+=(1-panelAlpha)*12*scale;
        try{
            c.getMatrices().translate(ox,oy,0);c.getMatrices().scale(scale,scale,1);
            frame(c,new Rect(0,0,640,400),0xFF90733F,0xFE101D19);
            frame(c,new Rect(5,5,630,390),0xFF2A4134,0xFE101D19);
            c.fill(20,83,620,84,0xFF6B5837);
            greenery(c,470,18);
            com.axial.compat.GuiTextures.draw(c,BANNER,221,3,0,0,198,66,2172,724,2172,724,tint(0xFFFFFFFF));
            String caption="OPEN A NEW GIFT EVERY DAY UNTIL CHRISTMAS";
            text(c,caption,(640-UiTypography.width(textRenderer,caption,.65f,true))/2,74,CREAM,.65f,600,true);
            text(c,"X",613,18,CREAM,1,20,true);
            text(c,"14–25 DECEMBER",440,38,GOLD,.8f,180,true);
            if(reward!=null){renderGift(c);return;}
            int claimed=status==null?0:status.claimed().size();text(c,claimed+" / 12 REWARDS CLAIMED",440,63,SOFT,.7f,180,false);
            float progress=(float)claimProgress.toward(claimed/12.0);
            c.fill(440,78,617,80,tint(0xFF2A4134));c.fill(440,78,440+Math.round(progress*177),80,tint(GOLD));
            double mouseX=(mx-ox)/scale,mouseY=(my-oy)/scale;
            double seconds=(System.nanoTime()-backgroundStarted)/1_000_000_000.0;
            for(int i=1;i<=12;i++)renderDoor(c,i,mouseX,mouseY,seconds,panelAlpha);
            frame(c,new Rect(439,92,179,177),0xFF3D5140,0xFF14271F);
            float blend=AdventMotion.detail((System.nanoTime()-selectionStarted)/1_000_000_000.0);
            if(previousSelected!=selected&&blend<1)renderDetails(c,previousSelected,1-blend,-8*blend,panelAlpha,seconds);
            renderDetails(c,selected,blend,8*(1-blend),panelAlpha,seconds);
            float claimGlow=(float)claimHover.toward(canClaim()&&hit(CLAIM,mouseX,mouseY)?1:0);
            float previewGlow=(float)previewHover.toward(hit(PREVIEW,mouseX,mouseY)?1:0);
            frame(c,CLAIM,canClaim()?mixColor(GOLD,CREAM,claimGlow):0xFF415345,canClaim()?mixColor(0xFF97312C,0xFFBB4638,claimGlow):0xFF172B22);
            String label=busy?"CLAIMING…":loading?"LOADING…":!error.isEmpty()?"RETRY":status!=null&&status.claimed().contains(selected)?"CLAIMED":canClaim()?"CLAIM REWARD":"NOT AVAILABLE";
            text(c,label,CLAIM.x()+10,CLAIM.y()+10,canClaim()?CREAM:SOFT,.8f,158,true);
            if(DeveloperAccess.allowed()){frame(c,PREVIEW,mixColor(0xFF415345,GOLD,previewGlow),mixColor(0xFF172B22,0xFF284736,previewGlow));text(c,"Preview opening · no grant",448,322,SOFT,.65f,163,false);}
            if(status!=null&&!status.preview()&&status.nextUnlock()>0){long left=Math.max(0,status.nextUnlock()-status.serverTime()-(System.nanoTime()-receivedAt)/1_000_000_000L);text(c,String.format(java.util.Locale.ROOT,"Next door in %02d:%02d:%02d",left/3600,(left/60)%60,left%60),440,344,SOFT,.65f,177,false);}
            text(c,status!=null&&status.preview()?"Test dates unlocked. Claims grant real configured rewards.":"Earlier doors remain available until the event ends.",20,357,SOFT,.75f,600,false);
            text(c,error.isEmpty()?"12 gifts · New doors unlock at midnight UTC.":error,20,379,error.isEmpty()?SOFT:RED,.65f,600,false);
        }finally{opacity(previous);c.getMatrices().pop();}
    }
    private void renderDoor(DrawContext c,int day,double mx,double my,double seconds,float panelAlpha){
        var r=door(day);boolean done=status!=null&&status.claimed().contains(day),available=status!=null&&day<=status.available();
        float hover=(float)doors[day-1].toward(hit(r,mx,my)||hitDoor(day,mx,my)||day==selected?1:0);
        float enter=AdventMotion.doorAppear(day,(System.nanoTime()-gridStarted)/1_000_000_000.0);
        float offset=(1-enter)*16-hover*4;doorOffsets[day-1]=offset;
        c.getMatrices().push();float old=opacity(panelAlpha*enter);
        try{
            c.getMatrices().translate(0,offset,0);
            frame(c,r,day==12?GOLD:mixColor(0xFF385244,GOLD,hover),mixColor(done?0xFF18392C:FIR,0xFF4D2426,hover));
            c.getMatrices().push();try{c.getMatrices().translate(0,done?0:AdventMotion.bob(seconds,day)*(hover*.6f+.4f),0);gift(c,r.x()+r.width()/2,r.y()+40,38,done?1:0,day);}finally{c.getMatrices().pop();}
            if(done)text(c,"✓",r.right()-17,r.y()+7,0xFFA9D5AB,.8f,12,true);
            if(!done&&!available)text(c,"LOCKED",r.x()+29,r.y()+42,CREAM,.6f,60,true);
            if(!done&&available&&day==selected)text(c,"READY",r.right()-32,r.y()+9,GOLD,.55f,29,true);
            text(c,(day+13)+" DEC"+(day==12?" · FINALE":""),r.x()+8,r.bottom()-13,day==12?GOLD:SOFT,.6f,83,false);
            ribbon(c,r,day,hover);
        }finally{opacity(old);c.getMatrices().pop();}
    }
    private void ribbon(DrawContext c,Rect r,int day,float hover){
        c.enableScissor(r.x()+1,r.y()+1,r.right()-1,r.bottom()-1);
        c.getMatrices().push();
        try{
            c.getMatrices().translate(r.x()+20,r.y()+20,0);c.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(-(float)Math.PI/4));
            c.fill(-48,-6,48,9,tint(0x50000000));
            c.fill(-48,-7,48,7,tint(day==12?GOLD:mixColor(0xFF77372F,0xFFB05B3D,hover)));
            c.fill(-48,-7,48,-6,tint(day==12?CREAM:0xFFC99561));
            c.fill(-48,6,48,7,tint(day==12?0xFFA77E39:0xFF543027));
            var label=UiTypography.text(AdventMotion.dayLabel(day),.65f,true);
            c.drawText(textRenderer,label,-textRenderer.getWidth(label)/2,-3,tint(day==12?0xFF203326:CREAM),false);
        }finally{c.getMatrices().pop();c.disableScissor();}
    }
    private void renderDetails(DrawContext c,int day,float alpha,float offset,float panelAlpha,double seconds){
        if(alpha<=0)return;
        float old=opacity(panelAlpha*alpha);c.getMatrices().push();
        try{
            c.getMatrices().translate(offset,0,0);
            text(c,"DAY "+day+"’S SURPRISE",450,103,GOLD,.85f,165,true);
            c.getMatrices().push();try{c.getMatrices().translate(0,AdventMotion.bob(seconds,day),0);gift(c,528,172,102,status!=null&&status.claimed().contains(day)?1:0,day);}finally{c.getMatrices().pop();}
            String id=status==null?"":status.rewards().get(day-1);var item=WardrobeItem.fromId(id);
            text(c,item==null?"A festive surprise":item.label(),449,232,CREAM,.95f,165,true);
            text(c,item==null?"Reward not configured yet.":"A new addition to your wardrobe.",449,251,SOFT,.6f,165,false);
        }finally{c.getMatrices().pop();opacity(old);}
    }
    private void text(DrawContext c,String value,int x,int y,int colour,float size,int max,boolean bold){label(c,textRenderer,value,x,y,colour,size,max,bold);}
    private void renderGift(DrawContext c){
        double t=elapsed();
        if(t<AdventMotion.REVEAL){
            float lid=AdventMotion.lid(t),shake=AdventMotion.shake(t);gift(c,320+Math.round(shake),224,154,lid,selected);
            for(int i=0;i<16;i++){double a=i*Math.PI/8;float travel=lid*115;int x=320+(int)(Math.cos(a)*travel),y=180+(int)(Math.sin(a)*travel);c.fill(x,y,x+2,y+2,(Math.round((1-lid)*180)<<24)|0xF5D28B);}
            text(c,"UNWRAPPING YOUR GIFT…",212,339,GOLD,1,280,true);return;
        }
        double reveal=t-AdventMotion.REVEAL;float appear=CosmeticUnlockAnimation.appear(reveal),stamp=CosmeticUnlockAnimation.stamp(reveal);
        c.getMatrices().push();
        try{c.getMatrices().translate(320,211+(1-appear)*28,0);float s=.8f+.2f*appear;c.getMatrices().scale(s,s,1);c.getMatrices().translate(-320,-211,0);cards.drawRewardCard(c,reward,new Rect(245,103,150,205));}finally{c.getMatrices().pop();}
        if(stamp>0){c.getMatrices().push();try{c.getMatrices().translate(320+CosmeticUnlockAnimation.shake(reveal),257-(1-stamp)*60,0);float s=CosmeticUnlockAnimation.stampScale(reveal);c.getMatrices().scale(s,s,1);c.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(-.09f));frame(c,new Rect(-85,-10,170,31),0xFFB6F5C8,0xF0152C21);text(c,preview?"PREVIEW":"UNLOCKED",-69,-1,0xFFB6F5C8,1.35f,150,true);}finally{c.getMatrices().pop();}}
        text(c,preview?"Animation preview — no cosmetic granted":"Added to your wardrobe",204,341,MUTED,.8f,300,false);
        float fade=CosmeticUnlockAnimation.fade(reveal);
        if(fade>0)c.fill(12,88,628,350,(Math.round(fade*255)<<24)|0x101D19);
    }
    private static void greenery(DrawContext c,int x,int y){
        c.getMatrices().push();
        try{c.getMatrices().translate(x,y,0);c.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(-.06f));c.fill(0,0,100,1,tint(0xFF557149));
            for(int i=0;i<9;i++){c.getMatrices().push();try{c.getMatrices().translate(i*10f,0,0);c.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(-.55f));c.fill(0,-2,13,1,tint(0xFF3D7148));c.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(1.1f));c.fill(0,-1,13,2,tint(0xFF284E35));}finally{c.getMatrices().pop();}}
            for(int i=0;i<3;i++)rounded(c,30+i*7,-3+(i%2)*3,4,4,0xFFB33D32);
        }finally{c.getMatrices().pop();}
    }
    static void gift(DrawContext c,int x,int y,int size,float open,int day){AdventPresent.draw(c,x,y,size,open,day);}
    static void gift(DrawContext c,int x,int y,int size,float open){AdventPresent.draw(c,x,y,size,open);}
}
