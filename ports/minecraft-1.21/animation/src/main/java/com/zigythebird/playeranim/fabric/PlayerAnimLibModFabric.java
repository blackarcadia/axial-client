package com.zigythebird.playeranim.fabric;

import com.zigythebird.playeranim.PlayerAnimLibMod;
import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranim.commands.PlayerAnimCommands;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resource.ResourceType;

public final class PlayerAnimLibModFabric extends PlayerAnimLibMod implements ClientModInitializer {
   public void onInitializeClient() {
      ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new PlayerAnimResources());
      if (FabricLoader.getInstance().isDevelopmentEnvironment()
         || ((ModContainer)FabricLoader.getInstance().getModContainer("player_animation_library").get())
            .getMetadata()
            .getVersion()
            .getFriendlyString()
            .contains("dev")) {
         ClientCommandRegistrationCallback.EVENT.register(PlayerAnimCommands::register);
      }

      super.init();
   }
}
