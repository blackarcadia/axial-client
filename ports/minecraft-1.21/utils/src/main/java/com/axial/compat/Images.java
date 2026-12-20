package com.axial.compat;

import net.minecraft.client.texture.NativeImage;

public final class Images {
    private Images() {}
    public static void setColor(NativeImage image,int x,int y,int argb) {
        image.setColor(x,y,(argb&0xFF00FF00)|((argb&255)<<16)|((argb>>>16)&255));
    }
}
