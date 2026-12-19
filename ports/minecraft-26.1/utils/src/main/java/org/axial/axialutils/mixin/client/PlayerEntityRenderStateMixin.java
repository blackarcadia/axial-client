/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.axial.axialutils.client.PlayerTransparencyState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(value=EnvType.CLIENT)
@Mixin(value={AvatarRenderState.class})
abstract class PlayerEntityRenderStateMixin
implements PlayerTransparencyState {
    @Unique
    private boolean axialutils$shouldFade;

    PlayerEntityRenderStateMixin() {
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

