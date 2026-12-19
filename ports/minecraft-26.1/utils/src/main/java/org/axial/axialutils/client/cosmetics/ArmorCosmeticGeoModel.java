/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client.cosmetics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticDefinition;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

@Environment(value=EnvType.CLIENT)
public final class ArmorCosmeticGeoModel
extends GeoModel<ArmorCosmeticItem> {
    private final ArmorCosmeticDefinition definition;

    public ArmorCosmeticGeoModel(ArmorCosmeticDefinition definition) {
        this.definition = definition;
    }

    public Identifier getModelResource(GeoRenderState renderState) {
        return this.definition.modelResource();
    }

    public Identifier getTextureResource(GeoRenderState renderState) {
        return this.definition.textureResource();
    }

    public Identifier getAnimationResource(ArmorCosmeticItem animatable) {
        return this.definition.animationResource();
    }

    public Identifier[] getAnimationResourceFallbacks(ArmorCosmeticItem animatable) {
        return new Identifier[0];
    }
}

