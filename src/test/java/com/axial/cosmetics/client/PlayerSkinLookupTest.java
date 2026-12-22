package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import java.net.URI;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class PlayerSkinLookupTest {
    static final String ID="12345678123442348234123456789012",HASH="a".repeat(64);
    static byte[] bytes(String json){return json.getBytes(StandardCharsets.UTF_8);}
    byte[] png(int height)throws Exception{var out=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(64,height,BufferedImage.TYPE_INT_ARGB),"png",out);return out.toByteArray();}
    static String session(String model,String url){
        var texture=new com.google.gson.JsonObject();texture.addProperty("profileId",ID);
        var skin=new com.google.gson.JsonObject();skin.addProperty("url",url);
        if(model!=null){var metadata=new com.google.gson.JsonObject();metadata.addProperty("model",model);skin.add("metadata",metadata);}
        var textures=new com.google.gson.JsonObject();textures.add("SKIN",skin);texture.add("textures",textures);
        String encoded=Base64.getEncoder().encodeToString(bytes(texture.toString()));
        return "{\"id\":\""+ID+"\",\"properties\":[{\"name\":\"textures\",\"value\":\""+encoded+"\"}]}";
    }
    @Test void usernameDownloadsPublicSkinAndPreservesTheSlimModel()throws Exception{
        byte[] original=png(64);var calls=new ArrayList<URI>();
        var lookup=new PlayerSkinLookup((uri,limit)->{
            calls.add(uri);
            if(uri.getHost().equals("api.minecraftservices.com"))return new PlayerSkinLookup.Response(200,bytes("{\"id\":\""+ID+"\",\"name\":\"Player_Name\"}"));
            if(uri.getHost().equals("sessionserver.mojang.com"))return new PlayerSkinLookup.Response(200,bytes(session("slim","http://textures.minecraft.net/texture/"+HASH)));
            return new PlayerSkinLookup.Response(200,original);
        },uuid->{fail("Custom skin must not resolve defaults");return null;});
        var result=lookup.lookup(" Player_Name ");
        assertEquals("Player_Name",result.name());assertEquals(MinecraftSkinService.Variant.SLIM,result.skin().variant());assertArrayEquals(original,result.skin().skin().png());
        assertEquals(3,calls.size());assertTrue(calls.stream().allMatch(uri->uri.getScheme().equals("https")));
        assertEquals("/minecraft/profile/lookup/name/Player_Name",calls.getFirst().getPath());
        assertEquals("textures.minecraft.net",calls.getLast().getHost());
    }
    @Test void missingCustomSkinUsesThatPlayersDefaultModel()throws Exception{
        var expected=new MinecraftSkinService.Current(MinecraftSkinService.read(png(64)),MinecraftSkinService.Variant.CLASSIC);
        var lookup=new PlayerSkinLookup((uri,limit)->new PlayerSkinLookup.Response(200,bytes(uri.getHost().equals("api.minecraftservices.com")?"{\"id\":\""+ID+"\",\"name\":\"DefaultPlayer\"}":"{\"id\":\""+ID+"\",\"properties\":[]}")),uuid->{assertEquals(UUID.fromString("12345678-1234-4234-8234-123456789012"),uuid);return expected;});
        assertSame(expected,lookup.lookup("DefaultPlayer").skin());
        assertNotNull(DefaultSkinImage.load(UUID.fromString("12345678-1234-4234-8234-123456789012")).skin());
    }
    @Test void invalidNamesDoNotMakeNetworkRequests()throws Exception{
        var lookup=new PlayerSkinLookup((uri,limit)->{fail("Invalid names must fail before HTTP");return null;},uuid->null);
        for(String value:List.of("","a/b","hello world","abcdefghijklmnopq","https://test","a\nb"))assertThrows(MinecraftSkinService.SkinError.class,()->lookup.lookup(value));
    }
    @Test void missingPlayersAndRateLimitsHaveClearMessages()throws Exception{
        var missing=new PlayerSkinLookup((uri,limit)->new PlayerSkinLookup.Response(404,new byte[0]),uuid->null);
        assertTrue(assertThrows(MinecraftSkinService.SkinError.class,()->missing.lookup("Unknown")).getMessage().contains("No Java player"));
        var limited=new PlayerSkinLookup((uri,limit)->new PlayerSkinLookup.Response(429,new byte[0]),uuid->null);
        assertTrue(assertThrows(MinecraftSkinService.SkinError.class,()->limited.lookup("Player")).getMessage().contains("Wait"));
    }
    @Test void unexpectedTextureHostsAndMismatchedProfilesAreRejected()throws Exception{
        for(String url:List.of("https://example.com/skin.png","file:///secret","https://textures.minecraft.net.evil/texture/"+HASH,"https://textures.minecraft.net@evil.test/texture/"+HASH))assertThrows(MinecraftSkinService.SkinError.class,()->PlayerSkinLookup.textureUri(url));
        var mismatch=new PlayerSkinLookup((uri,limit)->new PlayerSkinLookup.Response(200,bytes(uri.getHost().equals("api.minecraftservices.com")?"{\"id\":\""+ID+"\",\"name\":\"Player\"}":"{\"id\":\"00000000000000000000000000000000\",\"properties\":[]}")),uuid->null);
        assertThrows(MinecraftSkinService.SkinError.class,()->mismatch.lookup("Player"));
    }
    @Test void oversizedResponsesAreRejected()throws Exception{
        var lookup=new PlayerSkinLookup((uri,limit)->new PlayerSkinLookup.Response(200,new byte[limit+1]),uuid->null);
        assertThrows(MinecraftSkinService.SkinError.class,()->lookup.lookup("Player"));
    }
}
