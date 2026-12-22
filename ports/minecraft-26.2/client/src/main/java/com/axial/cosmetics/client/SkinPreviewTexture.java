package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;

final class SkinPreviewTexture implements AutoCloseable {
    private final Identifier id=Identifier.fromNamespaceAndPath("axial_cosmetics","skin-library/"+java.util.UUID.randomUUID());
    private boolean registered;
    PlayerSkin upload(int[] pixels,MinecraftSkinService.Variant variant){
        var image=new NativeImage(64,64,false);
        for(int y=0;y<64;y++)for(int x=0;x<64;x++)image.setPixel(x,y,pixels[y*64+x]);
        var texture=new DynamicTexture(()->"Skin library",image);
        Minecraft.getInstance().getTextureManager().register(id,texture);registered=true;texture.upload();
        return skin(variant);
    }
    PlayerSkin skin(MinecraftSkinService.Variant variant){return new PlayerSkin(new ClientAsset.ResourceTexture(id,id),null,null,variant==MinecraftSkinService.Variant.SLIM?PlayerModelType.SLIM:PlayerModelType.WIDE,false);}
    @Override public void close(){if(registered){Minecraft.getInstance().getTextureManager().release(id);registered=false;}}
}
