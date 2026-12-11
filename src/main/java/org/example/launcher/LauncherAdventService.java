package org.example.launcher;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Shares the game's verified Advent API. Minecraft tokens go only to Mojang. */
final class LauncherAdventService {
    static final URI API=URI.create("https://api.axialclient.com/v1/feedback/"),JOIN=URI.create("https://sessionserver.mojang.com/session/minecraft/join");
    record Status(UUID account,int available,Set<Integer> claimed,List<String> rewards,long nextUnlock,long serverTime) {
        boolean claimable(int day){return day>=1&&day<=available&&!claimed.contains(day)&&!rewards.get(day-1).isEmpty();}
    }
    static final class Failure extends IOException {final int status;Failure(String message,int status){super(message);this.status=status;}}
    @FunctionalInterface interface Transport {JsonObject send(URI uri,JsonObject body,String bearer)throws IOException;}
    private final Transport transport;
    private String token="",minecraftToken="";private UUID account;private long expires;
    LauncherAdventService(){this(LauncherAdventService::http);}
    LauncherAdventService(Transport transport){this.transport=transport;}
    boolean visible()throws IOException {
        var value=transport.send(URI.create("https://api.axialclient.com/v1/cosmetics"),null,"").get("adventVisible");
        return value!=null&&value.isJsonPrimitive()&&value.getAsJsonPrimitive().isBoolean()&&value.getAsBoolean();
    }
    Status status(AuthResult login)throws IOException {return parseStatus(request(login,"advent_status",new JsonObject()),uuid(login.uuid));}
    String claim(AuthResult login,int day)throws IOException {
        if(day<1||day>12)throw new IOException("Choose a door from 1 to 12.");
        var body=new JsonObject();body.addProperty("day",day);var response=request(login,"advent_claim",body);
        if(!uuid(login.uuid).equals(uuid(response.get("uuid").getAsString())))throw new IOException("Account changed. Reopen the calendar.");
        String cosmetic=response.get("cosmetic").getAsString();if(!cosmetic.matches("[a-z0-9_]{1,64}"))throw new IOException("Invalid reward response.");return cosmetic;
    }
    private JsonObject request(AuthResult login,String action,JsonObject body)throws IOException {
        authenticate(login);
        try {return transport.send(API.resolve(action),body,token);}
        catch(Failure ex){if(ex.status!=401)throw ex;expires=0;authenticate(login);return transport.send(API.resolve(action),body,token);}
    }
    private void authenticate(AuthResult login)throws IOException {
        if(login==null||login.accessToken==null||login.accessToken.isBlank()||login.accessToken.equals("0"))throw new IOException("Select a signed-in Minecraft account on the Play tab first.");
        UUID id=uuid(login.uuid);
        if(id.equals(account)&&login.accessToken.equals(minecraftToken)&&System.currentTimeMillis()<expires)return;
        token="";account=null;expires=0;minecraftToken="";
        String challenge=transport.send(API.resolve("challenge"),new JsonObject(),"").get("challenge").getAsString();
        if(!challenge.matches("[a-f0-9]{40}"))throw new IOException("Could not verify your account. Please retry.");
        var proof=new JsonObject();proof.addProperty("accessToken",login.accessToken);proof.addProperty("selectedProfile",id.toString().replace("-",""));proof.addProperty("serverId",challenge);
        try {transport.send(JOIN,proof,"");}
        catch(IOException ex){throw new IOException("Minecraft could not verify this account. Sign in again on the Play tab.");}
        var body=new JsonObject();body.addProperty("challenge",challenge);body.addProperty("username",login.playerName);
        String verified=transport.send(API.resolve("authenticate"),body,"").get("token").getAsString();
        if(!verified.matches("[a-f0-9]{64}"))throw new IOException("Could not verify your account. Please retry.");
        token=verified;account=id;minecraftToken=login.accessToken;expires=System.currentTimeMillis()+3_000_000;
    }
    static UUID uuid(String id){if(id!=null&&id.matches("[a-fA-F0-9]{32}"))id=id.substring(0,8)+"-"+id.substring(8,12)+"-"+id.substring(12,16)+"-"+id.substring(16,20)+"-"+id.substring(20);return UUID.fromString(id);}
    static Status parseStatus(JsonObject response,UUID expected)throws IOException {
        try {
            UUID id=uuid(response.get("uuid").getAsString());if(!id.equals(expected))throw new IOException("Account changed. Reopen the calendar.");
            int available=response.get("available").getAsInt();if(available<0||available>12)throw new IllegalArgumentException();
            var claimed=new HashSet<Integer>();for(var v:response.getAsJsonArray("claimed")){int day=v.getAsInt();if(day<1||day>12)throw new IllegalArgumentException();claimed.add(day);}
            var rewards=new ArrayList<String>();for(var v:response.getAsJsonArray("rewards")){String reward=v.isJsonNull()?"":v.getAsString();if(!reward.matches("[a-z0-9_]{0,64}"))throw new IllegalArgumentException();rewards.add(reward);}
            if(rewards.size()!=12)throw new IllegalArgumentException();
            return new Status(id,available,Set.copyOf(claimed),List.copyOf(rewards),response.get("nextUnlock").isJsonNull()?0:response.get("nextUnlock").getAsLong(),response.get("serverTime").getAsLong());
        }catch(RuntimeException ex){throw new IOException("The calendar response was invalid. Please retry.",ex);}
    }
    private static JsonObject http(URI uri,JsonObject body,String bearer)throws IOException {
        var connection=(HttpURLConnection)uri.toURL().openConnection();connection.setConnectTimeout(6000);connection.setReadTimeout(12000);connection.setInstanceFollowRedirects(false);
        try {
            if(!bearer.isEmpty())connection.setRequestProperty("Authorization","Bearer "+bearer);
            if(body!=null){connection.setRequestMethod("POST");connection.setDoOutput(true);connection.setRequestProperty("Content-Type","application/json");byte[] bytes=body.toString().getBytes(StandardCharsets.UTF_8);connection.setFixedLengthStreamingMode(bytes.length);try(var out=connection.getOutputStream()){out.write(bytes);}}
            int status=connection.getResponseCode();if(status==204)return new JsonObject();
            if(uri.equals(JOIN)&&status!=200)throw new IOException("Minecraft could not verify this account. Sign in again on the Play tab.");
            var stream=status==200?connection.getInputStream():connection.getErrorStream();if(stream==null)throw new Failure("The calendar is unavailable. Please retry.",status);
            JsonObject response;try(stream){byte[] bytes=stream.readNBytes(2*1024*1024+1);if(bytes.length>2*1024*1024)throw new IOException("Calendar response too large.");try{response=JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();}catch(RuntimeException ex){throw new IOException("The calendar is unavailable. Please retry.");}}
            if(status!=200)throw new Failure(response.has("error")?response.get("error").getAsString():"The calendar is unavailable. Please retry.",status);
            return response;
        }finally{connection.disconnect();}
    }
}
