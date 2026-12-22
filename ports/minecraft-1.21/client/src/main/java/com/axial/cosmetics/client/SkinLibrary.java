package com.axial.cosmetics.client;

import com.google.gson.*;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;

/** Shared local skin collection. Skin PNGs are copied, never linked to the upload location. */
final class SkinLibrary {
    static final int MAX_SKINS=512;
    static String copyName(String name){return name.substring(0,Math.min(57,name.length()))+" (copy)";}
    record Entry(String id,String name,MinecraftSkinService.Variant variant,String file){}
    record Snapshot(List<Entry> entries,Map<UUID,String> active){}
    record Preset(String name,MinecraftSkinService.Variant variant){
        String id(){return "default_"+name.toLowerCase(Locale.ROOT);}
        String resource(){return "/assets/minecraft/textures/entity/player/"+(variant==MinecraftSkinService.Variant.SLIM?"slim":"wide")+"/"+name.toLowerCase(Locale.ROOT)+".png";}
    }
    static final List<Preset> DEFAULTS=List.of(new Preset("Steve",MinecraftSkinService.Variant.CLASSIC),new Preset("Alex",MinecraftSkinService.Variant.SLIM),new Preset("Ari",MinecraftSkinService.Variant.CLASSIC),new Preset("Efe",MinecraftSkinService.Variant.SLIM),new Preset("Kai",MinecraftSkinService.Variant.CLASSIC),new Preset("Makena",MinecraftSkinService.Variant.SLIM),new Preset("Noor",MinecraftSkinService.Variant.CLASSIC),new Preset("Sunny",MinecraftSkinService.Variant.CLASSIC),new Preset("Zuri",MinecraftSkinService.Variant.CLASSIC));
    private static final Object WRITE_LOCK=new Object();
    private final Path root,index;
    SkinLibrary(Path root){this.root=root;index=root.resolve("library.json");}
    Snapshot load()throws IOException{
        if(!Files.exists(index))return new Snapshot(List.of(),Map.of());
        if(Files.size(index)>1024*1024)throw new IOException("Skin library is too large");
        try{
            var json=JsonParser.parseString(Files.readString(index)).getAsJsonObject();
            if(json.get("version").getAsInt()!=1)throw new IllegalArgumentException();
            var rows=json.getAsJsonArray("skins");if(rows.size()>MAX_SKINS)throw new IllegalArgumentException();
            var entries=new ArrayList<Entry>();var ids=new HashSet<String>();
            for(var row:rows){var o=row.getAsJsonObject();String id=o.get("id").getAsString(),file=o.get("file").getAsString();UUID.fromString(id);if(!file.matches("[0-9a-f-]{36}\\.png")||!ids.add(id))throw new IllegalArgumentException();
                entries.add(new Entry(id,name(o.get("name").getAsString()),MinecraftSkinService.Variant.valueOf(o.get("variant").getAsString()),file));}
            var active=new HashMap<UUID,String>();
            for(var e:json.getAsJsonObject("active").entrySet()){String id=e.getValue().getAsString();if(ids.contains(id)||DEFAULTS.stream().anyMatch(p->p.id().equals(id)))active.put(UUID.fromString(e.getKey()),id);}
            return new Snapshot(List.copyOf(entries),Map.copyOf(active));
        }catch(RuntimeException ex){throw new IOException("Could not read the skin library",ex);}
    }
    MinecraftSkinService.Skin skin(Entry entry)throws IOException{
        if(!entry.file().matches("[0-9a-f-]{36}\\.png"))throw new IOException("Invalid skin file");
        return MinecraftSkinService.read(root.resolve(entry.file()));
    }
    Entry save(String id,String label,MinecraftSkinService.Skin skin,MinecraftSkinService.Variant variant)throws IOException{
        String checkedName=name(label);
        // Revalidate even callers holding an in-memory skin.
        MinecraftSkinService.read(skin.png());
        if(skin.height()==32&&variant==MinecraftSkinService.Variant.SLIM)throw new IOException("Legacy skins use Classic");
        return write(snapshot->{
            var entries=new ArrayList<>(snapshot.entries());
            if(id!=null&&entries.stream().noneMatch(e->e.id().equals(id)))throw new IOException("Skin no longer exists");
            if(id==null&&entries.size()>=MAX_SKINS)throw new IOException("Skin library is full");
            String key=id==null?UUID.randomUUID().toString():id,file=UUID.randomUUID()+".png";
            Path temporary=Files.createTempFile(root,"skin-",".tmp");
            try{Files.write(temporary,skin.png());Files.move(temporary,root.resolve(file),StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temporary);}
            var entry=new Entry(key,checkedName,variant,file);var active=new HashMap<>(snapshot.active());
            // Editing a skin does not apply it to any online account.
            var previous=entries.stream().filter(e->e.id().equals(key)).findFirst().orElse(null);
            if(previous!=null&&(previous.variant()!=variant||!Arrays.equals(skin(previous).png(),skin.png())))active.values().removeIf(key::equals);
            int position=-1;for(int i=0;i<entries.size();i++)if(entries.get(i).id().equals(key))position=i;
            if(position<0)entries.add(0,entry);else entries.set(position,entry);
            persist(new Snapshot(entries,active));return entry;
        });
    }
    void delete(String id)throws IOException{
        write(snapshot->{var entries=new ArrayList<>(snapshot.entries());entries.removeIf(e->e.id().equals(id));var active=new HashMap<>(snapshot.active());active.values().removeIf(id::equals);persist(new Snapshot(entries,active));return null;});
    }
    void used(UUID account,String id)throws IOException{
        write(snapshot->{
            if(id!=null&&snapshot.entries().stream().noneMatch(e->e.id().equals(id))&&DEFAULTS.stream().noneMatch(p->p.id().equals(id)))throw new IOException("Skin no longer exists");
            var active=new HashMap<>(snapshot.active());if(id==null)active.remove(account);else active.put(account,id);persist(new Snapshot(snapshot.entries(),active));return null;
        });
    }
    private static String name(String value){String name=value.strip();if(name.isEmpty()||name.length()>64||name.chars().anyMatch(Character::isISOControl))throw new IllegalArgumentException("Choose a skin name (1–64 characters)");return name;}
    private interface Edit<T>{T apply(Snapshot snapshot)throws IOException;}
    private synchronized <T>T write(Edit<T> edit)throws IOException{
        synchronized(WRITE_LOCK){
            Files.createDirectories(root);
            try(var channel=FileChannel.open(root.resolve(".library.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=channel.lock()){return edit.apply(load());}
        }
    }
    private void persist(Snapshot snapshot)throws IOException{
        var json=new JsonObject();json.addProperty("version",1);var entries=new JsonArray();
        for(var entry:snapshot.entries()){var row=new JsonObject();row.addProperty("id",entry.id());row.addProperty("name",entry.name());row.addProperty("variant",entry.variant().name());row.addProperty("file",entry.file());entries.add(row);}
        json.add("skins",entries);var active=new JsonObject();snapshot.active().forEach((account,id)->active.addProperty(account.toString(),id));json.add("active",active);
        AccountStore.write(index,new GsonBuilder().setPrettyPrinting().create().toJson(json));
    }
}
