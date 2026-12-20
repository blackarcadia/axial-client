package com.axial.cosmetics.mixin;
import com.axial.cosmetics.client.SmartMiningTargeting;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import java.util.function.Predicate;
@Mixin(GameRenderer.class)
public abstract class ClientPlayerSmartMiningTargetingMixin {
 @ModifyArg(method="findCrosshairTarget",at=@At(value="INVOKE",target="Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"),index=4)
 private Predicate<Entity> axial$filter(Predicate<Entity> vanilla){return SmartMiningTargeting.filter(vanilla);}
}
