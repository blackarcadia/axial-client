package io.github.kosmx.emotes.mc;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.zigythebird.playeranimcore.animation.Animation;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.command.CommandSource;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.StringHelper;

public class EmoteArgumentProvider implements SuggestionProvider<ServerCommandSource> {
   public final Function<CommandContext<ServerCommandSource>, Map<UUID, Animation>> emotes;
   public final WrapperLookup registries;

   public EmoteArgumentProvider(Function<CommandContext<ServerCommandSource>, Map<UUID, Animation>> emotes) {
      this(DynamicRegistryManager.EMPTY, emotes);
   }

   public EmoteArgumentProvider(WrapperLookup registries, Function<CommandContext<ServerCommandSource>, Map<UUID, Animation>> emotes) {
      this.emotes = emotes;
      this.registries = registries;
   }

   public CompletableFuture<Suggestions> getSuggestions(CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {
      List<String> suggestions = new LinkedList<>();

      for (Animation emote : this.emotes.apply(context).values()) {
         if (emote.data().has("name")) {
            String name = McUtils.fromJson(emote.data().getRaw("name"), this.registries).getString();
            if (name.contains(" ")) {
               name = "\"" + name + "\"";
            }

            suggestions.add(StringHelper.stripInvalidChars(name));
         } else {
            suggestions.add(emote.uuid().toString());
         }
      }

      return CommandSource.suggestMatching(suggestions.toArray(String[]::new), builder);
   }

   public static Animation getEmote(Map<UUID, Animation> emotes, CommandContext<ServerCommandSource> context, String argumentName) throws CommandSyntaxException {
      String id = StringArgumentType.getString(context, argumentName);

      try {
         UUID emoteID = UUID.fromString(id);
         Animation emote = emotes.get(emoteID);
         if (emote == null) {
            throw new SimpleCommandExceptionType(Text.literal("No emote with ID: " + emoteID)).create();
         } else {
            return emote;
         }
      } catch (IllegalArgumentException var7) {
         for (Animation emotex : emotes.values()) {
            if (emotex.data().has("name")) {
               String name = StringHelper.stripInvalidChars(McUtils.fromJson(emotex.data().getRaw("name"), DynamicRegistryManager.EMPTY).getString());
               if (name.equals(id)) {
                  return emotex;
               }
            }
         }

         throw new SimpleCommandExceptionType(Text.literal("Not emote with name: " + id)).create();
      }
   }
}
