package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public abstract class BossBarHudPositionMixin {
    @Shadow @Final private Minecraft minecraft;
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void axial$positionBossBars(GuiGraphicsExtractor context,CallbackInfo ci){
        // The move screen draws bars over its backdrop alongside the other HUD previews.
        if(!(minecraft.gui.screen() instanceof HudEditorAccess))BossBarsHud.render(context,minecraft,false);
        ci.cancel();
    }
}
