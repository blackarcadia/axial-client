package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

final class SkinPreviewTexture implements AutoCloseable {
    private final Identifier id=Identifier.of("axial_cosmetics","skin-library/"+java.util.UUID.randomUUID());
    private boolean registered;
    SkinTextures upload(int[] pixels,MinecraftSkinService.Variant variant){
        var image=new NativeImage(64,64,false);
        for(int y=0;y<64;y++)for(int x=0;x<64;x++)image.setColorArgb(x,y,pixels[y*64+x]);
        var texture=new NativeImageBackedTexture(()->"Skin library",image);
        MinecraftClient.getInstance().getTextureManager().registerTexture(id,texture);registered=true;texture.upload();
        return skin(variant);
    }
    SkinTextures skin(MinecraftSkinService.Variant variant){return new SkinTextures(new AssetInfo.TextureAssetInfo(id,id),null,null,variant==MinecraftSkinService.Variant.SLIM?PlayerSkinType.SLIM:PlayerSkinType.WIDE,false);}
    @Override public void close(){if(registered){MinecraftClient.getInstance().getTextureManager().destroyTexture(id);registered=false;}}
}
