/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.axial.axialutils.client.ContrabandStackCarrier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={ItemModelResolver.class})
abstract class ItemModelManagerContrabandMixin {
    ItemModelManagerContrabandMixin() {
    }

    @Inject(method={"updateForTopItem"}, at={@At(value="HEAD")})
    private void axialutils$setContrabandStackForClearAndUpdate(ItemStackRenderState renderState, ItemStack stack, ItemDisplayContext displayContext, Level world, ItemOwner heldItemContext, int seed, CallbackInfo ci) {
        ((ContrabandStackCarrier)renderState).axialutils$setContrabandStack(stack);
    }

    @Inject(method={"appendItemLayers"}, at={@At(value="HEAD")})
    private void axialutils$setContrabandStackForUpdate(ItemStackRenderState renderState, ItemStack stack, ItemDisplayContext displayContext, Level world, ItemOwner heldItemContext, int seed, CallbackInfo ci) {
        ((ContrabandStackCarrier)renderState).axialutils$setContrabandStack(stack);
    }
}

