/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.axial.axialutils.client.AxialConfigScreen;

@Environment(value=EnvType.CLIENT)
public final class AxialKeybinds {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register((Identifier)Identifier.fromNamespaceAndPath((String)"axialutils", (String)"controls"));
    private static final KeyMapping OPEN_SETTINGS = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.axialutils.open_settings", InputConstants.Type.KEYSYM, 92, CATEGORY));

    private AxialKeybinds() {
    }

    public static void register() {
    }

    public static void tick(Minecraft client) {
        while (OPEN_SETTINGS.consumeClick()) {
            if (client == null || client.level == null || client.player == null) continue;
            client.gui.setScreen((Screen)new AxialConfigScreen(client.gui.screen()));
        }
    }
}
