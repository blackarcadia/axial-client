package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.LegacyItemModels;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public abstract class ItemModelManagerCustomItemMixin {
    @Inject(method="getModel",at=@At("RETURN"),cancellable=true)
    private void axial$customItemModel(ItemStack stack,World world,LivingEntity entity,int seed,CallbackInfoReturnable<BakedModel> cir) {
        var custom=LegacyItemModels.resolve(stack);
        if(custom!=null)cir.setReturnValue(custom);
    }
}
