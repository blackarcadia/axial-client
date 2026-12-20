package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface LivingTransparencyState {
   boolean axialutils$shouldFade();

   void axialutils$setShouldFade(boolean var1);
}
