/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={HumanoidArmorLayer.class})
public abstract class ArmorFeatureRendererMixin {
    @Inject(method={"renderArmorPiece"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$hideVanillaArmorForCosmeticSlots(PoseStack matrices, SubmitNodeCollector queue, ItemStack stack, EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
        if ((slot == EquipmentSlot.FEET || slot == EquipmentSlot.HEAD) && ArmorCosmeticRegistry.find(stack, slot).isPresent()) {
            ci.cancel();
        }
    }
}

