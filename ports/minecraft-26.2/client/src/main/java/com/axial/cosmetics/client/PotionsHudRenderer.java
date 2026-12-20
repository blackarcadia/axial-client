package com.axial.cosmetics.client;

import org.axial.axialutils.client.AxialUiTheme;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;

public final class PotionsHudRenderer {
    private static final int PADDING = 5;
    private static final int HEADER = 17;
    private static final int ICON_SIZE = 16;
    private static final int TEXT_OFFSET = PADDING + ICON_SIZE + 5;
    // Match Information HUD's translucent background and border.
    private static final int BACKGROUND_COLOR = 2047874077;
    private static final int BORDER_COLOR = -855645094;
    private static final int ROW_HEIGHT = 18;
    private PotionsHudRenderer() { }

    public static void render(GuiGraphicsExtractor context) {
        Minecraft client = Minecraft.getInstance();
        if (!PotionsHudConfig.isEnabled() || client.gui.hud.isHidden() || client.player == null || PotionsHudSettingsScreen.isConfigScreen(client.gui.screen())) return;
        render(context, client, false);
    }

    public static void renderPreview(GuiGraphicsExtractor context, Minecraft client) {
        if (PotionsHudConfig.isEnabled()) render(context, client, true);
    }

    private static List<MobEffectInstance> effects(Minecraft client, boolean preview) {
        var effects = client.player == null ? new ArrayList<MobEffectInstance>() : new ArrayList<>(client.player.getActiveEffects());
        effects.sort(Comparator.comparing(effect -> effect.getDescriptionId()));
        if (preview && effects.isEmpty()) effects.add(new MobEffectInstance(MobEffects.SPEED, 2400));
        return effects;
    }

    private static Component name(MobEffectInstance effect) {
        var name = effect.getEffect().value().getDisplayName().copy();
        if (effect.getAmplifier() > 0) name.append(" ").append(Component.translatable("enchantment.level." + (effect.getAmplifier() + 1)));
        return hudText(name);
    }

    private static Component duration(Minecraft client, MobEffectInstance effect) {
        float tickRate = client.level == null ? 20.0f : client.level.tickRateManager().tickrate();
        return hudText(MobEffectUtil.formatDuration(effect, 1.0f, tickRate));
    }

    public static Bounds bounds(Minecraft client, boolean preview) {
        return bounds(client, effects(client, preview));
    }

    private static Bounds bounds(Minecraft client, List<MobEffectInstance> effects) {
        int width = client.font.width(title()) + PADDING * 2;
        for (var effect : effects) {
            width = Math.max(width, TEXT_OFFSET + 4 + PADDING + client.font.width(name(effect)) + client.font.width(duration(client, effect)));
        }
        width = Math.min(width, client.getWindow().getGuiScaledWidth());
        int height = HEADER + ROW_HEIGHT * effects.size() + PADDING;
        return new Bounds(PotionsHudConfig.getX(client.getWindow().getGuiScaledWidth(), width),
                PotionsHudConfig.getY(client.getWindow().getGuiScaledHeight(), height), width, height);
    }

    private static void render(GuiGraphicsExtractor context, Minecraft client, boolean preview) {
        var effects = effects(client, preview);
        if (effects.isEmpty()) return;
        var bounds = bounds(client, effects);
        int x = bounds.x();
        int y = bounds.y();
        if (PotionsHudConfig.showBox()) {
            context.fill(x, y, x + bounds.width(), y + bounds.height(), BACKGROUND_COLOR);
            context.outline(x, y, bounds.width(), bounds.height(), BORDER_COLOR);
        }
        context.text(client.font, Language.getInstance().getVisualOrder(client.font.substrByWidth(title(), Math.max(0, bounds.width() - PADDING * 2))), x + PADDING, y + PADDING, ChromaColor.resolve(PotionsHudConfig.titleColor()));
        int rowY = y + HEADER;
        for (var effect : effects) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, net.minecraft.client.gui.Hud.getMobEffectSprite(effect.getEffect()), x + PADDING, rowY - 1, ICON_SIZE, ICON_SIZE);
            Component duration = duration(client, effect);
            int timeX = Math.min(x + TEXT_OFFSET + client.font.width(name(effect)) + 4,
                    x + bounds.width() - PADDING - client.font.width(duration));
            context.text(client.font, Language.getInstance().getVisualOrder(client.font.substrByWidth(name(effect), Math.max(0, timeX - x - TEXT_OFFSET - 4))), x + TEXT_OFFSET, rowY + 3, 0xFFFFFFFF);
            context.text(client.font, duration, timeX, rowY + 3, 0xFFFFFFFF);
            rowY += ROW_HEIGHT;
        }
    }

    private static Component title() {
        return AxialUiTheme.uiBoldText(PotionsHudConfig.title()).copy().withStyle(style -> style.withUnderlined(true));
    }

    private static Component hudText(Component text) {
        return AxialUiTheme.uiText(text.getString());
    }

    public record Bounds(int x, int y, int width, int height) { }
}
