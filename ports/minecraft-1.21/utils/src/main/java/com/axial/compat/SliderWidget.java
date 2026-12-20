package com.axial.compat;

import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** Exposes the value update needed by Axial's custom slider tracks. */
public abstract class SliderWidget extends net.minecraft.client.gui.widget.SliderWidget {
    protected SliderWidget(int x,int y,int width,int height,Text text,double value){super(x,y,width,height,text,value);}
    protected final void setValue(double next) {
        double previous=value;value=MathHelper.clamp(next,0d,1d);
        if(previous!=value)applyValue();
        updateMessage();
    }
}
