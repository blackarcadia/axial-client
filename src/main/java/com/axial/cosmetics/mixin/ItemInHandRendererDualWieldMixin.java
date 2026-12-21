package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.DualWieldVisuals;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Changes only the first-person render argument; vanilla combat and networking stay intact. */
@Mixin(HeldItemRenderer.class)
public abstract class ItemInHandRendererDualWieldMixin {
    @WrapOperation(method="renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"))
    private void axial$mirrorWeaponSwing(HeldItemRenderer renderer,AbstractClientPlayerEntity player,float tickProgress,float pitch,
            Hand hand,float swing,ItemStack stack,float equip,MatrixStack matrices,OrderedRenderCommandQueue commands,int light,Operation<Void> original){
        original.call(renderer,player,tickProgress,pitch,hand,DualWieldVisuals.swing(player,hand,tickProgress,swing),stack,equip,matrices,commands,light);
    }
}
