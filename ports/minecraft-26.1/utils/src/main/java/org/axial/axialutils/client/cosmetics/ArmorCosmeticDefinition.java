/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client.cosmetics;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticGeoRenderer;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticItem;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRenderMode;
import com.geckolib.renderer.GeoArmorRenderer;

@Environment(value=EnvType.CLIENT)
public final class ArmorCosmeticDefinition {
    private final int customModelData;
    private final EquipmentSlot slot;
    private final Identifier modelResource;
    private final Identifier textureResource;
    private final Identifier animationResource;
    private final ArmorCosmeticRenderMode renderMode;
    private final List<GeoArmorRenderer.ArmorSegment> segments;
    private final ArmorCosmeticGeoRenderer renderer;

    public ArmorCosmeticDefinition(int customModelData, EquipmentSlot slot, Identifier modelResource, Identifier textureResource, Identifier animationResource, ArmorCosmeticRenderMode renderMode, List<GeoArmorRenderer.ArmorSegment> segments) {
        this.customModelData = customModelData;
        this.slot = slot;
        this.modelResource = modelResource;
        this.textureResource = textureResource;
        this.animationResource = animationResource;
        this.renderMode = renderMode;
        this.segments = List.copyOf(segments);
        this.renderer = new ArmorCosmeticGeoRenderer(this);
    }

    public int customModelData() {
        return this.customModelData;
    }

    public EquipmentSlot slot() {
        return this.slot;
    }

    public Identifier modelResource() {
        return this.modelResource;
    }

    public Identifier textureResource() {
        return this.textureResource;
    }

    public Identifier animationResource() {
        return this.animationResource;
    }

    public ArmorCosmeticRenderMode renderMode() {
        return this.renderMode;
    }

    public List<GeoArmorRenderer.ArmorSegment> segments() {
        return this.segments;
    }

    public ArmorCosmeticItem animatable() {
        return ArmorCosmeticItem.INSTANCE;
    }

    public ArmorCosmeticGeoRenderer renderer() {
        return this.renderer;
    }
}

