/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils;

import net.fabricmc.api.ModInitializer;

public class AxialUtils
implements ModInitializer {
    public void onInitialize() {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) {
            org.axial.axialutils.client.AxialClientBootstrap.registerArmorCosmeticItem();
        }
    }
}

