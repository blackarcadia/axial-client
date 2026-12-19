package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ScoreboardHudConfig;
import com.axial.cosmetics.client.ScoreboardNumbers;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.scores.PlayerScoreEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public abstract class InGameHudScoreboardNumbersMixin {
    // Replace the formatted sidebar score before vanilla measures it. Per-entry server
    // number formats are hidden too, while score values and sorting remain untouched.
    @WrapOperation(method="lambda$displayScoreboardSidebar$1", at=@At(value="INVOKE",
            target="Lnet/minecraft/world/scores/PlayerScoreEntry;formatValue(Lnet/minecraft/network/chat/numbers/NumberFormat;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent axial$sidebarNumber(PlayerScoreEntry entry, NumberFormat format, Operation<MutableComponent> original) {
        return ScoreboardNumbers.resolve(original.call(entry, format), entry.value(), ScoreboardHudConfig.showNumbers());
    }
}
