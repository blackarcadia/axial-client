package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.CombatCooldownHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class InGameHudCooldownsMixin {
    @Inject(method="extractRenderState",at=@At("TAIL"))
    private void axial$renderCooldowns(GuiGraphicsExtractor context,DeltaTracker ticks,CallbackInfo ci){CombatCooldownHud.render(context);com.axial.cosmetics.client.KeystrokesHud.render(context);com.axial.cosmetics.client.PollsHud.render(context);}
}
