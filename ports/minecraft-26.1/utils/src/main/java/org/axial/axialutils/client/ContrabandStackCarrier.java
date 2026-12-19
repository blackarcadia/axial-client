/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;

@Environment(value=EnvType.CLIENT)
public interface ContrabandStackCarrier {
    public ItemStack axialutils$getContrabandStack();

    public void axialutils$setContrabandStack(ItemStack var1);
}

