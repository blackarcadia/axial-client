package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.PlayerHeldItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Environment(EnvType.CLIENT)
@Mixin(PlayerHeldItemFeatureRenderer.class)
abstract class PlayerItemInHandLayerContrabandMixin {
}
