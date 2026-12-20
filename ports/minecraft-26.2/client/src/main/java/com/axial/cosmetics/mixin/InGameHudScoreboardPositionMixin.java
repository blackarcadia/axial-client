package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ScoreboardHud;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
public abstract class InGameHudScoreboardPositionMixin {
    @WrapMethod(method="displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/scores/Objective;)V")
    private void axial$positionSidebar(GuiGraphicsExtractor context,Objective objective,Operation<Void> original){
        context.pose().pushMatrix();
        try{original.call(context,objective);}finally{context.pose().popMatrix();}
    }
    // Vanilla's first fill is the title background; local 13 is the sidebar bottom.
    // Translate here, after vanilla has measured all styled names and formatted scores.
    @WrapOperation(method="displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/scores/Objective;)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V",ordinal=0))
    private void axial$moveMeasuredSidebar(GuiGraphicsExtractor context,int left,int top,int right,int titleBottom,int color,Operation<Void> original,@Local(index=13) int bottom){
        ScoreboardHud.place(context,left,top,right,bottom);
        original.call(context,left,top,right,titleBottom,color);
    }
}
