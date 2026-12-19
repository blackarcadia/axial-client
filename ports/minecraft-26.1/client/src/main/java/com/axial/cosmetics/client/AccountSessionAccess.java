package com.axial.cosmetics.client;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.client.User;

public interface AccountSessionAccess {
    void axial$setAccount(User session, UserApiService service,
                          UserApiService.UserProperties properties, ProfileResult profile);
}
