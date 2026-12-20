package com.axial.cosmetics.mixin;

import java.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.*;
import net.minecraft.entity.boss.BossBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.*;

@Mixin(BossBarHud.class)
public interface BossBarHudAccessor {
    @Accessor("bossBars") Map<UUID,ClientBossBar> axial$bossBars();
    @Invoker("renderBossBar") void axial$renderBossBar(DrawContext context,int x,int y,BossBar bar);
}
