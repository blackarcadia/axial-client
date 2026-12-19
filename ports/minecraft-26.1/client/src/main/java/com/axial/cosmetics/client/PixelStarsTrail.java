package com.axial.cosmetics.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Isolated histories for nearby entitled players; cleared across worlds and account changes. */
public final class PixelStarsTrail {
    private static final Map<UUID,PixelStarsEmitter> EMITTERS=new HashMap<>();
    private static Object world;
    private static UUID account;
    private static long tick;
    private PixelStarsTrail() {}
    public static void tick(Minecraft client){
        var currentAccount=client.getUser().getProfileId();
        if(world!=client.level||!Objects.equals(account,currentAccount)){EMITTERS.clear();world=client.level;account=currentAccount;tick=0;}
        if(client.level==null||client.player==null){EMITTERS.clear();return;}
        tick++;
        var keep=new HashSet<UUID>();
        var nearby=client.level.players().stream().filter(p->p.distanceToSqr(client.player)<=64*64)
                .sorted(Comparator.comparingDouble(p->p.distanceToSqr(client.player))).limit(24).toList();
        for(var player:nearby){
            var id=player.getUUID();
            if(player.isInvisible()||player.isSpectator()||!PlayerProfiles.isActualPlayer(id)||WardrobePreferences.auraFor(id)!=WardrobeAura.PIXEL_STARS)continue;
            keep.add(id);EMITTERS.computeIfAbsent(id,PixelStarsEmitter::new).tick(tick,player.getX(),player.getY(),player.getZ());
        }
        EMITTERS.keySet().retainAll(keep);
    }
    static List<HexwindGeometry.Quad> frame(UUID id,AvatarRenderState state,float partial,boolean detailed){
        var emitter=EMITTERS.get(id);if(emitter==null)return List.of();
        return PixelStarsGeometry.render(emitter.stars(),tick+Math.clamp(partial,0,1),state.x,state.y,state.z,state.bodyRot,detailed);
    }
}
