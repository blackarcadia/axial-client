package com.axial.cosmetics.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Gui.class)
public interface InGameHudScoreboardInvoker {
    @Invoker("displayScoreboardSidebar") void axial$renderSidebar(GuiGraphicsExtractor context,Objective objective);
}
