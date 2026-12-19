/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public interface LivingTransparencyState {
    public boolean axialutils$shouldFade();

    public void axialutils$setShouldFade(boolean var1);
}

