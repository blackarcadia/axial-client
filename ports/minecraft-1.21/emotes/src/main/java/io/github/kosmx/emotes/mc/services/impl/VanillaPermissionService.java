package io.github.kosmx.emotes.mc.services.impl;

import io.github.kosmx.emotes.mc.services.IPermissionService;
import java.util.Optional;
import net.minecraft.server.command.ServerCommandSource;
import org.jetbrains.annotations.NotNull;

public class VanillaPermissionService implements IPermissionService {
   @Override
   public Optional<Boolean> getPermissionValue(@NotNull ServerCommandSource source, @NotNull String permission) {
      return Optional.empty();
   }

   @Override
   public boolean isActive() {
      return true;
   }

   @Override
   public int getPriority() {
      return -1000;
   }
}
