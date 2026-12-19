/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialVisualEffects;
import org.axial.axialutils.client.LivingTransparencyState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={LivingEntityRenderer.class})
abstract class LivingEntityRendererMixin {
    private static final int FADED_COLOR = 0x66FFFFFF;

    LivingEntityRendererMixin() {
    }

    @Shadow
    public abstract Identifier getTextureLocation(LivingEntityRenderState var1);

    @Inject(method={"extractRenderState"}, at={@At(value="TAIL")})
    private void axialutils$fadeLivingEntitiesWhileHoldingPickaxe(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (state instanceof LivingTransparencyState) {
            LivingTransparencyState transparencyState = (LivingTransparencyState)state;
            transparencyState.axialutils$setShouldFade(AxialVisualEffects.shouldFadeLivingEntity(entity));
        }
    }

    @Inject(method={"getModelTint"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$overrideMixColor(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        LivingTransparencyState transparencyState;
        if (state instanceof LivingTransparencyState && (transparencyState = (LivingTransparencyState)state).axialutils$shouldFade()) {
            cir.setReturnValue(0x66FFFFFF);
        }
    }

    @Inject(method={"getShadowRadius"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$disableLivingShadows(LivingEntityRenderState state, CallbackInfoReturnable<Float> cir) {
        if (!Boolean.TRUE.equals(AxialConfigManager.get().showPlayerShadows)) {
            cir.setReturnValue(Float.valueOf(0.0f));
        }
    }

    @Inject(method={"getRenderType"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$forceTranslucentLayer(LivingEntityRenderState state, boolean showBody, boolean translucent, boolean showOutline, CallbackInfoReturnable<RenderType> cir) {
        LivingTransparencyState transparencyState;
        if (!(state instanceof LivingTransparencyState) || !(transparencyState = (LivingTransparencyState)state).axialutils$shouldFade()) {
            return;
        }
        Identifier texture = this.getTextureLocation(state);
        cir.setReturnValue(RenderTypes.entityTranslucentCullItemTarget((Identifier)texture));
    }
}

