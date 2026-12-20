package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.MenuTooltipRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;

@Mixin(GuiGraphicsExtractor.class)
public abstract class DrawContextMenuTooltipMixin {
    @Inject(method = "tooltip", at = @At("HEAD"), cancellable = true)
    private void axial$menuTooltip(Font font, List<ClientTooltipComponent> components, int x, int y,
                                   ClientTooltipPositioner positioner, Identifier texture, CallbackInfo ci) {
        if (MenuTooltipRenderer.render((GuiGraphicsExtractor) (Object) this, font, components, x, y, positioner, texture)) {
            ci.cancel();
        }
    }
}
