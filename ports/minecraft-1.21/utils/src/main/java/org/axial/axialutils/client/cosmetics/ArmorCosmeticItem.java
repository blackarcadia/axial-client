package org.axial.axialutils.client.cosmetics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.Item.Settings;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

@Environment(EnvType.CLIENT)
public final class ArmorCosmeticItem extends Item implements GeoItem {
   public static final Identifier ID = Identifier.of("axialutils", "armor_cosmetic_dummy");
   public static final RegistryKey<Item> REGISTRY_KEY = RegistryKey.of(RegistryKeys.ITEM, ID);
   public static final ArmorCosmeticItem INSTANCE = new ArmorCosmeticItem(new Settings().maxCount(1));
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   private ArmorCosmeticItem(Settings settings) {
      super(settings);
   }

   public static void registerSyncedAnimatable() {
      GeoItem.registerSyncedAnimatable(INSTANCE);
   }

   public void registerControllers(ControllerRegistrar controllers) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
