package io.github.kosmx.emotes.fabric.services;

import io.github.kosmx.emotes.mc.services.IPermissionService;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.command.ServerCommandSource;

/** Optional permission API integration; the vanilla fallback preserves command levels. */
public class FabricPermissionService implements IPermissionService {
    @Override public Optional<Boolean> getPermissionValue(ServerCommandSource source,String permission) {
        try {
            var api=Class.forName("me.lucko.fabric.api.permissions.v0.Permissions");
            return (Optional<Boolean>)api.getMethod("getPermissionValue",ServerCommandSource.class,String.class).invoke(null,source,permission);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Unsupported installed Fabric Permissions API",e);}
    }
    @Override public boolean isActive(){return FabricLoader.getInstance().isModLoaded("fabric-permissions-api-v0");}
}
