package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HitVignetteStateTest {
    @Test void damageOnlyActivatesStrictlyBelowHalfAndRecoveryClearsIt() {
        var state = new HitVignetteState(); var player = new Object();
        assertFalse(state.update(player, 20, 20, 0, 0));
        assertFalse(state.update(player, 12, 20, 10, 1));
        assertFalse(state.update(player, 10, 20, 10, 2));
        assertTrue(state.update(player, 9, 20, 10, 3));
        assertTrue(state.update(player, 9, 20, 0, 4));
        assertTrue(state.update(player, 9.5f, 20, 0, 5));
        assertFalse(state.update(player, 10, 20, 0, 6));
        assertEquals(0, state.opacity(7, false));
    }
    @Test void lowHealthOnJoinWaitsForDamageIncludingAbsorptionHits() {
        var state = new HitVignetteState(); var player = new Object();
        assertFalse(state.update(player, 6, 20, 0, 0));
        assertFalse(state.update(player, 6, 20, 0, 1));
        assertTrue(state.update(player, 6, 20, 10, 2));
        assertEquals(.55f, state.opacity(3, false));
    }
    @Test void thresholdUsesMaximumHealth() {
        var state = new HitVignetteState(); var player = new Object();
        assertFalse(state.update(player, 40, 40, 0, 0));
        assertTrue(state.update(player, 19, 40, 10, 1));
        assertFalse(state.update(player, 20, 40, 0, 2));
    }
    @Test void deathDisconnectNewPlayersAndExplicitResetDoNotLeakTheEffect() {
        var state = new HitVignetteState(); var player = new Object();
        assertTrue(state.update(player, 4, 20, 10, 0));
        assertFalse(state.update(player, 0, 20, 9, 1));
        assertFalse(state.update(player, 4, 20, 0, 2));
        assertTrue(state.update(player, 3, 20, 10, 3));
        assertFalse(state.update(null, 0, 0, 0, 4));
        assertFalse(state.update(player, 4, 20, 0, 5));
        assertTrue(state.update(player, 3, 20, 10, 6));
        assertFalse(state.update(new Object(), 3, 20, 0, 7));
        state.update(player, 3, 20, 10, 8); state.clear();
        assertEquals(0, state.opacity(9, true));
    }
    @Test void pulseIsSmoothPeriodicAndStaticDoesNotChangeOverTime() {
        assertEquals(.60f, HitVignetteState.opacityAt(0, true), .0001f);
        assertEquals(.35f, HitVignetteState.opacityAt(700_000_000, true), .0001f);
        assertEquals(HitVignetteState.opacityAt(0, true), HitVignetteState.opacityAt(1_400_000_000, true));
        for(long time = 0; time < 3_000_000_000L; time += 10_000_000) {
            assertEquals(.55f, HitVignetteState.opacityAt(time, false));
            float alpha = HitVignetteState.opacityAt(time, true);
            assertTrue(alpha >= .35f && alpha <= .60f);
        }
    }
    @Test void invalidHealthCannotActivateOverlay() {
        for(float health : new float[]{Float.NaN, Float.POSITIVE_INFINITY, -1})
            assertFalse(new HitVignetteState().update(new Object(), health, 20, 10, 0));
        assertFalse(new HitVignetteState().update(new Object(), 3, 0, 10, 0));
    }
}
