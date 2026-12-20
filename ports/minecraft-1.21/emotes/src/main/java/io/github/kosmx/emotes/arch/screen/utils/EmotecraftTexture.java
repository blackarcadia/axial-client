package io.github.kosmx.emotes.arch.screen.utils;

import io.github.kosmx.emotes.mc.McUtils;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public enum EmotecraftTexture {
   HEADER_SEPARATOR(Screen.HEADER_SEPARATOR_TEXTURE, Screen.INWORLD_HEADER_SEPARATOR_TEXTURE),
   FOOTER_SEPARATOR(Screen.FOOTER_SEPARATOR_TEXTURE, Screen.INWORLD_FOOTER_SEPARATOR_TEXTURE),
   MENU_LIST_BACKGROUND(EntryListWidget.MENU_LIST_BACKGROUND_TEXTURE, EntryListWidget.INWORLD_MENU_LIST_BACKGROUND_TEXTURE);

   private final Identifier minecraft;
   private final Identifier minecraftInWorld;
   private final Identifier emotecraft;
   private final Identifier emotecraftInWorld;

   private EmotecraftTexture(Identifier minecraft, Identifier minecraftInWorld) {
      this(minecraft, minecraftInWorld, McUtils.newIdentifier(minecraft.getPath()), McUtils.newIdentifier(minecraftInWorld.getPath()));
   }

   private EmotecraftTexture(Identifier minecraft, Identifier minecraftInWorld, Identifier emotecraft, Identifier emotecraftInWorld) {
      this.minecraft = minecraft;
      this.minecraftInWorld = minecraftInWorld;
      this.emotecraft = emotecraft;
      this.emotecraftInWorld = emotecraftInWorld;
   }

   public Identifier identifier(boolean inWorld) {
      ResourceManager manager = MinecraftClient.getInstance().getResourceManager();
      if (inWorld) {
         Optional<Resource> resourceInWorld = manager.getResource(this.emotecraftInWorld);
         if (resourceInWorld.isPresent()) {
            return this.emotecraftInWorld;
         } else {
            Optional<Resource> resource = manager.getResource(this.emotecraft);
            return resource.isPresent() ? this.emotecraft : this.minecraftInWorld;
         }
      } else {
         Optional<Resource> resource = manager.getResource(this.emotecraft);
         return resource.isEmpty() ? this.minecraft : this.emotecraft;
      }
   }
}
