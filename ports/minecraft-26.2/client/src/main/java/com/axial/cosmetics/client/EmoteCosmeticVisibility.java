package com.axial.cosmetics.client;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Frame-local emote visibility; never changes saved cosmetic selections. */
public interface EmoteCosmeticVisibility {
    boolean axial$emoting();
    void axial$setEmoting(boolean emoting);

    static boolean hidden(AvatarRenderState state) {
        return !(state instanceof WardrobePreviewState)
                && state instanceof EmoteCosmeticVisibility visibility && visibility.axial$emoting();
    }
}
