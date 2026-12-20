package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.PerformanceConfig;
import net.minecraft.client.renderer.blockentity.TrialSpawnerRenderer;
import net.minecraft.client.renderer.blockentity.state.SpawnerRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrialSpawnerRenderer.class)
public abstract class PerformanceSpawnerMobsMixin {
    // Both regular and trial spawners use this helper to prepare their miniature mob.
    @Inject(method="extractSpawnerData",at=@At("HEAD"),cancellable=true)
    private static void axial$hideSpawnerMob(SpawnerRenderState state,float delta,Entity entity,EntityRenderDispatcher manager,double previous,double current,CallbackInfo ci){
        if(PerformanceConfig.disableSpawnerMobs()){state.displayEntity=null;ci.cancel();}
    }
}
