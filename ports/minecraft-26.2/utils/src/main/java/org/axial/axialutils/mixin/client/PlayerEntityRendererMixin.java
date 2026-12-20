/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import org.axial.axialutils.client.PlayerTransparencyState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={AvatarRenderer.class})
abstract class PlayerEntityRendererMixin {
    private static final double TRANSPARENCY_RADIUS_SQUARED = 144.0;

    PlayerEntityRendererMixin() {
    }

    @Inject(method={"extractRenderState"}, at={@At(value="TAIL")})
    private void axialutils$fadeNearbyPlayersWhileHoldingPickaxe(Avatar entity, AvatarRenderState state, float tickDelta, CallbackInfo ci) {
        boolean shouldFade = PlayerEntityRendererMixin.shouldFade((Entity)entity);
        ((PlayerTransparencyState)state).axialutils$setShouldFade(shouldFade);
    }

    private static boolean shouldFade(Entity entity) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer localPlayer = client.player;
        if (localPlayer == null || entity == null || entity == localPlayer) {
            return false;
        }
        if (!PlayerEntityRendererMixin.isPickaxeLike(localPlayer.getMainHandItem()) && !PlayerEntityRendererMixin.isPickaxeLike(localPlayer.getOffhandItem())) {
            return false;
        }
        return entity.distanceToSqr((Entity)localPlayer) <= 144.0;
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
