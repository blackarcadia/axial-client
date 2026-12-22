package com.axial.cosmetics.client;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

/** Public Java username lookup. No account credentials are used or sent. */
final class PlayerSkinLookup {
    record Response(int status,byte[] body){}
    record Result(String name,UUID uuid,MinecraftSkinService.Current skin){}
    interface Download {Response get(URI uri,int limit)throws Exception;}
    interface Defaults {MinecraftSkinService.Current get(UUID uuid)throws Exception;}
    private final Download download;
    private final Defaults defaults;
    PlayerSkinLookup(){this(PlayerSkinLookup::request,DefaultSkinImage::load);}
    PlayerSkinLookup(Download download,Defaults defaults){this.download=download;this.defaults=defaults;}
    Result lookup(String input)throws Exception{
        String username=input.strip();
        if(!username.matches("[A-Za-z0-9_]{1,16}"))throw error("Enter a Java username (1–16 letters, numbers or underscores).");
        var profile=json(get(URI.create("https://api.minecraftservices.com/minecraft/profile/lookup/name/"+username),64*1024));
        String id=profile.get("id").getAsString();
        if(!id.matches("[0-9a-fA-F]{32}"))throw error("Minecraft returned an invalid player profile.");
        UUID uuid=UUID.fromString(id.replaceFirst("(.{8})(.{4})(.{4})(.{4})(.{12})","$1-$2-$3-$4-$5"));
        String name=profile.has("name")?profile.get("name").getAsString():username;
        if(!name.matches("[A-Za-z0-9_]{1,16}"))throw error("Minecraft returned an invalid player name.");
        var session=json(get(URI.create("https://sessionserver.mojang.com/session/minecraft/profile/"+id+"?unsigned=true"),64*1024));
        if(!id.equalsIgnoreCase(session.get("id").getAsString()))throw error("Minecraft returned a different player. Try again.");
        if(session.has("properties"))for(var property:session.getAsJsonArray("properties")){
            var value=property.getAsJsonObject();if(!"textures".equals(value.get("name").getAsString()))continue;
            String encoded=value.get("value").getAsString();if(encoded.length()>64*1024)throw error("Minecraft returned an invalid skin response.");
            var decoded=json(Base64.getDecoder().decode(encoded));
            if(decoded.has("profileId")&&!id.equalsIgnoreCase(decoded.get("profileId").getAsString()))throw error("Minecraft returned a different skin profile. Try again.");
            var textures=decoded.getAsJsonObject("textures");
            if(textures==null||!textures.has("SKIN"))break;
            var skin=textures.getAsJsonObject("SKIN");URI url=textureUri(skin.get("url").getAsString());
            var variant=skin.has("metadata")&&skin.getAsJsonObject("metadata").has("model")&&"slim".equals(skin.getAsJsonObject("metadata").get("model").getAsString())?MinecraftSkinService.Variant.SLIM:MinecraftSkinService.Variant.CLASSIC;
            var png=MinecraftSkinService.read(get(url,MinecraftSkinService.MAX_PNG_BYTES));
            if(png.height()==32)variant=MinecraftSkinService.Variant.CLASSIC;
            return new Result(name,uuid,new MinecraftSkinService.Current(png,variant));
        }
        return new Result(name,uuid,defaults.get(uuid));
    }
    static URI textureUri(String source)throws MinecraftSkinService.SkinError{
        try{
            URI uri=URI.create(source);
            if(!Set.of("https","http").contains(uri.getScheme())||!"textures.minecraft.net".equalsIgnoreCase(uri.getHost())||uri.getRawUserInfo()!=null||uri.getPort()!=-1||!uri.getPath().matches("/texture/[0-9a-fA-F]{32,128}"))throw new IllegalArgumentException();
            return URI.create("https://textures.minecraft.net"+uri.getPath());
        }catch(RuntimeException ex){throw error("Minecraft returned an invalid skin address.");}
    }
    private byte[] get(URI uri,int limit)throws Exception{
        var response=download.get(uri,limit);
        if(response.status()==404||response.status()==204)throw error("No Java player found with that username.");
        if(response.status()==429)throw error("Too many lookups. Wait a moment and try again.");
        if(response.status()!=200)throw error("Could not fetch the skin from Minecraft. Try again later.");
        if(response.body().length>limit)throw error("Minecraft returned an oversized skin response.");
        return response.body();
    }
    private static JsonObject json(byte[] data)throws MinecraftSkinService.SkinError{
        try{return JsonParser.parseString(new String(data,StandardCharsets.UTF_8)).getAsJsonObject();}
        catch(RuntimeException ex){throw error("Minecraft returned an invalid skin response.");}
    }
    private static MinecraftSkinService.SkinError error(String message){return new MinecraftSkinService.SkinError(message);}
    private static Response request(URI uri,int limit)throws Exception{
        if(!"https".equals(uri.getScheme())||!Set.of("api.minecraftservices.com","sessionserver.mojang.com","textures.minecraft.net").contains(uri.getHost()))throw error("Unsupported skin service.");
        var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NEVER).build();
        var request=HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(20)).header("User-Agent","AxialClient-Skins").GET().build();
        var response=client.send(request,HttpResponse.BodyHandlers.ofInputStream());
        try(var body=response.body()){return new Response(response.statusCode(),body.readNBytes(limit+1));}
    }
}
