package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class HitVignette {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("axial_cosmetics", "hit_vignette");
    private static final HitVignetteState STATE = new HitVignetteState();
    private static Object world;
    private HitVignette() {}
    public static void clear() { STATE.clear(); world = null; }
    public static void tick(Minecraft client) {
        if (!HitVignetteConfig.enabled() || client.level == null || client.player == null
                || client.player.isSpectator() || !client.player.isAlive()) { clear(); return; }
        if (world != client.level) { STATE.clear(); world = client.level; }
        STATE.update(client.player, client.player.getHealth(), client.player.getMaxHealth(),
                client.player.hurtTime, System.nanoTime());
    }
    public static void render(GuiGraphicsExtractor context) {
        var client = Minecraft.getInstance();
        if (!HitVignetteConfig.enabled() || client.player == null || client.level == null
                || client.gui.hud.isHidden() || client.player.isSpectator() || !client.player.isAlive()
                || client.player.getHealth() >= client.player.getMaxHealth() / 2f) return;
        float alpha = STATE.opacity(System.nanoTime(), HitVignetteConfig.pulse());
        if (alpha > 0) draw(context, 0, 0, client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight(), alpha);
    }
    static void preview(GuiGraphicsExtractor context, ModMenuLayout.Rect area) {
        context.fill(area.x(), area.y(), area.right(), area.bottom(), 0xFF788582);
        draw(context, area.x(), area.y(), area.width(), area.height(),
                HitVignetteState.opacityAt(System.nanoTime(), HitVignetteConfig.pulse()));
    }
    private static void draw(GuiGraphicsExtractor context, int x, int y, int width, int height, float alpha) {
        int color = ChromaColor.resolve(HitVignetteConfig.color());
        int tint = (Math.round(alpha * 255) << 24) | (color & 0xFFFFFF);
        context.blitSprite(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, width, height, tint);
    }
}
