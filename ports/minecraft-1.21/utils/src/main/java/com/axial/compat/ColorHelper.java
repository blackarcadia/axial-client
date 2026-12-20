package com.axial.compat;

import net.minecraft.util.math.MathHelper;

/** Packed ARGB operations used by the shared UI on the older color API. */
public final class ColorHelper {
    private ColorHelper() {}
    public static int channelFromFloat(float value){return MathHelper.clamp((int)(value*255),0,255);}
    public static int getAlpha(int color){return color>>>24;}
    public static float getAlphaFloat(int color){return getAlpha(color)/255f;}
    public static int getWhite(float alpha){return (channelFromFloat(alpha)<<24)|0xFFFFFF;}
    public static int getArgb(int a,int r,int g,int b){return (a<<24)|(r<<16)|(g<<8)|b;}
    public static int fromFloats(float a,float r,float g,float b){return getArgb(channelFromFloat(a),channelFromFloat(r),channelFromFloat(g),channelFromFloat(b));}
    public static int withAlpha(int alpha,int color){return (alpha<<24)|(color&0xFFFFFF);}
    public static int withAlpha(float alpha,int color){return withAlpha(channelFromFloat(alpha),color);}
    public static int scaleRgb(int color,float scale){return getArgb(getAlpha(color),MathHelper.clamp((int)(((color>>16)&255)*scale),0,255),MathHelper.clamp((int)(((color>>8)&255)*scale),0,255),MathHelper.clamp((int)((color&255)*scale),0,255));}
}
