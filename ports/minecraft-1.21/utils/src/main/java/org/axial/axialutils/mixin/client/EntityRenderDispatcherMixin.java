package org.axial.axialutils.mixin.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
abstract class EntityRenderDispatcherMixin {
    @Inject(method="render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",at=@At("HEAD"),cancellable=true)
    private void axialutils$hideDroppedItems(ItemEntity item,float yaw,float tickDelta,MatrixStack matrices,VertexConsumerProvider vertices,int light,CallbackInfo ci) {
        if(!Boolean.TRUE.equals(AxialConfigManager.get().showEntityRendering)) ci.cancel();
    }
}
