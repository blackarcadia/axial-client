package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class AxialKeybinds {
   private static final String CATEGORY = "key.categories.axialutils";
   private static final KeyBinding OPEN_SETTINGS = KeyBindingHelper.registerKeyBinding(
      new KeyBinding("key.axialutils.open_settings", Type.KEYSYM, 92, CATEGORY)
   );

   private AxialKeybinds() {
   }

   public static void register() {
   }

   public static void tick(MinecraftClient client) {
      while (OPEN_SETTINGS.wasPressed()) {
         if (client != null && client.world != null && client.player != null) {
            client.setScreen(new AxialConfigScreen(client.currentScreen));
         }
      }
   }
}
