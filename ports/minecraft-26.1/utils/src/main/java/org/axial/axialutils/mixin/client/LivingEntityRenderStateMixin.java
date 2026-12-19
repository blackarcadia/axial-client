/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.axial.axialutils.client.LivingTransparencyState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(value=EnvType.CLIENT)
@Mixin(value={LivingEntityRenderState.class})
abstract class LivingEntityRenderStateMixin
implements LivingTransparencyState {
    @Unique
    private boolean axialutils$shouldFade;

    LivingEntityRenderStateMixin() {
    }

    @Override
    public boolean axialutils$shouldFade() {
        return this.axialutils$shouldFade;
    }

    @Override
    public void axialutils$setShouldFade(boolean shouldFade) {
        this.axialutils$shouldFade = shouldFade;
    }
}

