/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(value=EnvType.CLIENT)
@Mixin(value={OptionInstance.class})
public interface SimpleOptionAccessor<T> {
    @Accessor(value="value")
    public T axialutils$getValue();

    @Accessor(value="value")
    public void axialutils$setValue(T var1);
}

