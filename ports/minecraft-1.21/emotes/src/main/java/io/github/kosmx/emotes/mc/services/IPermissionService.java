package io.github.kosmx.emotes.mc.services;

import io.github.kosmx.emotes.api.services.IEmotecraftService;
import io.github.kosmx.emotes.common.tools.ServiceLoaderUtil;
import io.github.kosmx.emotes.mc.services.impl.VanillaPermissionService;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import io.github.kosmx.emotes.mc.compat.PermissionLevel;

import net.minecraft.server.command.ServerCommandSource;
import org.jetbrains.annotations.NotNull;

public interface IPermissionService extends IEmotecraftService {
   IPermissionService INSTANCE = ServiceLoaderUtil.loadService(IPermissionService.class, VanillaPermissionService::new);

   default Predicate<ServerCommandSource> require(@NotNull String permission, PermissionLevel defaultValue) {
      Objects.requireNonNull(permission, "permission");
      return player -> this.check(player, permission, defaultValue);
   }

   default boolean check(@NotNull ServerCommandSource source, @NotNull String permission, PermissionLevel defaultValue) {
      return this.getPermissionValue(source, permission).orElseGet(() -> source.hasPermissionLevel(defaultValue.level()));
   }

   Optional<Boolean> getPermissionValue(@NotNull ServerCommandSource var1, @NotNull String var2);
}
