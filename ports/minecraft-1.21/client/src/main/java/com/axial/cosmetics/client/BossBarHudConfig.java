package com.axial.cosmetics.client;

import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

/** Preferences follow stable numbered slots, without persisting server UUIDs. */
public final class BossBarHudConfig {
    record Position(int x,int y) {}
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Map<Integer,Position> positions=new HashMap<>();
    private static final Set<Integer> hidden=new HashSet<>();
    private static final Map<Integer,Integer> colors=new HashMap<>();
    private static boolean enabled=true;
    private BossBarHudConfig() {}
    private static boolean valid(int slot){return slot>=0&&slot<256;}
    private static Path path(){return FabricLoader.getInstance().getConfigDir().resolve("axial-cosmetics-boss-bars.json");}
    public static void load(){load(path());}
    static void load(Path file){
        reset();if(!Files.exists(file))return;
        try(var reader=Files.newBufferedReader(file)){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            boolean modern=root.has("positions")||root.has("enabled")||root.has("hidden")||root.has("colors");
            if(root.has("enabled"))enabled=root.get("enabled").getAsBoolean();
            var saved=modern?(root.has("positions")?root.getAsJsonObject("positions"):new JsonObject()):root;
            for(var entry:saved.entrySet()){
                int slot=Integer.parseInt(entry.getKey());var p=GSON.fromJson(entry.getValue(),Position.class);
                if(valid(slot)&&p!=null&&p.x()>=0&&p.y()>=0)positions.put(slot,p);
            }
            if(root.has("hidden"))for(var value:root.getAsJsonArray("hidden")){int slot=value.getAsInt();if(valid(slot))hidden.add(slot);}
            if(root.has("colors"))for(var entry:root.getAsJsonObject("colors").entrySet()){
                int slot=Integer.parseInt(entry.getKey());if(valid(slot))colors.put(slot,ChromaColor.opaque(entry.getValue().getAsInt()));
            }
        }catch(IOException|RuntimeException ex){reset();org.slf4j.LoggerFactory.getLogger(BossBarHudConfig.class).warn("Could not load boss bar settings",ex);}
    }
    public static void save(){save(path());}
    static void save(Path file){
        Path temporary=null;
        try {
            var root=new JsonObject();root.addProperty("enabled",enabled);root.add("positions",GSON.toJsonTree(positions));
            root.add("hidden",GSON.toJsonTree(hidden));root.add("colors",GSON.toJsonTree(colors));
            Files.createDirectories(file.toAbsolutePath().getParent());temporary=Files.createTempFile(file.toAbsolutePath().getParent(),"boss-bars-",".tmp");
            Files.writeString(temporary,GSON.toJson(root));Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING);
        }catch(IOException ex){org.slf4j.LoggerFactory.getLogger(BossBarHudConfig.class).warn("Could not save boss bar settings",ex);}
        finally{if(temporary!=null)try{Files.deleteIfExists(temporary);}catch(IOException ignored){}}
    }
    public static boolean enabled(){return enabled;}
    public static void toggle(){enabled=!enabled;save();}
    static void setEnabled(boolean value){enabled=value;}
    static boolean visible(int slot){return !hidden.contains(slot);}
    static void setVisible(int slot,boolean value){if(valid(slot)){if(value)hidden.remove(slot);else hidden.add(slot);}}
    static Integer color(int slot){return colors.get(slot);}
    static int color(int slot,int fallback){return colors.getOrDefault(slot,fallback);}
    static void setColor(int slot,int value){if(valid(slot))colors.put(slot,ChromaColor.opaque(value));}
    static void clearColor(int slot){colors.remove(slot);}
    static void resetPositions(){positions.clear();}
    static void reset(){enabled=true;positions.clear();hidden.clear();colors.clear();}
    static void setPosition(int slot,int x,int y){if(valid(slot))positions.put(slot,new Position(Math.max(0,x),Math.max(0,y)));}
    static HudSnap.Box bounds(int slot,int titleWidth,int screenWidth,int screenHeight){
        int width=Math.max(182,titleWidth),height=14;
        var saved=positions.get(slot);
        int x=saved==null?screenWidth/2-width/2:saved.x(),y=saved==null?3+slot*19:saved.y();
        return new HudSnap.Box(Math.clamp(x,0,Math.max(0,screenWidth-width)),Math.clamp(y,0,Math.max(0,screenHeight-height)),width,height);
    }
}
