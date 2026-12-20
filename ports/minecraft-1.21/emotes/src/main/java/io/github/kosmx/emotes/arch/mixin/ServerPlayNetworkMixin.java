package io.github.kosmx.emotes.arch.mixin;

import io.github.kosmx.emotes.arch.network.EmotesMixinNetwork;
import io.github.kosmx.emotes.arch.network.ModdedServerPlayNetwork;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkMixin extends ServerCommonNetworkHandler implements EmotesMixinNetwork {
   @Unique
   private final ModdedServerPlayNetwork emotecraft$instance = new ModdedServerPlayNetwork((ServerPlayNetworkHandler)(Object)this);

   public ServerPlayNetworkMixin(MinecraftServer minecraftServer, ClientConnection connection, ConnectedClientData commonListenerCookie) {
      super(minecraftServer, connection, commonListenerCookie);
   }

   @NotNull
   @Override
   public ModdedServerPlayNetwork emotecraft$getServerNetworkInstance() {
      return this.emotecraft$instance;
   }
}
