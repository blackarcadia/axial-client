package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static com.axial.cosmetics.client.ModMenuUi.*;

import com.mojang.blaze3d.platform.NativeImage;

public final class CombatCooldownHud {
    public static final int SIZE=CooldownRing.SIZE;
    public record Bounds(int x,int y,int width,int height){public boolean contains(double x,double y){return x>=this.x&&x<this.x+width&&y>=this.y&&y<this.y+height;}}
    private static final Identifier ATLAS=Identifier.fromNamespaceAndPath("axial_cosmetics","cooldown_ring");
    private static final int COLUMNS=16,ATLAS_WIDTH=COLUMNS*SIZE,ATLAS_HEIGHT=9*SIZE;
    private static final CombatCooldownState STATE=new CombatCooldownState();
    private static DynamicTexture texture;
    private static ItemStack sword;
    private CombatCooldownHud(){}
    public static void reset(){STATE.reset();}
    public static void receive(byte[] data){try{STATE.receive(data);}catch(java.io.IOException ex){org.slf4j.LoggerFactory.getLogger(CombatCooldownHud.class).warn("Invalid combat cooldown update",ex);}}
    public static boolean visible(){return CooldownsConfig.combatVisible();}
    public static Bounds bounds(Minecraft client){return new Bounds(CooldownsConfig.x(client.getWindow().getGuiScaledWidth()),CooldownsConfig.y(client.getWindow().getGuiScaledHeight()),SIZE,SIZE);}
    public static void render(GuiGraphicsExtractor context){
        var client=Minecraft.getInstance();
        if(!visible()||client.player==null||client.gui.hud.isHidden())return;
        long remaining=STATE.remainingMillis();if(remaining<=0)return;
        var bounds=bounds(client);draw(context,bounds.x(),bounds.y(),STATE.fraction(),remaining);
    }
    public static void preview(GuiGraphicsExtractor context,Minecraft client){if(visible()){var b=bounds(client);example(context,b.x(),b.y());}}
    public static void example(GuiGraphicsExtractor context,int x,int y){draw(context,x,y,2f/3,10000);}
    private static void draw(GuiGraphicsExtractor c,int x,int y,float fraction,long remaining){
        prepare();
        circle(c,x+5,y+5,SIZE-10,0xFF171B22);
        ring(c,x,y,CooldownRing.STEPS,LINE);
        int step=Math.clamp((int)Math.ceil(fraction*CooldownRing.STEPS),1,CooldownRing.STEPS);
        ring(c,x,y,step,remaining<=3000?RED:BRAND);
        c.item(sword,x+20,y+10);
        centered(c,"COMBAT",x+SIZE/2,y+29,INK,.75f,true);
        centered(c,((remaining+999)/1000)+"s",x+SIZE/2,y+40,remaining<=3000?RED:BRAND,.85f,true);
    }
    private static void centered(GuiGraphicsExtractor c,String label,int x,int y,int color,float size,boolean bold){
        var font=Minecraft.getInstance().font;var text=UiTypography.text(label,size,bold);
        c.text(font,text,x-font.width(text)/2,y,color,false);
    }
    private static void ring(GuiGraphicsExtractor c,int x,int y,int frame,int color){
        c.blit(RenderPipelines.GUI_TEXTURED,ATLAS,x,y,(frame%COLUMNS)*SIZE,(frame/COLUMNS)*SIZE,SIZE,SIZE,SIZE,SIZE,ATLAS_WIDTH,ATLAS_HEIGHT,color);
    }
    private static void prepare(){
        if(texture!=null)return;
        var image=new NativeImage(ATLAS_WIDTH,ATLAS_HEIGHT,true);
        for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++){
            int alpha=CooldownRing.alpha(x,y);if(alpha==0)continue;
            int first=Math.max(1,(int)Math.ceil(CooldownRing.angle(x,y)/(Math.PI*2)*CooldownRing.STEPS));
            for(int step=first;step<=CooldownRing.STEPS;step++)image.setPixel(step%COLUMNS*SIZE+x,step/COLUMNS*SIZE+y,(alpha<<24)|0xFFFFFF);
        }
        texture=new DynamicTexture(()->"axial/combat_cooldown",image);
        Minecraft.getInstance().getTextureManager().register(ATLAS,texture);texture.upload();
        sword=new ItemStack(Items.DIAMOND_SWORD);
    }
}
