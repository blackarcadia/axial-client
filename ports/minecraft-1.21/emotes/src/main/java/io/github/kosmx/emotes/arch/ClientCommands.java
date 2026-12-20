package io.github.kosmx.emotes.arch;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.zigythebird.playeranimcore.animation.Animation;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.main.network.ClientEmotePlay;
import io.github.kosmx.emotes.mc.EmoteArgumentProvider;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class ClientCommands {
   public static final Text FORCED = Text.translatable("emotecraft.cant.override.forced");

   public static <T> void register(CommandDispatcher<T> dispatcher, CommandRegistryAccess registryAccess) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)CommandManager.literal("emotes-client")
               .then(
                  CommandManager.literal("play")
                     .then(
                        CommandManager.argument("emote", StringArgumentType.string())
                           .suggests(new EmoteArgumentProvider(ClientCommands::getEmotes))
                           .executes(ctx -> {
                              if (!ClientEmotePlay.clientStartLocalEmote(EmoteArgumentProvider.getEmote(getEmotes(ctx), ctx, "emote"))) {
                                 throw new SimpleCommandExceptionType(FORCED).create();
                              } else {
                                 return 0;
                              }
                           })
                     )
               ))
            .then(CommandManager.literal("stop").executes(ctx -> {
               if (ClientEmotePlay.isForcedEmote()) {
                  throw new SimpleCommandExceptionType(FORCED).create();
               } else {
                  ClientEmotePlay.clientStopLocalEmote();
                  return 0;
               }
            }))
      );
   }

   private static Map<UUID, Animation> getEmotes(CommandContext<ServerCommandSource> context) {
      return EmoteHolder.list.entrySet().stream().collect(Collectors.toMap(Entry::getKey, entry -> entry.getValue().emote));
   }
}
