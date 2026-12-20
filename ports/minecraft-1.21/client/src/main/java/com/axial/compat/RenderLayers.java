package com.axial.compat;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

public final class RenderLayers {
    private RenderLayers() {}
    public static RenderLayer entityCutoutNoCull(Identifier texture){return RenderLayer.getEntityCutoutNoCull(texture);}
    public static RenderLayer entityTranslucent(Identifier texture){return RenderLayer.getEntityTranslucent(texture);}
    public static RenderLayer armorEntityGlint(){return RenderLayer.getArmorEntityGlint();}
}
