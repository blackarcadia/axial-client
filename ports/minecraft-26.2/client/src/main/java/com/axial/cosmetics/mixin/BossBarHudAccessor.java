package com.axial.cosmetics.mixin;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.*;

@Mixin(BossHealthOverlay.class)
public interface BossBarHudAccessor {
    @Accessor("events") Map<UUID,LerpingBossEvent> axial$bossBars();
    @Invoker("extractBar") void axial$renderBossBar(GuiGraphicsExtractor context,int x,int y,BossEvent bar);
}
