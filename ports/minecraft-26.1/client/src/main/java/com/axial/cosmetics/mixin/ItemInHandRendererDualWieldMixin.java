package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.DualWieldVisuals;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Changes only the first-person render argument; vanilla combat and networking stay intact. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererDualWieldMixin {
    @WrapOperation(method="renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/ItemInHandRenderer;renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
    private void axial$mirrorWeaponSwing(ItemInHandRenderer renderer,AbstractClientPlayer player,float tickProgress,float pitch,
            InteractionHand hand,float swing,ItemStack stack,float equip,PoseStack matrices,SubmitNodeCollector commands,int light,Operation<Void> original){
        original.call(renderer,player,tickProgress,pitch,hand,DualWieldVisuals.swing(player,hand,tickProgress,swing),stack,equip,matrices,commands,light);
    }
}
