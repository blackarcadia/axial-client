package org.axial.axialutils.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.axial.axialutils.client.InvasionZoneTracker;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
abstract class FogRendererMixin {
    @Shadow private static float red;
    @Shadow private static float green;
    @Shadow private static float blue;
    @Inject(method="render",at=@At("TAIL"))
    private static void axialutils$tintInvasionFog(Camera camera,float tickDelta,ClientWorld world,int viewDistance,float skyDarkness,CallbackInfo ci) {
        var zone=InvasionZoneTracker.getZoneAt(camera.getPos());
        if(zone==null) return;
        int color=zone.color();
        red+=(((color>>16)&255)/255f-red)*.08f;
        green+=(((color>>8)&255)/255f-green)*.08f;
        blue+=((color&255)/255f-blue)*.08f;
        RenderSystem.clearColor(red,green,blue,0f);
    }
}
