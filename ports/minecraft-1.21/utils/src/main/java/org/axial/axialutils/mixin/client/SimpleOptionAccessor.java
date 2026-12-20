package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor<T> {
   @Accessor("value")
   T axialutils$getValue();

   @Accessor("value")
   void axialutils$setValue(T var1);
}
