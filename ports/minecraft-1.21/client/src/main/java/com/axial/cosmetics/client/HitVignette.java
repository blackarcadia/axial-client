package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class HitVignette {
    private static final Identifier TEXTURE = Identifier.of("axial_cosmetics", "hit_vignette");
    private static final HitVignetteState STATE = new HitVignetteState();
    private static Object world;
    private HitVignette() {}
    public static void clear() { STATE.clear(); world = null; }
    public static void tick(MinecraftClient client) {
        if (!HitVignetteConfig.enabled() || client.world == null || client.player == null
                || client.player.isSpectator() || !client.player.isAlive()) { clear(); return; }
        if (world != client.world) { STATE.clear(); world = client.world; }
        STATE.update(client.player, client.player.getHealth(), client.player.getMaxHealth(),
                client.player.hurtTime, System.nanoTime());
    }
    public static void render(DrawContext context) {
        var client = MinecraftClient.getInstance();
        if (!HitVignetteConfig.enabled() || client.player == null || client.world == null
                || client.options.hudHidden || client.player.isSpectator() || !client.player.isAlive()
                || client.player.getHealth() >= client.player.getMaxHealth() / 2f) return;
        float alpha = STATE.opacity(System.nanoTime(), HitVignetteConfig.pulse());
        if (alpha > 0) draw(context, 0, 0, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight(), alpha);
    }
    static void preview(DrawContext context, ModMenuLayout.Rect area) {
        context.fill(area.x(), area.y(), area.right(), area.bottom(), 0xFF788582);
        draw(context, area.x(), area.y(), area.width(), area.height(),
                HitVignetteState.opacityAt(System.nanoTime(), HitVignetteConfig.pulse()));
    }
    private static void draw(DrawContext context, int x, int y, int width, int height, float alpha) {
        int color = ChromaColor.resolve(HitVignetteConfig.color());
        int tint = (Math.round(alpha * 255) << 24) | (color & 0xFFFFFF);
        context.setShaderColor(((color >>> 16) & 255) / 255f, ((color >>> 8) & 255) / 255f, (color & 255) / 255f, alpha);
        try { context.drawGuiTexture(TEXTURE, x, y, width, height); }
        finally { context.setShaderColor(1, 1, 1, 1); }
    }
}
