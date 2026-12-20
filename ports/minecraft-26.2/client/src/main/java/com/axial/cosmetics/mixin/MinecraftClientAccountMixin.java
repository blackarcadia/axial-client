package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.AccountSessionAccess;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.telemetry.ClientTelemetryManager;

@Mixin(Minecraft.class)
public abstract class MinecraftClientAccountMixin implements AccountSessionAccess {
    @Shadow @Final @Mutable private User user;
    @Shadow @Final @Mutable private UserApiService userApiService;
    @Shadow @Final @Mutable private CompletableFuture<UserApiService.UserProperties> userPropertiesFuture;
    @Shadow @Final @Mutable private CompletableFuture<ProfileResult> profileFuture;
    @Shadow @Final @Mutable private ProfileKeyPairManager profileKeyPairManager;
    @Shadow @Final @Mutable private PlayerSocialManager playerSocialManager;
    @Shadow @Final @Mutable private ClientTelemetryManager telemetryManager;
    @Shadow @Final @Mutable private RealmsDataFetcher realmsDataFetcher;
    @Shadow private ReportingContext reportingContext;
    @Shadow @Final @Mutable private net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler remoteFriendListUpdateHandler;

    @Override
    public void axial$setAccount(User next, UserApiService service,
                                 UserApiService.UserProperties properties, ProfileResult profile) {
        Minecraft client = (Minecraft) (Object) this;
        if (!client.isSameThread() || client.level != null || client.getConnection() != null) {
            throw new IllegalStateException("Return to the main menu before switching accounts.");
        }
        telemetryManager.close();
        user = next;
        userApiService = service;
        userPropertiesFuture = CompletableFuture.completedFuture(properties);
        profileFuture = CompletableFuture.completedFuture(profile);
        profileKeyPairManager = next.getAccessToken().isBlank() ? ProfileKeyPairManager.EMPTY_KEY_MANAGER
                : ProfileKeyPairManager.create(service, next, client.gameDirectory.toPath());
        remoteFriendListUpdateHandler.stop();
        var friends = new com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService(client.getProxy()).createFriendsService(next.getAccessToken());
        remoteFriendListUpdateHandler = new net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler(friends,client);
        playerSocialManager = new PlayerSocialManager(client, service, friends, remoteFriendListUpdateHandler);
        if (playerSocialManager.isFriendListEnabled()) remoteFriendListUpdateHandler.start();
        telemetryManager = new ClientTelemetryManager(client, service, next);
        reportingContext = ReportingContext.create(ReportEnvironment.local(), service);
        RealmsClientAccountAccessor.axial$setInstance(null);
        realmsDataFetcher = new RealmsDataFetcher(RealmsClient.getOrCreate(client));
    }
}
