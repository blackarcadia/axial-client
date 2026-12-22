package com.axial.cosmetics.client;

import com.google.gson.JsonParser;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import javax.imageio.ImageIO;

/** Minecraft account skin operations. Tokens only travel to Minecraft Services. */
final class MinecraftSkinService {
    static final int MAX_PNG_BYTES=1024*1024;
    enum Variant { CLASSIC("classic"), SLIM("slim"); final String api; Variant(String api){this.api=api;} }
    record Skin(byte[] png,int height) {}
    record Current(Skin skin,Variant variant){}
    record Reply(int status,String body) {}
    interface Transport { Reply send(String token,String method,String path,String contentType,byte[] body) throws Exception; }
    static final class SkinError extends IOException { SkinError(String message){super(message);} }
    private final Transport transport;
    MinecraftSkinService(){this(MinecraftSkinService::request);}
    MinecraftSkinService(Transport transport){this.transport=transport;}

    static Skin read(Path path) throws IOException {
        if(!Files.isRegularFile(path)||Files.size(path)>MAX_PNG_BYTES)throw new SkinError("Choose a PNG skin under 1 MB.");
        byte[] bytes;
        try(var input=Files.newInputStream(path)){bytes=input.readNBytes(MAX_PNG_BYTES+1);}
        return read(bytes);
    }
    static Skin read(byte[] bytes) throws IOException {
        if(bytes.length>MAX_PNG_BYTES||bytes.length<24||!Arrays.equals(Arrays.copyOf(bytes,8),new byte[]{(byte)137,80,78,71,13,10,26,10}))throw new SkinError("Choose a valid PNG skin.");
        // Validate dimensions before decoding pixel data.
        var header=java.nio.ByteBuffer.wrap(bytes);
        int width=header.getInt(16),height=header.getInt(20);
        if(width!=64||(height!=64&&height!=32))throw new SkinError("Skins must be 64 x 64 or 64 x 32 pixels.");
        var image=ImageIO.read(new ByteArrayInputStream(bytes));
        if(image==null||image.getWidth()!=width||image.getHeight()!=height)throw new SkinError("Choose a valid PNG skin.");
        return new Skin(bytes,height);
    }

    void upload(String token,UUID account,Skin skin,Variant variant) throws Exception {
        if(skin.height()==32&&variant==Variant.SLIM)throw new SkinError("Legacy 64 x 32 skins use the Classic model.");
        verify(token,account);
        String boundary="AxialSkin"+UUID.randomUUID().toString().replace("-","");
        var body=new ByteArrayOutputStream();
        body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"variant\"\r\n\r\n"+variant.api+"\r\n--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"skin.png\"\r\nContent-Type: image/png\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        body.write(skin.png());body.write(("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        check(transport.send(token,"POST","/minecraft/profile/skins","multipart/form-data; boundary="+boundary,body.toByteArray()));
    }
    void reset(String token,UUID account) throws Exception {
        verify(token,account);
        check(transport.send(token,"DELETE","/minecraft/profile/skins/active",null,new byte[0]));
    }
    private Reply verify(String token,UUID account) throws Exception {
        if(token==null||token.isBlank())throw new SkinError("Sign in to this Microsoft account again.");
        Reply reply=transport.send(token,"GET","/minecraft/profile",null,new byte[0]);check(reply);
        try {
            String id=JsonParser.parseString(reply.body()).getAsJsonObject().get("id").getAsString();
            if(!id.replace("-","").equalsIgnoreCase(account.toString().replace("-","")))throw new IllegalArgumentException();
        }catch(RuntimeException ex){throw new SkinError("Account identity changed. Reconnect this account.");}
        return reply;
    }
    Current current(String token,UUID account)throws Exception{
        Reply reply=verify(token,account);
        var profile=JsonParser.parseString(reply.body()).getAsJsonObject();
        if(!profile.has("skins"))return null;
        for(var element:profile.getAsJsonArray("skins")){
            var skin=element.getAsJsonObject();if(!"ACTIVE".equals(skin.get("state").getAsString()))continue;
            URI source=URI.create(skin.get("url").getAsString());
            if(!"textures.minecraft.net".equalsIgnoreCase(source.getHost())||source.getRawUserInfo()!=null||source.getPort()!=-1||!source.getPath().matches("/texture/[0-9a-fA-F]{32,128}"))throw new SkinError("Minecraft returned an invalid skin address.");
            URI secure=URI.create("https://textures.minecraft.net"+source.getPath());
            var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).followRedirects(HttpClient.Redirect.NEVER).build();
            var request=HttpRequest.newBuilder(secure).timeout(Duration.ofSeconds(30)).GET().build();
            var response=client.send(request,HttpResponse.BodyHandlers.ofInputStream());
            try(var body=response.body()){
                if(response.statusCode()!=200)throw new SkinError("Could not download the current skin. Try again later.");
                return new Current(read(body.readNBytes(MAX_PNG_BYTES+1)),"SLIM".equalsIgnoreCase(skin.get("variant").getAsString())?Variant.SLIM:Variant.CLASSIC);
            }
        }
        return null;
    }
    private static void check(Reply reply) throws SkinError {
        if(reply.status()>=200&&reply.status()<300)return;
        throw new SkinError(switch(reply.status()){
            case 401 -> "Sign-in expired. Reconnect this Microsoft account.";
            case 403 -> "Minecraft denied this change. Check your account and try again.";
            case 429 -> "Too many skin changes. Wait a moment and try again.";
            case 400 -> "Minecraft could not use this skin. Check the PNG and model.";
            default -> "Minecraft skin services are unavailable. Try again later.";
        });
    }
    private static Reply request(String token,String method,String path,String contentType,byte[] body) throws Exception {
        var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).followRedirects(HttpClient.Redirect.NEVER).build();
        var request=HttpRequest.newBuilder(URI.create("https://api.minecraftservices.com"+path)).timeout(Duration.ofSeconds(30))
                .header("Authorization","Bearer "+token).header("Accept","application/json").header("User-Agent","AxialClient");
        if(contentType!=null)request.header("Content-Type",contentType);
        var response=client.send(request.method(method,body.length==0?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofByteArray(body)).build(),HttpResponse.BodyHandlers.ofInputStream());
        try(var stream=response.body()){
            byte[] bytes=stream.readNBytes(256*1024+1);
            if(bytes.length>256*1024)throw new SkinError("Minecraft returned an invalid response. Try again later.");
            return new Reply(response.statusCode(),new String(bytes,java.nio.charset.StandardCharsets.UTF_8));
        }
    }
}
