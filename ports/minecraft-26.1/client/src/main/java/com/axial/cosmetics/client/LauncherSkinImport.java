package com.axial.cosmetics.client;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;

/** Read PNGs embedded in the launcher's skin collection; never read login/profile files. */
final class LauncherSkinImport {
    record Imported(String name,MinecraftSkinService.Skin skin,MinecraftSkinService.Variant variant){}
    static List<Path> locations(){
        String os=System.getProperty("os.name","").toLowerCase(Locale.ROOT);Path home=Path.of(System.getProperty("user.home"));Path directory;
        if(os.contains("win")){String appData=System.getenv("APPDATA");directory=(appData==null?home.resolve("AppData/Roaming"):Path.of(appData)).resolve(".minecraft");}
        else directory=os.contains("mac")?home.resolve("Library/Application Support/minecraft"):home.resolve(".minecraft");
        return List.of(directory.resolve("launcher_skins.json"),directory.resolve("launcher-skins.json"));
    }
    static List<Imported> read(Path file)throws IOException{
        if(!Files.isRegularFile(file))return List.of();
        if(Files.size(file)>16*1024*1024)throw new IOException("Launcher skin library is too large");
        try{
            var root=JsonParser.parseString(Files.readString(file)).getAsJsonObject();var collection=root.has("skins")?root.get("skins"):root;
            Iterable<JsonElement> values=collection.isJsonArray()?collection.getAsJsonArray():collection.getAsJsonObject().asMap().values();
            var result=new ArrayList<Imported>();int count=0;
            for(var element:values){
                if(++count>SkinLibrary.MAX_SKINS)break;
                try{
                    var skin=element.getAsJsonObject();String name=skin.get("name").getAsString().strip(),encoded=skin.get("skinImage").getAsString();
                    if(name.isEmpty()||name.length()>64||name.chars().anyMatch(Character::isISOControl)||encoded.length()>MinecraftSkinService.MAX_PNG_BYTES*4/3+128)continue;
                    if(encoded.startsWith("data:image/png;base64,"))encoded=encoded.substring(22);
                    byte[] png=Base64.getDecoder().decode(encoded);
                    var image=MinecraftSkinService.read(png);var variant=skin.has("slim")&&skin.get("slim").getAsBoolean()&&image.height()!=32?MinecraftSkinService.Variant.SLIM:MinecraftSkinService.Variant.CLASSIC;
                    result.add(new Imported(name,image,variant));
                }catch(Exception ignored){ /* Ignore incomplete preview-only entries. */ }
            }
            return List.copyOf(result);
        }catch(RuntimeException ex){throw new IOException("Could not read Minecraft launcher skins",ex);}
    }
    static int copy(SkinLibrary library,List<Imported> source)throws Exception{
        var fingerprints=new HashSet<String>();
        for(var entry:library.load().entries())fingerprints.add(fingerprint(library.skin(entry),entry.variant()));
        int count=0;
        for(var skin:source)if(fingerprints.add(fingerprint(skin.skin(),skin.variant()))){library.save(null,skin.name(),skin.skin(),skin.variant());count++;}
        return count;
    }
    private static String fingerprint(MinecraftSkinService.Skin skin,MinecraftSkinService.Variant variant)throws Exception{
        return variant.name()+Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256").digest(skin.png()));
    }
}
