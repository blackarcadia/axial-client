package io.github.kosmx.emotes.mc;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.zigythebird.playeranimcore.animation.Animation;
import io.github.kosmx.emotes.api.events.server.ServerEmoteAPI;
import io.github.kosmx.emotes.mc.services.IPermissionService;
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import io.github.kosmx.emotes.mc.compat.PermissionLevel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager.RegistrationEnvironment;
import net.minecraft.text.Text;

public final class ServerCommands {
   public static final List<String> PERMISSIONS = List.of(
      "emotes.play.player", "emotes.stop.player", "emotes.stop.forced", "emotes.play.showhidden", "emotes.reload"
   );

   public static <T> void register(CommandDispatcher<T> dispatcher, CommandRegistryAccess registryAccess, RegistrationEnvironment environment) {
      register(dispatcher, environment == RegistrationEnvironment.DEDICATED);
   }

   public static <T> void register(CommandDispatcher<T> dispatcher, boolean isDedicated) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)CommandManager.literal("emotes")
                  .then(
                     CommandManager.literal("play")
                        .then(
                           ((RequiredArgumentBuilder)CommandManager.argument("emote", StringArgumentType.string())
                                 .suggests(new EmoteArgumentProvider(ServerCommands::getEmotes))
                                 .executes(
                                    context -> {
                                       UUID player = ((ServerCommandSource)context.getSource()).getPlayerOrThrow().getUuid();
                                       boolean admin = IPermissionService.INSTANCE
                                          .check((ServerCommandSource)context.getSource(), "emotes.stop.forced", PermissionLevel.GAMEMASTERS);
                                       if (!admin && ServerEmoteAPI.isForcedEmote(player)) {
                                          throw new SimpleCommandExceptionType(Text.literal("Can't stop forced emote without admin rights")).create();
                                       } else {
                                          Animation emote = EmoteArgumentProvider.getEmote(getEmotes(context), context, "emote");
                                          ServerEmoteAPI.playEmote(player, emote, false);
                                          return 0;
                                       }
                                    }
                                 ))
                              .then(
                                 ((RequiredArgumentBuilder)((RequiredArgumentBuilder)CommandManager.argument("avatar", EntityArgumentType.entities())
                                          .requires(IPermissionService.INSTANCE.require("emotes.play.player", PermissionLevel.MODERATORS)))
                                       .executes(
                                          context -> {
                                             ServerEmoteAPI.playEmote(
                                                getAvatar(context, "avatar").getUuid(),
                                                EmoteArgumentProvider.getEmote(getEmotes(context), context, "emote"),
                                                false
                                             );
                                             return 0;
                                          }
                                       ))
                                    .then(
                                       CommandManager.argument("forced", BoolArgumentType.bool())
                                          .executes(
                                             context -> {
                                                ServerEmoteAPI.playEmote(
                                                   getAvatar(context, "avatar").getUuid(),
                                                   EmoteArgumentProvider.getEmote(getEmotes(context), context, "emote"),
                                                   BoolArgumentType.getBool(context, "forced")
                                                );
                                                return 0;
                                             }
                                          )
                                    )
                              )
                        )
                  ))
               .then(
                  ((LiteralArgumentBuilder)CommandManager.literal("stop").executes(context -> {
                        boolean admin = IPermissionService.INSTANCE
                           .check((ServerCommandSource)context.getSource(), "emotes.stop.forced", PermissionLevel.GAMEMASTERS);
                        UUID player = ((ServerCommandSource)context.getSource()).getPlayerOrThrow().getUuid();
                        if (!admin && ServerEmoteAPI.isForcedEmote(player)) {
                           throw new SimpleCommandExceptionType(Text.literal("Can't stop forced emote without admin rights")).create();
                        } else {
                           ServerEmoteAPI.playEmote(player, null, false);
                           return 0;
                        }
                     }))
                     .then(
                        ((RequiredArgumentBuilder)CommandManager.argument("avatar", EntityArgumentType.entity())
                              .requires(IPermissionService.INSTANCE.require("emotes.stop.player", PermissionLevel.MODERATORS)))
                           .executes(context -> {
                              ServerEmoteAPI.playEmote(getAvatar(context, "avatar").getUuid(), null, false);
                              return 0;
                           })
                     )
               ))
            .then(
               ((LiteralArgumentBuilder)CommandManager.literal("reload")
                     .requires(ctx -> IPermissionService.INSTANCE.check(ctx, "emotes.reload", PermissionLevel.ADMINS) && isDedicated))
                  .executes(context -> {
                     UniversalEmoteSerializer.loadEmotes();
                     return 0;
                  })
            )
      );
   }

   private static Map<UUID, Animation> getEmotes(CommandContext<ServerCommandSource> context) {
      return IPermissionService.INSTANCE.check((ServerCommandSource)context.getSource(), "emotes.play.showhidden", PermissionLevel.MODERATORS)
         ? UniversalEmoteSerializer.getLoadedEmotes()
         : UniversalEmoteSerializer.SERVER_EMOTES;
   }

   public static AbstractClientPlayerEntity getAvatar(CommandContext<ServerCommandSource> context, String name) throws CommandSyntaxException {
      if (EntityArgumentType.getEntity(context, name) instanceof AbstractClientPlayerEntity avatar) {
         return avatar;
      } else {
         throw new SimpleCommandExceptionType(Text.literal("The specified entity must be an avatar!")).create();
      }
   }
}
