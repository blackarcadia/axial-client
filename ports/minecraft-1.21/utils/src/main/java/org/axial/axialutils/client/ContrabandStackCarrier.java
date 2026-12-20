package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public interface ContrabandStackCarrier {
   ItemStack axialutils$getContrabandStack();

   void axialutils$setContrabandStack(ItemStack var1);
}
