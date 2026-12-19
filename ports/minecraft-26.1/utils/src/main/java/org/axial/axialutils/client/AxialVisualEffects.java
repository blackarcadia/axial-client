/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.mixin.client.GameOptionsAccessor;
import org.axial.axialutils.mixin.client.SimpleOptionAccessor;

@Environment(value=EnvType.CLIENT)
public final class AxialVisualEffects {
    private static final double SMART_MINING_RADIUS_SQUARED = 144.0;
    private static final double FULL_BRIGHT_GAMMA = 1000.0;
    private static double savedGamma = Double.NaN;
    private static boolean fullBrightApplied;

    private AxialVisualEffects() {
    }

    public static void tick(Minecraft client) {
        AxialVisualEffects.updateFullBright(client);
    }

    public static void updateFullBright(Minecraft client) {
        if (client == null || client.options == null) {
            return;
        }
        boolean enabled = AxialConfigManager.get().fullBrightEnabled;
        OptionInstance<Double> gammaOption = ((GameOptionsAccessor)client.options).axialutils$getGamma();
        double currentGamma = (Double)((SimpleOptionAccessor)(Object)gammaOption).axialutils$getValue();
        if (enabled) {
            if (!fullBrightApplied) {
                savedGamma = currentGamma;
                fullBrightApplied = true;
            }
            if (Math.abs(currentGamma - 1000.0) > 1.0E-4) {
                ((SimpleOptionAccessor)(Object)gammaOption).axialutils$setValue(1000.0);
            }
            return;
        }
        if (fullBrightApplied) {
            if (!Double.isNaN(savedGamma)) {
                ((SimpleOptionAccessor)(Object)gammaOption).axialutils$setValue(savedGamma);
            }
            fullBrightApplied = false;
            savedGamma = Double.NaN;
        }
    }

    public static boolean shouldFadeLivingEntity(LivingEntity entity) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer localPlayer = client.player;
        if (localPlayer == null || entity == null || entity == localPlayer) {
            return false;
        }
        if (!AxialConfigManager.get().smartMiningEnabled) {
            return false;
        }
        if (!AxialVisualEffects.isPickaxeLike(localPlayer.getMainHandItem()) && !AxialVisualEffects.isPickaxeLike(localPlayer.getOffhandItem())) {
            return false;
        }
        return entity.distanceToSqr((Entity)localPlayer) <= 144.0;
    }

    public static boolean shouldFadeEntity(Entity entity) {
        LivingEntity livingEntity;
        return entity instanceof LivingEntity && AxialVisualEffects.shouldFadeLivingEntity(livingEntity = (LivingEntity)entity);
    }

    private static boolean isPickaxeLike(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ItemTags.PICKAXES)) {
            return true;
        }
        String displayName = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
        if (displayName.contains("pickaxe")) {
            return true;
        }
        ItemLore lore = (ItemLore)stack.getComponents().get(DataComponents.LORE);
        if (lore != null) {
            for (Component line : lore.lines()) {
                if (!line.getString().toLowerCase(Locale.ROOT).contains("pickaxe")) continue;
                return true;
            }
        }
        return stack.getItem().toString().toLowerCase(Locale.ROOT).contains("pickaxe");
    }
}
