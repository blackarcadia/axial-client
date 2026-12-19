/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client.cosmetics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;

@Environment(value=EnvType.CLIENT)
public final class ArmorCosmeticItem
extends Item
implements GeoItem {
    public static final Identifier ID = Identifier.fromNamespaceAndPath((String)"axialutils", (String)"armor_cosmetic_dummy");
    public static final ResourceKey<Item> REGISTRY_KEY = ResourceKey.create((ResourceKey)Registries.ITEM, (Identifier)ID);
    public static final ArmorCosmeticItem INSTANCE = new ArmorCosmeticItem(new Item.Properties().setId(REGISTRY_KEY).stacksTo(1));
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);

    private ArmorCosmeticItem(Item.Properties settings) {
        super(settings);
    }

    public static void registerSyncedAnimatable() {
        GeoItem.registerSyncedAnimatable((SingletonGeoAnimatable)INSTANCE);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

