package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.BlockOutlinerConfig;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Preserve vanilla shape/visibility logic; replace only the selected block's line style. */
@Mixin(LevelRenderer.class)
public abstract class BlockOutlinerMixin {
    @ModifyVariable(method="submitHitOutline",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private int axial$outlineColor(int color){return BlockOutlinerConfig.renderColor(color);}
    @ModifyVariable(method="submitHitOutline",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private float axial$outlineThickness(float thickness){return BlockOutlinerConfig.renderThickness(thickness);}
}
