package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.MinimapConfig;
import com.axial.cosmetics.client.MinimapRenderer;
import net.minecraft.client.MinecraftClient;
import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenMinimapMoveMixin {
    @Unique private boolean axial_cosmetics$draggingMinimap;
    @Unique private int axial_cosmetics$minimapDragOffsetX;
    @Unique private int axial_cosmetics$minimapDragOffsetY;
    @Shadow private int snapPositionX(int desired, int elementSize, int maxValue) { throw new AssertionError(); }
    @Shadow private int snapPositionY(int desired, int elementSize, int maxValue) { throw new AssertionError(); }

    @Inject(method = {"renderMoveMode"}, at = @At("RETURN"))
    private void axial$AxialConfigScreenMinimapMoveMixin$renderMinimapPreview(DrawContext context, MinecraftClient client, CallbackInfo ci) { MinimapRenderer.renderPreview(context, client); }

    @Inject(method = {"beginMoveDrag"}, at = @At("HEAD"), cancellable = true)
    private void axial$AxialConfigScreenMinimapMoveMixin$beginMinimapDrag(MinecraftClient client, double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (!MinimapConfig.isEnabled()) return;
        Screen screen = (Screen) (Object) this;
        int left = MinimapConfig.getX(screen.width), top = MinimapConfig.getY(screen.height);
        int size = MinimapConfig.getSize();
        if (mouseX >= left && mouseX < left + size && mouseY >= top && mouseY < top + size) {
            axial_cosmetics$draggingMinimap = true;
            axial_cosmetics$minimapDragOffsetX = (int) mouseX - left;
            axial_cosmetics$minimapDragOffsetY = (int) mouseY - top;
            cir.setReturnValue(true);
        }
    }

    @Inject(method = {"mouseDragged(Lcom/axial/compat/Click;DD)Z"}, at = @At("HEAD"), cancellable = true)
    private void axial$AxialConfigScreenMinimapMoveMixin$dragMinimap(Click click, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
        if (!axial_cosmetics$draggingMinimap) return;
        Screen screen = (Screen) (Object) this;
        int size = MinimapConfig.getSize();
        MinimapConfig.setPosition(snapPositionX((int) click.x() - axial_cosmetics$minimapDragOffsetX, size, Math.max(0, screen.width - size)), snapPositionY((int) click.y() - axial_cosmetics$minimapDragOffsetY, size, Math.max(0, screen.height - size)));
        cir.setReturnValue(true);
    }

    @Inject(method = {"mouseReleased(Lcom/axial/compat/Click;)Z"}, at = @At("HEAD"), cancellable = true)
    private void axial$AxialConfigScreenMinimapMoveMixin$releaseMinimap(Click click, CallbackInfoReturnable<Boolean> cir) {
        if (axial_cosmetics$draggingMinimap && click.button() == 0) { axial_cosmetics$draggingMinimap = false; MinimapConfig.save(); cir.setReturnValue(true); }
    }
}
