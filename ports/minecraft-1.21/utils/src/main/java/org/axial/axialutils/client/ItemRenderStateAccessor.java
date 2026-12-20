package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.ModelTransformationMode;

@Environment(EnvType.CLIENT)
public interface ItemRenderStateAccessor {
   ModelTransformationMode axialutils$getDisplayContext();
}
