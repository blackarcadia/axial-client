package com.axial.cosmetics.client;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import java.util.ArrayDeque;
import java.util.concurrent.ThreadLocalRandom;

/** Server-confirmed local hits only; no guessed damage values or indicators for missed swings. */
public final class HitIndicators {
    private record Hit(Vec3 origin, double started, double velocityX, double velocityZ, String label) {}
    private static final ArrayDeque<Hit> HITS = new ArrayDeque<>();
    private static ClientLevel world;
    private static final HitDamageTracker DAMAGE = new HitDamageTracker();
    private HitIndicators() {}
    public static void register() {
        HitIndicatorsConfig.load();
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> render());
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, next) -> clear());
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
    }
    public static void clear() { HITS.clear(); DAMAGE.clear(); world = null; }
    private static double now(Minecraft client) {
        return (client.level.getGameTime() + client.getDeltaTracker().getGameTimeDeltaPartialTick(false)) / 20.0;
    }
    public static void onDamage(ClientboundDamageEventPacket packet) {
        var client = Minecraft.getInstance();
        if (!HitIndicatorsConfig.enabled() || client.level == null || client.player == null) return;
        if (packet.getSource(client.level).getEntity() != client.player) return;
        if (!(client.level.getEntity(packet.entityId()) instanceof LivingEntity target)
                || target == client.player || target.isInvisible() || target.distanceToSqr(client.player) > 64 * 64) return;
        if (world != client.level) { clear(); world = client.level; }
        DAMAGE.hit(target.getId(), now(client)).ifPresent(amount -> spawn(target, amount));
    }
    public static void healthChanged(LivingEntity target, float previousHealth) {
        var client = Minecraft.getInstance();
        if (!HitIndicatorsConfig.enabled() || client.level == null || client.player == null || target == client.player) return;
        if (world != client.level) { clear(); world = client.level; }
        DAMAGE.loss(target.getId(), previousHealth - target.getHealth(), now(client))
                .ifPresent(amount -> spawn(target, amount));
    }
    private static void spawn(LivingEntity target, double amount) {
        var client = Minecraft.getInstance();
        if (target.isInvisible() || target.distanceToSqr(client.player) > 64 * 64) return;
        var random = ThreadLocalRandom.current();
        // Place the label on the camera-facing side so it doesn't start hidden inside the target.
        Vec3 towardCamera = client.gameRenderer.getMainCamera().position().subtract(target.position());
        double angle = Math.atan2(towardCamera.z, towardCamera.x) + random.nextDouble(-.85, .85);
        double radius = target.getBbWidth() * .55 + .06;
        Vec3 origin = target.position().add(Math.cos(angle) * radius,
                target.getBbHeight() * random.nextDouble(.25, .85), Math.sin(angle) * radius);
        while (HITS.size() >= 64) HITS.removeFirst();
        HITS.addLast(new Hit(origin, now(client), random.nextDouble(-.45, .45), random.nextDouble(-.45, .45), HitDamageTracker.label(amount)));
    }
    private static void render() {
        var client = Minecraft.getInstance();
        if (!HitIndicatorsConfig.enabled() || client.level == null || client.level != world) { clear(); return; }
        double time = now(client);
        HITS.removeIf(hit -> time - hit.started >= HitIndicatorAnimation.DURATION || time < hit.started);
        if (client.options.hideGui || client.player == null) return;
        for (Hit hit : HITS) {
            if (hit.origin.distanceToSqr(client.gameRenderer.getMainCamera().position()) > 64 * 64) continue;
            var frame = HitIndicatorAnimation.frame(time - hit.started, hit.velocityX, hit.velocityZ);
            if ((frame.color() >>> 24) < 4) continue;
            Vec3 position = hit.origin.add(frame.x(), frame.y(), frame.z());
            // Camera-relative one-pixel offset: shadow stays down/right as the camera turns.
            var offset = new org.joml.Vector3f(.024f, -.024f, 0)
                    .rotate(client.gameRenderer.getMainCamera().rotation());
            Gizmos.billboardText(hit.label, position.add(offset.x, offset.y, offset.z),
                    TextGizmo.Style.forColor((frame.color() & 0xFF000000) | 0x301010).withScale(frame.scale()));
            Gizmos.billboardText(hit.label, position,
                    TextGizmo.Style.forColor(frame.color()).withScale(frame.scale()));
        }
    }
}
