package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.HitIndicators;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPlayNetworkHandlerHitIndicatorsMixin {
    // TAIL runs after the vanilla packet handler has enforced the client thread.
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void axial$hitIndicator(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        HitIndicators.onDamage(packet);
    }
    @WrapOperation(method = "handleSetEntityData", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValues(Ljava/util/List;)V"))
    private void axial$healthDelta(SynchedEntityData tracker, List<SynchedEntityData.DataValue<?>> values, Operation<Void> original,
                                    net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket packet) {
        var client = Minecraft.getInstance();
        LivingEntity target = client.level != null && client.level.getEntity(packet.id()) instanceof LivingEntity living ? living : null;
        float previous = target == null ? 0 : target.getHealth();
        original.call(tracker, values);
        if (target != null && target.getHealth() < previous) HitIndicators.healthChanged(target, previous);
    }
}
