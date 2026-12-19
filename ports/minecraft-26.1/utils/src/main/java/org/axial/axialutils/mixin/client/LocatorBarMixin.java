/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.PartialTickSupplier;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.axial.axialutils.client.WarpWaypointManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={LocatorBarRenderer.class})
abstract class LocatorBarMixin {
    LocatorBarMixin() {
    }

    @Inject(method={"extractBackground"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$hideLocatorBar(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (LocatorBarMixin.shouldSuppressVanillaWaypoints()) {
            ci.cancel();
        }
    }

    @Inject(method={"extractRenderState"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$hideLocatorBarAddons(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (LocatorBarMixin.shouldSuppressVanillaWaypoints()) {
            ci.cancel();
        }
    }

    @Inject(method={"lambda$extractRenderState$1"}, at={@At(value="HEAD")}, cancellable=true)
    private void axialutils$hideLocatorWaypoint(Entity entity, Level world, PartialTickSupplier progress, GuiGraphicsExtractor context, int y, TrackedWaypoint waypoint, CallbackInfo ci) {
        if (LocatorBarMixin.shouldSuppressVanillaWaypoints()) {
            ci.cancel();
        }
    }

    private static boolean shouldSuppressVanillaWaypoints() {
        Minecraft client = Minecraft.getInstance();
        return client.level != null && WarpWaypointManager.isPrisonWorld((Level)client.level);
    }
}

