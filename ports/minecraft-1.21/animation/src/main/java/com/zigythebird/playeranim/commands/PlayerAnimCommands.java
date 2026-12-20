package com.zigythebird.playeranim.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.zigythebird.playeranim.PlayerAnimLibMod;
import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.AnimationController;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import com.zigythebird.playeranimcore.network.AnimationBinary;
import com.zigythebird.playeranimcore.network.LegacyAnimationBinary;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.command.argument.UuidArgumentType;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.Identifier;

public class PlayerAnimCommands {
   public static <T> void register(CommandDispatcher<T> dispatcher, CommandRegistryAccess registryAccess) {
      dispatcher.register(
         (LiteralArgumentBuilder)CommandManager.literal("testPlayerAnimation")
            .then(
               CommandManager.argument("animationID", IdentifierArgumentType.identifier())
                  .suggests(new AnimationArgumentProvider())
                  .executes(PlayerAnimCommands::execute)
            )
      );
      dispatcher.register(
         (LiteralArgumentBuilder)CommandManager.literal("testLegacyAnimationBinary")
            .then(
               CommandManager.argument("animationID", IdentifierArgumentType.identifier())
                  .suggests(new AnimationArgumentProvider())
                  .then(
                     CommandManager.argument("version", IntegerArgumentType.integer(1, LegacyAnimationBinary.getCurrentVersion()))
                        .executes(PlayerAnimCommands::executeLegacy)
                  )
            )
      );
      dispatcher.register(
         (LiteralArgumentBuilder)CommandManager.literal("testAnimationBinary")
            .then(
               CommandManager.argument("animationID", IdentifierArgumentType.identifier())
                  .suggests(new AnimationArgumentProvider())
                  .then(CommandManager.argument("version", IntegerArgumentType.integer(1, 5)).executes(PlayerAnimCommands::executeBinary))
            )
      );
      dispatcher.register(
         (LiteralArgumentBuilder)CommandManager.literal("testMannequin")
            .then(
               CommandManager.argument("animationID", IdentifierArgumentType.identifier())
                  .suggests(new AnimationArgumentProvider())
                  .then(CommandManager.argument("mannequin", UuidArgumentType.uuid()).executes(PlayerAnimCommands::executeMannequin))
            )
      );
   }

   private static int execute(CommandContext<ServerCommandSource> context) {
      Identifier animation = IdentifierArgumentType.getIdentifier(context, "animationID");
      return playAnimation(PlayerAnimResources.getAnimation(animation));
   }

   private static int executeLegacy(CommandContext<ServerCommandSource> context) {
      Animation animation = Objects.requireNonNull(PlayerAnimResources.getAnimation(IdentifierArgumentType.getIdentifier(context, "animationID")));
      int version = IntegerArgumentType.getInteger(context, "version");
      ByteBuf byteBuffer = Unpooled.buffer(LegacyAnimationBinary.calculateSize(animation, version));
      LegacyAnimationBinary.write(animation, byteBuffer, version);

      int e;
      try {
         e = playAnimation(LegacyAnimationBinary.read(byteBuffer, version));
      } catch (IOException var8) {
         throw new RuntimeException(var8);
      } finally {
         byteBuffer.release();
      }

      return e;
   }

   private static int executeBinary(CommandContext<ServerCommandSource> context) {
      Animation animation = Objects.requireNonNull(PlayerAnimResources.getAnimation(IdentifierArgumentType.getIdentifier(context, "animationID")));
      int version = IntegerArgumentType.getInteger(context, "version");
      ByteBuf byteBuf = Unpooled.buffer();
      AnimationBinary.write(byteBuf, version, animation);
      return playAnimation(AnimationBinary.read(byteBuf, version));
   }

   private static int playAnimation(Animation animation) {
      AnimationController controller = (AnimationController)PlayerAnimationAccess.getPlayerAnimationLayer(
         Objects.requireNonNull(MinecraftClient.getInstance().player), PlayerAnimLibMod.ANIMATION_LAYER_ID
      );
      if (controller == null) {
         return 0;
      } else {
         controller.triggerAnimation(RawAnimation.begin().thenPlay(animation));
         return 1;
      }
   }

   private static int executeMannequin(CommandContext<ServerCommandSource> context) {
      Animation animation = Objects.requireNonNull(PlayerAnimResources.getAnimation(IdentifierArgumentType.getIdentifier(context, "animationID")));
      AbstractClientPlayerEntity avatar = (AbstractClientPlayerEntity)Objects.requireNonNull(MinecraftClient.getInstance().world.getPlayerByUuid(UuidArgumentType.getUuid(context, "mannequin")));
      AnimationController controller = (AnimationController)PlayerAnimationAccess.getPlayerAnimationLayer(avatar, PlayerAnimLibMod.ANIMATION_LAYER_ID);
      if (controller == null) {
         return 0;
      } else {
         controller.triggerAnimation(RawAnimation.begin().thenPlay(animation));
         return 1;
      }
   }
}
