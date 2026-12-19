package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.axial.axialutils.client.InvasionZoneTracker;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
   @Inject(method = "computeFogColor", at = @At("RETURN"))
   private void axialutils$tintInvasionFog(
      Camera camera, float tickProgress, ClientLevel world, int viewDistance, float skyDarkness, Vector4f fogColor, CallbackInfo ci
   ) {
      if (camera != null && world != null) {
         InvasionZoneTracker.InvasionZone zone = InvasionZoneTracker.getZoneAt(camera.position());
         if (zone != null) {
            Vector4f original = fogColor;
            if (original != null) {
               int color = zone.color();
               float targetR = (color >> 16 & 0xFF) / 255.0F;
               float targetG = (color >> 8 & 0xFF) / 255.0F;
               float targetB = (color & 0xFF) / 255.0F;
               float strength = 0.08F;
               Vector4f tinted = new Vector4f(
                  original.x + (targetR - original.x) * strength,
                  original.y + (targetG - original.y) * strength,
                  original.z + (targetB - original.z) * strength,
                  original.w
               );
               original.set(tinted);
            }
         }
      }
   }
}
