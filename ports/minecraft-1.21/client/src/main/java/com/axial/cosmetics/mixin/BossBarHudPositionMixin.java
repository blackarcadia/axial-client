package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public abstract class BossBarHudPositionMixin {
    @Shadow @Final private MinecraftClient client;
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void axial$positionBossBars(DrawContext context,CallbackInfo ci){
        // The move screen draws bars over its backdrop alongside the other HUD previews.
        if(!(client.currentScreen instanceof HudEditorAccess))BossBarsHud.render(context,client,false);
        ci.cancel();
    }
}
