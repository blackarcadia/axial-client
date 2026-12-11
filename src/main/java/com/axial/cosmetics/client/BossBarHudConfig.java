package com.axial.cosmetics.client;

import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

/** Positions belong to numbered bar slots; server UUIDs are deliberately not persisted. */
public final class BossBarHudConfig {
    record Position(int x,int y) {}
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Map<Integer,Position> positions=new HashMap<>();
    private BossBarHudConfig() {}
    private static Path path(){return FabricLoader.getInstance().getConfigDir().resolve("axial-cosmetics-boss-bars.json");}
    public static void load(){load(path());}
    static void load(Path file){
        positions.clear();if(!Files.exists(file))return;
        try(var reader=Files.newBufferedReader(file)){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            for(var entry:root.entrySet()){
                int slot=Integer.parseInt(entry.getKey());var p=GSON.fromJson(entry.getValue(),Position.class);
                if(slot>=0&&slot<256&&p!=null&&p.x()>=0&&p.y()>=0)positions.put(slot,p);
            }
        }catch(IOException|RuntimeException ex){positions.clear();org.slf4j.LoggerFactory.getLogger(BossBarHudConfig.class).warn("Could not load boss bar positions",ex);}
    }
    public static void save(){save(path());}
    static void save(Path file){
        Path temporary=null;
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());temporary=Files.createTempFile(file.toAbsolutePath().getParent(),"boss-bars-",".tmp");
            Files.writeString(temporary,GSON.toJson(positions));Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING);
        }catch(IOException ex){org.slf4j.LoggerFactory.getLogger(BossBarHudConfig.class).warn("Could not save boss bar positions",ex);}
        finally{if(temporary!=null)try{Files.deleteIfExists(temporary);}catch(IOException ignored){}}
    }
    static void setPosition(int slot,int x,int y){if(slot>=0&&slot<256)positions.put(slot,new Position(Math.max(0,x),Math.max(0,y)));}
    static HudSnap.Box bounds(int slot,int titleWidth,int screenWidth,int screenHeight){
        int width=Math.max(182,titleWidth),height=14;
        var saved=positions.get(slot);
        int x=saved==null?screenWidth/2-width/2:saved.x(),y=saved==null?3+slot*19:saved.y();
        return new HudSnap.Box(Math.clamp(x,0,Math.max(0,screenWidth-width)),Math.clamp(y,0,Math.max(0,screenHeight-height)),width,height);
    }
}
