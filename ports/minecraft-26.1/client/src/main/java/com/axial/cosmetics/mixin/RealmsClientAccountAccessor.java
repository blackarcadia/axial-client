package com.axial.cosmetics.mixin;

import com.mojang.realmsclient.client.RealmsClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RealmsClient.class)
public interface RealmsClientAccountAccessor {
    @Accessor("realmsClientInstance")
    static void axial$setInstance(RealmsClient instance) {
        throw new AssertionError("Mixin accessor");
    }
}
