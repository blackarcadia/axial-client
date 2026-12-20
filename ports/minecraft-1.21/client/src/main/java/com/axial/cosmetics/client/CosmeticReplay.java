package com.axial.cosmetics.client;

import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;

/** Cosmetic recording is independent of developer-only director controls. */
public final class CosmeticReplay {
    static final String ENTRY="axial/cosmetics-v1.json";
    private static Object recorder,playbackHandler;
    private static NpcReplayArchive.Writer writer;
    private static CosmeticReplayTimeline recorded=new CosmeticReplayTimeline(),replay;
    private static boolean failed;
    private static NpcReplayBridge.Playback playback;
    private CosmeticReplay() {}
    public static void initialize(){
        ClientTickEvents.END_CLIENT_TICK.register(client->captureNow());
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{recorder=null;writer=null;});
    }
    static void captureNow(){
        try {
            updatePlayback(NpcReplayBridge.playback());
            if(playback!=null)return;
            var recording=NpcReplayBridge.recording();
            if(recording==null){recorder=null;writer=null;return;}
            boolean first=recorder!=recording.listener();
            if(first){recorder=recording.listener();recorded=new CosmeticReplayTimeline();writer=new NpcReplayArchive.Writer(recording.executor(),recording.file(),ENTRY);failed=false;}
            if(failed)return;
            var client=MinecraftClient.getInstance();if(client.world==null)return;
            boolean changed=false;
            for(var player:client.world.getPlayers()) {
                var id=player.getUuid();
                var cape=id.equals(client.getSession().getUuidOrNull())?WardrobePreferences.current():WardrobeCape.defaultFor(id);
                var aura=WardrobePreferences.auraFor(id);
                var accessories=WardrobePreferences.accessoriesFor(id);
                changed|=recorded.sample(id,first?0:recording.time(),new CosmeticReplayTimeline.Loadout(cape==null?"":cape.id,aura==null?"":aura.id,accessories.stream().map(a->a.id).toList()));
            }
            if(changed)writer.submit(recorded.encode());
            if(writer.failure()!=null)throw new IllegalStateException("Could not write cosmetic track",writer.failure());
        }catch(Exception ex){if(!failed)org.slf4j.LoggerFactory.getLogger(CosmeticReplay.class).warn("Replay cosmetic recording unavailable",ex);failed=true;}
    }
    static List<WardrobeAccessory> accessories(CosmeticReplayTimeline.Loadout loadout){
        return CosmeticLoadout.compatible(loadout.accessories().stream().map(WardrobeAccessory::fromId).filter(Objects::nonNull).toList(),item->item.slots);
    }
    static net.minecraft.client.util.SkinTextures cape(CosmeticReplayTimeline.Loadout loadout,net.minecraft.client.util.SkinTextures original,float age){
        var historical=WardrobeCape.fromId(loadout.cape());
        return historical==null||original==null?original:new net.minecraft.client.util.SkinTextures(original.texture(),original.textureUrl(),historical.asset(age),original.elytraTexture(),original.model(),original.secure());
    }
    /** Refresh once per rendered player, rather than reflecting for every accessory. */
    public static void beforeRender(){
        try {updatePlayback(NpcReplayBridge.playback());}
        catch(ReflectiveOperationException ex){updatePlayback(null);}
    }
    static void updatePlayback(NpcReplayBridge.Playback current){
        playback=current;
        if(current==null){playbackHandler=null;replay=null;return;}
        if(current.handler()==playbackHandler)return;
        playbackHandler=current.handler();replay=null;
        try {
            var data=NpcReplayArchive.read(current.file(),ENTRY);
            if(data.length>0)replay=CosmeticReplayTimeline.decode(data);
        }catch(Exception ex){replay=new CosmeticReplayTimeline();org.slf4j.LoggerFactory.getLogger(CosmeticReplay.class).warn("Invalid replay cosmetic track; hiding recorded cosmetics",ex);}
    }
    /** Null means a live world or an older recording with no cosmetic history. */
    static CosmeticReplayTimeline.Loadout loadout(UUID actor){
        return playback==null||replay==null?null:replay.at(actor,playback.time());
    }
}
