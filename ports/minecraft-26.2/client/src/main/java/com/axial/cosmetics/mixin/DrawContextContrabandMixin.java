package com.axial.cosmetics.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.axial.axialutils.client.ContrabandHighlightState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** All GUI item entry points converge here, so each contraband overlay is drawn once. */
@Mixin(GuiGraphicsExtractor.class)
public abstract class DrawContextContrabandMixin {
    @Inject(method="item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",at=@At("TAIL"))
    private void axial$highlightContraband(LivingEntity entity,Level world,ItemStack stack,int x,int y,int seed,CallbackInfo ci) {
        int color=ContrabandHighlightState.getContrabandOverlayColor(stack);
        if(color!=0)((GuiGraphicsExtractor)(Object)this).fill(x,y,x+16,y+16,color);
    }
}
