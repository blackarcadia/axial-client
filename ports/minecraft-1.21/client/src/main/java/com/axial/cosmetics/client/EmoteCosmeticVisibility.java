package com.axial.cosmetics.client;

import com.axial.compat.PlayerEntityRenderState;

/** Frame-local emote visibility; never changes saved cosmetic selections. */
public interface EmoteCosmeticVisibility {
    boolean axial$emoting();
    void axial$setEmoting(boolean emoting);

    static boolean hidden(PlayerEntityRenderState state) {
        return !(state instanceof WardrobePreviewState)
                && state.axial$emoting();
    }
}
