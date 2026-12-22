package com.axial.cosmetics.client;

import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

/** Expand legacy mirrored limbs into the modern skin layout for the local preview. */
final class SkinPreviewPixels {
    static int[] decode(MinecraftSkinService.Skin skin) throws Exception {
        var image=ImageIO.read(new ByteArrayInputStream(skin.png()));
        int[] pixels=new int[64*64];image.getRGB(0,0,64,skin.height(),pixels,0,64);
        if(skin.height()==32){
            int[][] copies={{4,16,16,32,4,4},{8,16,16,32,4,4},{0,20,24,32,4,12},{4,20,16,32,4,12},{8,20,8,32,4,12},{12,20,16,32,4,12},{44,16,-8,32,4,4},{48,16,-8,32,4,4},{40,20,0,32,4,12},{44,20,-8,32,4,12},{48,20,-16,32,4,12},{52,20,-8,32,4,12}};
            for(int[] r:copies)for(int y=0;y<r[5];y++)for(int x=0;x<r[4];x++)pixels[(r[1]+r[3]+y)*64+r[0]+r[2]+x]=pixels[(r[1]+y)*64+r[0]+r[4]-1-x];
            boolean transparent=false;
            for(int y=0;y<32;y++)for(int x=32;x<64;x++)if((pixels[y*64+x]>>>24)<128)transparent=true;
            if(!transparent)for(int y=0;y<32;y++)for(int x=32;x<64;x++)pixels[y*64+x]&=0xffffff;
        }
        for(int[] r:new int[][]{{0,0,32,16},{0,16,64,32},{16,48,48,64}})
            for(int y=r[1];y<r[3];y++)for(int x=r[0];x<r[2];x++)pixels[y*64+x]|=0xff000000;
        return pixels;
    }
}
