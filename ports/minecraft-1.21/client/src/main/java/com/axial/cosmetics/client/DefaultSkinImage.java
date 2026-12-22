package com.axial.cosmetics.client;

final class DefaultSkinImage {
    static MinecraftSkinService.Current load(java.util.UUID uuid)throws Exception{
        var skin=net.minecraft.client.util.DefaultSkinHelper.getSkinTextures(uuid);
        var id=skin.texture();
        try(var stream=DefaultSkinImage.class.getResourceAsStream("/assets/"+id.getNamespace()+"/"+id.getPath())){
            if(stream==null)throw new MinecraftSkinService.SkinError("Default player skin is unavailable.");
            var png=MinecraftSkinService.read(stream.readNBytes(MinecraftSkinService.MAX_PNG_BYTES+1));
            return new MinecraftSkinService.Current(png,skin.model()==net.minecraft.client.util.SkinTextures.Model.SLIM?MinecraftSkinService.Variant.SLIM:MinecraftSkinService.Variant.CLASSIC);
        }
    }
}
