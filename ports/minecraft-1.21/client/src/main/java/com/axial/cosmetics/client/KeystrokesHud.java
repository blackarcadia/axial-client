package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import static com.axial.cosmetics.client.ModMenuUi.*;

public final class KeystrokesHud {
    public record Bounds(int x,int y,int width,int height){public boolean contains(double x,double y){return x>=this.x&&x<this.x+width&&y>=this.y&&y<this.y+height;}}
    private static final float[] PRESS = new float[6];
    private static final float[] EXAMPLE_PRESS = {1,0,0,0,1,0};
    private static long lastFrame;
    private KeystrokesHud(){}
    public static Bounds bounds(MinecraftClient client){return new Bounds(KeystrokesConfig.x(client.getWindow().getScaledWidth()),KeystrokesConfig.y(client.getWindow().getScaledHeight()),KeystrokesConfig.width(),KeystrokesConfig.height());}
    public static void render(DrawContext context){
        var client=MinecraftClient.getInstance();
        if(!KeystrokesConfig.enabled()||client.player==null||client.options.hudHidden||client.currentScreen!=null||KeystrokesConfig.visibleMask()==0){
            lastFrame=0;
            java.util.Arrays.fill(PRESS,0);
            return;
        }
        int pressed=0;
        if(client.isWindowFocused()){
            var window=client.getWindow();
            if(KeystrokesConfig.visible(0)&&InputUtil.isKeyPressed(window.getHandle(),GLFW.GLFW_KEY_W))pressed|=1;
            if(KeystrokesConfig.visible(1)&&InputUtil.isKeyPressed(window.getHandle(),GLFW.GLFW_KEY_A))pressed|=2;
            if(KeystrokesConfig.visible(2)&&InputUtil.isKeyPressed(window.getHandle(),GLFW.GLFW_KEY_S))pressed|=4;
            if(KeystrokesConfig.visible(3)&&InputUtil.isKeyPressed(window.getHandle(),GLFW.GLFW_KEY_D))pressed|=8;
            if(KeystrokesConfig.mouse()){
                if(KeystrokesConfig.visible(4)&&GLFW.glfwGetMouseButton(window.getHandle(),GLFW.GLFW_MOUSE_BUTTON_LEFT)==GLFW.GLFW_PRESS)pressed|=16;
                if(KeystrokesConfig.visible(5)&&GLFW.glfwGetMouseButton(window.getHandle(),GLFW.GLFW_MOUSE_BUTTON_RIGHT)==GLFW.GLFW_PRESS)pressed|=32;
            }
        }
        long now=System.nanoTime();
        float elapsed=lastFrame==0?0:Math.min((now-lastFrame)/1_000_000_000f,.1f);
        float blend=lastFrame==0?1:1-(float)Math.exp(-elapsed/.045f);
        lastFrame=now;
        for(int bit=0;bit<PRESS.length;bit++){
            float target=(pressed&(1<<bit))!=0?1:0;
            PRESS[bit]+=(target-PRESS[bit])*blend;
        }
        var b=bounds(client);draw(context,b.x(),b.y(),PRESS);
    }
    public static void preview(DrawContext c,MinecraftClient client){if(KeystrokesConfig.enabled()){var b=bounds(client);draw(c,b.x(),b.y(),EXAMPLE_PRESS);}}
    public static void example(DrawContext c,int x,int y){draw(c,x,y,EXAMPLE_PRESS);}
    private static void draw(DrawContext c,int x,int y,float[] pressed){
        var keys=KeystrokesConfig.layout().keys();
        var font=MinecraftClient.getInstance().textRenderer;
        c.getMatrices().push();c.getMatrices().translate(x,y,0);c.getMatrices().scale(KeystrokesConfig.scale(),KeystrokesConfig.scale(),1);
        try{for(var key:keys){
            float amount=pressed[key.bit()];
            float opacity=KeystrokesConfig.opacity();
            int accent=ChromaColor.resolve(KeystrokesConfig.pressedColor());
            int fill=mixColor(PANEL,accent,amount*.72f);
            int edge=mixColor(DIVIDER,accent,amount*.85f);
            // Keep the fine edge inside the key's bounds so HUD dragging and scaling stay exact.
            frame(c,new ModMenuLayout.Rect(key.x(),key.y(),key.width(),key.height()),
                    alpha(edge,opacity*.85f),alpha(fill,opacity));
            int inset=key.bit()<4?7:11;
            rounded(c,key.x()+inset,key.y()+key.height()-4,key.width()-inset*2,1,
                    alpha(mixColor(accent,INK,.35f),opacity*amount));
            var label=UiTypography.text(key.label(),key.bit()<4?1:.75f,key.bit()<4);
            int ink=ChromaColor.resolve(KeystrokesConfig.textColor(key.bit()));
            c.drawText(font,label,key.x()+(key.width()-font.getWidth(label))/2,
                    key.y()+(key.height()-font.fontHeight)/2-1,ink,false);
        }}finally{c.getMatrices().pop();}
    }
    private static int alpha(int color,float opacity){
        return (Math.round(Math.clamp(opacity,0,1)*255)<<24)|(color&0xFFFFFF);
    }
}
