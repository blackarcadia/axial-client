package org.axial.axialutils.client;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import org.axial.axialutils.mixin.client.GameOptionsAccessor;
import org.axial.axialutils.mixin.client.SimpleOptionAccessor;

@Environment(EnvType.CLIENT)
public final class AxialVisualEffects {
   private static final double SMART_MINING_RADIUS_SQUARED = 144.0;
   private static final double FULL_BRIGHT_GAMMA = 1000.0;
   private static double savedGamma = Double.NaN;
   private static boolean fullBrightApplied;

   private AxialVisualEffects() {
   }

   public static void tick(MinecraftClient client) {
      updateFullBright(client);
   }

   public static void updateFullBright(MinecraftClient client) {
      if (client != null && client.options != null) {
         boolean enabled = AxialConfigManager.get().fullBrightEnabled;
         SimpleOption<Double> gammaOption = ((GameOptionsAccessor)client.options).axialutils$getGamma();
         double currentGamma = (Double)((SimpleOptionAccessor)(Object)gammaOption).axialutils$getValue();
         if (enabled) {
            if (!fullBrightApplied) {
               savedGamma = currentGamma;
               fullBrightApplied = true;
            }

            if (Math.abs(currentGamma - 1000.0) > 1.0E-4) {
               ((SimpleOptionAccessor)(Object)gammaOption).axialutils$setValue(1000.0);
            }
         } else {
            if (fullBrightApplied) {
               if (!Double.isNaN(savedGamma)) {
                  ((SimpleOptionAccessor)(Object)gammaOption).axialutils$setValue(savedGamma);
               }

               fullBrightApplied = false;
               savedGamma = Double.NaN;
            }
         }
      }
   }

   public static boolean shouldFadeLivingEntity(LivingEntity entity) {
      MinecraftClient client = MinecraftClient.getInstance();
      ClientPlayerEntity localPlayer = client.player;
      if (localPlayer == null || entity == null || entity == localPlayer) {
         return false;
      } else if (!AxialConfigManager.get().smartMiningEnabled) {
         return false;
      } else {
         return !isPickaxeLike(localPlayer.getMainHandStack()) && !isPickaxeLike(localPlayer.getOffHandStack())
            ? false
            : entity.squaredDistanceTo(localPlayer) <= 144.0;
      }
   }

   public static boolean shouldFadeEntity(Entity entity) {
      LivingEntity livingEntity;
      return entity instanceof LivingEntity && shouldFadeLivingEntity(livingEntity = (LivingEntity)entity);
   }

   private static boolean isPickaxeLike(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else if (stack.isIn(ItemTags.PICKAXES)) {
         return true;
      } else {
         String displayName = stack.getName().getString().toLowerCase(Locale.ROOT);
         if (displayName.contains("pickaxe")) {
            return true;
         } else {
            LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
            if (lore != null) {
               for (Text line : lore.lines()) {
                  if (line.getString().toLowerCase(Locale.ROOT).contains("pickaxe")) {
                     return true;
                  }
               }
            }

            return stack.getItem().toString().toLowerCase(Locale.ROOT).contains("pickaxe");
         }
      }
   }
}
