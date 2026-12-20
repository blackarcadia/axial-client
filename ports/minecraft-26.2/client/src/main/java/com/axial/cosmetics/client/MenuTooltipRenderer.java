package com.axial.cosmetics.client;

import com.axial.cosmetics.mixin.OrderedTextTooltipComponentAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

/** Compact hover hints for Axial menus, rendered in the normal deferred tooltip pass. */
public final class MenuTooltipRenderer {
    private static final Identifier ROUNDED = Identifier.fromNamespaceAndPath("axial_cosmetics", "accounts/rounded");
    private static final Identifier OUTLINE = Identifier.fromNamespaceAndPath("axial_cosmetics", "accounts/outline");
    private static final int PAD_X = 10, PAD_Y = 7, LINE_HEIGHT = 12;

    private MenuTooltipRenderer() {}

    public static boolean render(GuiGraphicsExtractor context, Font font, List<ClientTooltipComponent> components,
                                 int mouseX, int mouseY, ClientTooltipPositioner positioner, Identifier texture) {
        var screen = Minecraft.getInstance().gui.screen();
        if (screen == null || texture != null || components.isEmpty()) return false;
        String screenClass = screen.getClass().getName();
        if (!screenClass.startsWith("com.axial.cosmetics.client.")
                && !screenClass.startsWith("org.axial.axialutils.client.")) return false;
        // Rich item tooltips and custom tooltip textures retain their native layout.
        if (components.stream().anyMatch(component -> !(component instanceof ClientTextTooltip))) return false;

        List<FormattedCharSequence> lines = new ArrayList<>();
        int maxTextWidth = Math.max(1, context.guiWidth() - 2 * PAD_X - 8);
        for (ClientTooltipComponent component : components) {
            StringBuilder value = new StringBuilder();
            ((OrderedTextTooltipComponentAccessor) component).axial$getText().accept((index, style, codePoint) -> {
                value.appendCodePoint(codePoint);
                return true;
            });
            lines.addAll(font.split(UiTypography.text(value.toString(), 1, false), maxTextWidth));
        }
        if (lines.isEmpty()) return false;
        int width = lines.stream().mapToInt(font::width).max().orElse(0) + PAD_X * 2;
        int height = font.lineHeight + (lines.size() - 1) * LINE_HEIGHT + PAD_Y * 2;
        var position = positioner.positionTooltip(context.guiWidth(), context.guiHeight(),
                mouseX, mouseY, width, height);
        int x = Math.max(2, Math.min(position.x(), context.guiWidth() - width - 2));
        int y = Math.max(2, Math.min(position.y(), context.guiHeight() - height - 4));
        context.blitSprite(RenderPipelines.GUI_TEXTURED, ROUNDED, x, y + 2, width, height, 0x50000000);
        context.blitSprite(RenderPipelines.GUI_TEXTURED, ROUNDED, x, y, width, height, 0xFA19171F);
        context.blitSprite(RenderPipelines.GUI_TEXTURED, OUTLINE, x, y, width, height, 0xFF88709F);
        for (int i = 0; i < lines.size(); i++) {
            context.text(font, lines.get(i), x + PAD_X, y + PAD_Y + i * LINE_HEIGHT, 0xFFF2EFF5, false);
        }
        return true;
    }
}
