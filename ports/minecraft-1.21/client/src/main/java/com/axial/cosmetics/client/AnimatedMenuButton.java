package com.axial.cosmetics.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;


/** A short visual press pulse; actions and hit boxes respond immediately. */
abstract class AnimatedMenuButton extends ButtonWidget {
    // A screen may rebuild its widgets after changing a setting. Keep the pulse
    // with the screen so the replacement button can finish the same animation.
    private static final java.util.Map<net.minecraft.client.gui.screen.Screen,java.util.Map<PressKey,Long>> PRESSES=new java.util.WeakHashMap<>();
    private record PressKey(Class<?> type,String label,int x,int y) {}
    private final String pressLabel;
    private PressKey pressKey(){return new PressKey(getClass(),pressLabel,getX(),getY());}
    private java.util.Map<PressKey,Long> presses(){
        return PRESSES.computeIfAbsent(net.minecraft.client.MinecraftClient.getInstance().currentScreen,screen->new java.util.HashMap<>());
    }
    protected AnimatedMenuButton(int x,int y,int w,int h,net.minecraft.text.Text text,PressAction action,NarrationSupplier narration) {
        super(x,y,w,h,text,action,narration);
        pressLabel=text.getString();
    }
    @Override public void onPress() {
        long now=System.nanoTime();var pulses=presses();
        pulses.values().removeIf(time->now-time>=140_000_000L);
        pulses.put(pressKey(),now);super.onPress();
    }
    @Override protected final void renderWidget(DrawContext c,int mx,int my,float delta) {
        double t=(System.nanoTime()-presses().getOrDefault(pressKey(),0L))/140_000_000.0;
        float scale=1-(float)(t>=0&&t<1?.035*Math.sin(Math.PI*t):0);
        c.getMatrices().push();
        try {
            float cx=getX()+getWidth()/2f,cy=getY()+getHeight()/2f;
            c.getMatrices().translate(cx,cy,0);c.getMatrices().scale(scale,scale,1);c.getMatrices().translate(-cx,-cy,0);
            drawContents(c,mx,my,delta);
        } finally {c.getMatrices().pop();}
    }
    protected abstract void drawContents(DrawContext c,int mx,int my,float delta);
}
