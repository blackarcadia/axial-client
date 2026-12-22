package com.axial.cosmetics.client;

import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

/** Optional visual replacement; disabling preserves both native outline arguments exactly. */
public final class BlockOutlinerConfig {
    static final int DEFAULT_COLOR=0xFFC78DF5;
    static final float DEFAULT_THICKNESS=2f;
    record Settings(boolean enabled,int color,float thickness){
        Settings{color=ChromaColor.opaque(color);thickness=Float.isFinite(thickness)?Math.clamp(thickness,1f,8f):DEFAULT_THICKNESS;}
    }
    private static volatile Settings settings=new Settings(false,DEFAULT_COLOR,DEFAULT_THICKNESS);
    private BlockOutlinerConfig(){}
    private static Path path(){return FabricLoader.getInstance().getConfigDir().resolve("axial-cosmetics-block-outliner.json");}
    public static boolean enabled(){return settings.enabled();}
    public static int color(){return settings.color();}
    public static float thickness(){return settings.thickness();}
    public static int renderColor(int vanilla){return enabled()?ChromaColor.resolve(color()):vanilla;}
    public static float renderThickness(float vanilla){return enabled()?thickness():vanilla;}
    public static void toggle(){setEnabled(!enabled());}
    public static void setEnabled(boolean enabled){settings=new Settings(enabled,color(),thickness());save();}
    public static void setColor(int color){settings=new Settings(enabled(),color,thickness());save();}
    public static void setThickness(float thickness){settings=new Settings(enabled(),color(),thickness);save();}
    public static void reset(){settings=new Settings(false,DEFAULT_COLOR,DEFAULT_THICKNESS);save();}
    public static void load(){load(path());}
    static void load(Path path){
        try{settings=Files.exists(path)?parse(Files.readString(path)):new Settings(false,DEFAULT_COLOR,DEFAULT_THICKNESS);}
        catch(IOException|RuntimeException ex){settings=new Settings(false,DEFAULT_COLOR,DEFAULT_THICKNESS);}
    }
    static Settings parse(String json){
        var value=JsonParser.parseString(json).getAsJsonObject();
        return new Settings(value.has("enabled")&&value.get("enabled").getAsBoolean(),value.has("color")?value.get("color").getAsInt():DEFAULT_COLOR,value.has("thickness")?value.get("thickness").getAsFloat():DEFAULT_THICKNESS);
    }
    private static void save(){
        try{save(path());}catch(IOException ex){throw new java.io.UncheckedIOException("Could not save block outline settings",ex);}
    }
    static void save(Path path)throws IOException{
        Path parent=path.toAbsolutePath().getParent();Files.createDirectories(parent);
        Path temp=Files.createTempFile(parent,"block-outliner-",".tmp");
        try{
            Files.writeString(temp,new GsonBuilder().setPrettyPrinting().create().toJson(settings));
            try{Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException ex){Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp);}
    }
}
