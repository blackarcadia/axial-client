/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.ContrabandStackCarrier;
import org.axial.axialutils.client.ItemRenderStateAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={ItemStackRenderState.class})
abstract class ItemRenderStateContrabandMixin
implements ContrabandStackCarrier,
ItemRenderStateAccessor {
    @Unique
    private ItemStack axialutils$contrabandStack = ItemStack.EMPTY;

    ItemRenderStateContrabandMixin() {
    }

    @Override
    public ItemStack axialutils$getContrabandStack() {
        return this.axialutils$contrabandStack;
    }

    @Override
    public void axialutils$setContrabandStack(ItemStack stack) {
        this.axialutils$contrabandStack = stack == null ? ItemStack.EMPTY : stack;
    }

    @Override
    @Accessor(value="displayContext")
    public abstract ItemDisplayContext axialutils$getDisplayContext();

    @Inject(method={"submit"}, at={@At(value="RETURN")})
    private void axialutils$clearContrabandStack(PoseStack matrices, SubmitNodeCollector queue, int light, int overlay, int extra, CallbackInfo ci) {
        this.axialutils$contrabandStack = ItemStack.EMPTY;
    }
}

