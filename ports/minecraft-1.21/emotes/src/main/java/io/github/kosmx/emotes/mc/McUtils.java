package io.github.kosmx.emotes.mc;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Identifier;

public class McUtils {
   public static final Text MOD_NAME = Text.literal("Emotecraft");
   public static final Text SLASH = Text.literal("/");

   public static Text fromJson(String json, WrapperLookup registries) {
      if (json != null && !json.isBlank()) {
         try {
            return (Text)TextCodecs.CODEC.parse(registries.getOps(JsonOps.INSTANCE), JsonParser.parseString(json)).getOrThrow();
         } catch (Throwable var3) {
            return Text.of(json);
         }
      } else {
         return ScreenTexts.EMPTY;
      }
   }

   public static Text fromJson(Object obj) {
      return fromJson(obj, DynamicRegistryManager.EMPTY);
   }

   public static Text fromJson(Object obj, WrapperLookup registries) {
      return switch (obj) {
         case null -> ScreenTexts.EMPTY;
         case String string -> fromJson(string, registries);
         case JsonElement element -> (Text)TextCodecs.CODEC.parse(registries.getOps(JsonOps.INSTANCE), element).getOrThrow();
         default -> throw new IllegalArgumentException("Can not create Text from " + obj.getClass().getName());
      };
   }

   public static Identifier newIdentifier(String id) {
      return Identifier.of("emotecraft", id);
   }
}
