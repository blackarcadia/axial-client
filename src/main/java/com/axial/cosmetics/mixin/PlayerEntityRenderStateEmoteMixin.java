package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.EmoteCosmeticVisibility;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public abstract class PlayerEntityRenderStateEmoteMixin implements EmoteCosmeticVisibility {
    @Unique private boolean axial$emoting;
    @Override public boolean axial$emoting() { return axial$emoting; }
    @Override public void axial$setEmoting(boolean emoting) { axial$emoting = emoting; }
}
