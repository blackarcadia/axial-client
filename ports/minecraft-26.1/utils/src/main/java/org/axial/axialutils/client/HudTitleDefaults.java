/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class HudTitleDefaults {
    public static final String INFORMATION_HUD = "INFORMATION HUD";
    public static final String SATCHEL_HUD = "SATCHEL HUD";
    public static final String CPS_HUD = "CPS HUD";
    public static final String ARMOR_HUD = "ARMOR HUD";

    private HudTitleDefaults() {
    }

    public static String valueOrDefault(String value, String defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? defaultValue : trimmed;
    }
}

