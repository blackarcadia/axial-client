package com.axial.cosmetics.client;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.file.*;

/** Rendering preferences; volatile publication also covers chunk builder workers. */
public final class PerformanceConfig {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static volatile Config config=new Config();
    private PerformanceConfig(){}
    private static Path path(){return FabricLoader.getInstance().getConfigDir().resolve("axial-cosmetics-performance.json");}
    public static void load(){load(path());}
    static void load(Path path){
        Config loaded=new Config();
        if(Files.exists(path))try(var reader=Files.newBufferedReader(path)){
            Config parsed=GSON.fromJson(reader,Config.class);if(parsed!=null)loaded=parsed;
        }catch(IOException|JsonParseException ex){org.slf4j.LoggerFactory.getLogger(PerformanceConfig.class).warn("Could not load performance settings",ex);}
        loaded.fpsColor=ChromaColor.opaque(loaded.fpsColor);config=loaded;
    }
    public static void save(){save(path());}
    static void save(Path path){
        try{Files.createDirectories(path.getParent());try(var writer=Files.newBufferedWriter(path)){GSON.toJson(config,writer);}}
        catch(IOException ex){throw new IllegalStateException("Could not save performance settings",ex);}
    }
    public static boolean displayFps(){return config.displayFps;}
    public static boolean droppedItems(){return config.droppedItems;}
    public static boolean liquids(){return config.liquids;}
    public static boolean disableSpawnerMobs(){return config.disableSpawnerMobs;}
    public static boolean particles(){return config.particles;}
    public static boolean weather(){return config.weather;}
    public static int fpsColor(){return config.fpsColor;}
    public static int fpsX(int screenWidth,int width){return Math.clamp(config.fpsX,0,Math.max(0,screenWidth-width));}
    public static int fpsY(int screenHeight,int height){return Math.clamp(config.fpsY,0,Math.max(0,screenHeight-height));}
    public static void setFpsPosition(int x,int y){config.fpsX=Math.max(0,x);config.fpsY=Math.max(0,y);}
    public static void setDisplayFps(boolean value){config.displayFps=value;save();}
    public static void setDroppedItems(boolean value){config.droppedItems=value;save();}
    public static void setLiquids(boolean value){boolean changed=config.liquids!=value;config.liquids=value;save();if(changed)rebuildChunks();}
    public static void setDisableSpawnerMobs(boolean value){config.disableSpawnerMobs=value;save();}
    public static void setParticles(boolean value){config.particles=value;save();if(!value)Minecraft.getInstance().particleEngine.clearParticles();}
    public static void setWeather(boolean value){config.weather=value;save();}
    public static void setFpsColor(int value){config.fpsColor=ChromaColor.opaque(value);save();}
    public static void reset(){boolean rebuild=!config.liquids;config=new Config();save();if(rebuild)rebuildChunks();}
    private static void rebuildChunks(){var client=Minecraft.getInstance();if(client.level!=null)client.levelRenderer.invalidateCompiledGeometry(client.level,client.options,client.gameRenderer.mainCamera(),client.getBlockColors());}
    private static final class Config {
        volatile boolean displayFps=false,droppedItems=true,liquids=true,disableSpawnerMobs=false,particles=true,weather=true;
        int fpsColor=0xFFFFFFFF;
        int fpsX=8,fpsY=8;
    }
}
