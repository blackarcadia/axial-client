package com.axial.cosmetics.client;

import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Sparse, complete loadouts; an empty loadout is an explicit recorded off state. */
final class CosmeticReplayTimeline {
    static final int MAX_BYTES=4*1024*1024,MAX_CUES=16384,MAX_ACTORS=256;
    record Loadout(String cape,String aura,List<String> accessories) {
        static final Loadout EMPTY=new Loadout("","",List.of());
        Loadout {
            if(cape==null||aura==null||accessories==null||accessories.size()>16)throw new IllegalArgumentException("Invalid cosmetic loadout");
            accessories=List.copyOf(accessories);
            for(String id:java.util.stream.Stream.concat(java.util.stream.Stream.of(cape,aura),accessories.stream()).toList())
                if(!id.matches("[a-z0-9_]{0,64}"))throw new IllegalArgumentException("Invalid cosmetic ID");
        }
    }
    record Cue(long time,UUID actor,Loadout loadout) {
        Cue {Objects.requireNonNull(actor);Objects.requireNonNull(loadout);if(time<0||time>NpcEmoteTimeline.MAX_TIME)throw new IllegalArgumentException("Invalid cosmetic time");}
    }
    private final Map<UUID,NavigableMap<Long,Loadout>> tracks=new LinkedHashMap<>();
    private int count;
    Set<UUID> actors(){return Collections.unmodifiableSet(tracks.keySet());}
    List<Cue> cues(){var result=new ArrayList<Cue>();tracks.forEach((id,track)->track.forEach((time,state)->result.add(new Cue(time,id,state))));return result;}
    Loadout at(UUID actor,long time){var track=tracks.get(actor);var cue=track==null?null:track.floorEntry(time);return cue==null?Loadout.EMPTY:cue.getValue();}
    boolean sample(UUID actor,long time,Loadout state){
        var track=tracks.get(actor);
        if(track!=null&&!track.isEmpty()&&Objects.equals(track.lastEntry().getValue(),state))return false;
        add(new Cue(time,actor,state));return true;
    }
    void add(Cue cue){
        if(count>=MAX_CUES||(!tracks.containsKey(cue.actor())&&tracks.size()>=MAX_ACTORS))throw new IllegalStateException("Cosmetic replay limit reached");
        if(tracks.computeIfAbsent(cue.actor(),id->new TreeMap<>()).put(cue.time(),cue.loadout())==null)count++;
    }
    byte[] encode(){
        var root=new JsonObject();root.addProperty("version",1);root.add("cues",new Gson().toJsonTree(cues()));
        byte[] data=root.toString().getBytes(StandardCharsets.UTF_8);if(data.length>MAX_BYTES)throw new IllegalStateException("Cosmetic track too large");return data;
    }
    static CosmeticReplayTimeline decode(byte[] data){
        if(data.length>MAX_BYTES)throw new IllegalArgumentException("Cosmetic track too large");
        var root=JsonParser.parseString(new String(data,StandardCharsets.UTF_8)).getAsJsonObject();
        if(root.get("version").getAsInt()!=1||root.getAsJsonArray("cues").size()>MAX_CUES)throw new IllegalArgumentException("Invalid cosmetic track");
        var result=new CosmeticReplayTimeline();var gson=new Gson();
        for(var element:root.getAsJsonArray("cues"))result.add(gson.fromJson(element,Cue.class));
        return result;
    }
    static CosmeticReplayTimeline retime(CosmeticReplayTimeline source,List<NpcReplayProcessing.Span> spans){
        var result=new CosmeticReplayTimeline();long destination=0;
        for(var span:spans){
            for(var actor:source.actors())result.add(new Cue(destination,actor,source.at(actor,span.start())));
            for(var cue:source.cues())if(cue.time()>span.start()&&cue.time()<span.end())result.add(new Cue(destination+cue.time()-span.start(),cue.actor(),cue.loadout()));
            destination+=span.end()-span.start();
        }
        return result;
    }
}
