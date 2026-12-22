package com.axial.cosmetics.client;

/** Tick-driven damage latch; rendering never changes gameplay state. */
final class HitVignetteState {
    private Object player;
    private float previousHealth;
    private int previousHurtTime;
    private boolean active;
    private long activatedAt;

    boolean update(Object currentPlayer, float health, float maxHealth, int hurtTime, long now) {
        if (currentPlayer == null || !Float.isFinite(health) || !Float.isFinite(maxHealth)
                || health <= 0 || maxHealth <= 0) {
            clear();
            return false;
        }
        boolean changedPlayer = currentPlayer != player;
        boolean damaged = changedPlayer ? hurtTime > 0 : health < previousHealth || hurtTime > previousHurtTime;
        if (changedPlayer) active = false;
        player = currentPlayer;
        previousHealth = health;
        previousHurtTime = hurtTime;
        if (health >= maxHealth / 2f) active = false;
        else if (damaged && !active) { active = true; activatedAt = now; }
        return active;
    }
    void clear() { player = null; previousHealth = 0; previousHurtTime = 0; active = false; }
    float opacity(long now, boolean pulse) {
        return active ? opacityAt(now - activatedAt, pulse) : 0;
    }
    static float opacityAt(long elapsedNanos, boolean pulse) {
        if (!pulse) return .55f;
        // A smooth 1.4-second heartbeat, without flashing fully on/off.
        double phase = Math.floorMod(elapsedNanos, 1_400_000_000L) / 1_400_000_000.0;
        return (float)(.35 + .25 * (.5 + .5 * Math.cos(phase * Math.PI * 2)));
    }
}
