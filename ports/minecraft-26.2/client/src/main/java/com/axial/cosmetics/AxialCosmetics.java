package com.axial.cosmetics;

import com.axial.cosmetics.client.AlienHuskEntityRenderer;
import com.axial.cosmetics.client.BundledEmoteSynchronizer;
import com.axial.cosmetics.client.CosmeticFeatureRenderer;
import com.axial.cosmetics.client.CrosshairConfigManager;
import com.axial.cosmetics.client.CrosshairDynamicState;
import com.axial.cosmetics.client.ChunkBordersConfig;
import com.axial.cosmetics.client.ItemScalerConfig;
import com.axial.cosmetics.client.EnchantGlintConfig;
import com.axial.cosmetics.client.InformationHudExtrasConfig;
import com.axial.cosmetics.client.MenuMusicConfig;
import com.axial.cosmetics.client.MenuMusicController;
import com.axial.cosmetics.client.MinimapFullScreen;
import com.axial.cosmetics.client.MinimapExploration;
import com.axial.cosmetics.client.MinimapMapPayload;
import com.axial.cosmetics.client.MinimapRenderer;
import com.axial.cosmetics.client.MinimapServerOverview;
import com.axial.cosmetics.client.WeatherDetectorModelRegistry;
import com.axial.cosmetics.client.ThirdPersonNameTagsConfig;
import com.axial.cosmetics.client.CreateWaypointScreen;
import com.axial.cosmetics.client.VerifiedMobAttack;
import com.axial.cosmetics.client.WaypointWorldRenderer;
import com.axial.cosmetics.data.CosmeticManager;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.main.config.ClientConfig;
import io.github.kosmx.emotes.main.config.CloseWheel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class AxialCosmetics implements ClientModInitializer {
    public static final String MOD_ID = "axial_cosmetics";
    private static final CosmeticManager COSMETIC_MANAGER = new CosmeticManager();
    private KeyMapping reloadKey;
    private KeyMapping menuKey;
    private KeyMapping modMenuKey;
    private static KeyMapping createWaypointKey;
    private static KeyMapping chunkBordersToggleKey;
    private static KeyMapping minimapMapKey;
    private static boolean minimapPlayerWasDead;

    @Override
    public void onInitializeClient() {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("axial_launcher_bridge"))
            com.axial.cosmetics.launcher.LegacyLauncherMigration.schedule();
        BundledEmoteSynchronizer.synchronize();
        com.axial.cosmetics.client.VpsEmoteAssets.start();
        com.axial.cosmetics.client.EmoteMenuTheme.initialize();
        com.axial.cosmetics.client.AuraRenderLayers.initialize();
        com.axial.cosmetics.client.EmoteRelay.initialize();
        com.axial.cosmetics.client.NpcEmoteDirector.initialize();
        com.axial.cosmetics.client.CosmeticReplay.initialize();
        PayloadTypeRegistry.serverboundPlay().register(com.axial.cosmetics.client.GangDirectoryPayload.ID,com.axial.cosmetics.client.GangDirectoryPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.axial.cosmetics.client.GangDirectoryPayload.ID,com.axial.cosmetics.client.GangDirectoryPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(com.axial.cosmetics.client.GangDirectoryPayload.ID,(payload,context)->{
            var client=context.client();var connection=client.getConnection();
            client.execute(()->{if(client.getConnection()==connection&&client.gui.screen() instanceof com.axial.cosmetics.client.GangsScreen)com.axial.cosmetics.client.GangDirectoryGuide.receive(payload.data());});
        });

        com.axial.cosmetics.client.PerformanceConfig.load();
        com.axial.cosmetics.client.KeystrokesConfig.load();
        com.axial.cosmetics.client.IslandXpHudConfig.load();
        com.axial.cosmetics.client.CooldownsConfig.load();
        PayloadTypeRegistry.clientboundPlay().register(com.axial.cosmetics.client.CombatCooldownPayload.ID,com.axial.cosmetics.client.CombatCooldownPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(com.axial.cosmetics.client.CombatCooldownPayload.ID,(payload,context)->{
            var client=context.client();var connection=client.getConnection();
            client.execute(()->{if(client.getConnection()==connection)com.axial.cosmetics.client.CombatCooldownHud.receive(payload.data());});
        });

        PayloadTypeRegistry.serverboundPlay().register(com.axial.cosmetics.client.EnchantmentPayload.ID, com.axial.cosmetics.client.EnchantmentPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.axial.cosmetics.client.EnchantmentPayload.ID, com.axial.cosmetics.client.EnchantmentPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(com.axial.cosmetics.client.EnchantmentPayload.ID, (payload, context) -> {
            var client=context.client();var connection=client.getConnection();
            client.execute(() -> {if(client.getConnection()==connection)com.axial.cosmetics.client.EnchantmentGuide.receive(payload.data());});
        });
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->{
            com.axial.cosmetics.client.EnchantmentGuide.reset();com.axial.cosmetics.client.GangDirectoryGuide.reset();com.axial.cosmetics.client.PetCooldownOverlay.reset();com.axial.cosmetics.client.CombatCooldownHud.reset();
        });
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{
            com.axial.cosmetics.client.EnchantmentGuide.reset();com.axial.cosmetics.client.GangDirectoryGuide.reset();com.axial.cosmetics.client.PetCooldownOverlay.reset();com.axial.cosmetics.client.CombatCooldownHud.reset();
        });

        PayloadTypeRegistry.serverboundPlay().register(com.axial.cosmetics.client.WorldMapPayload.ID, com.axial.cosmetics.client.WorldMapPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.axial.cosmetics.client.WorldMapPayload.ID, com.axial.cosmetics.client.WorldMapPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(com.axial.cosmetics.client.WorldMapPayload.ID, (payload, context) -> {
            var client=context.client();var world=client.level;var connection=client.getConnection();
            client.execute(() -> {
                if(client.level!=world||client.getConnection()!=connection||!MinimapRenderer.mapVisible(client))return;
                MinimapRenderer.syncWorld(client);
                MinimapServerOverview.receiveFullWorld(payload.data());
            });
        });
        PayloadTypeRegistry.serverboundPlay().register(MinimapMapPayload.ID, MinimapMapPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MinimapMapPayload.ID, MinimapMapPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(MinimapMapPayload.ID, (payload, context) -> {
            var client=context.client();var world=client.level;var connection=client.getConnection();
            client.execute(() -> {
                if(client.level!=world||client.getConnection()!=connection||!MinimapRenderer.mapVisible(client))return;
                MinimapRenderer.syncWorld(client);
                MinimapServerOverview.receive(payload.data());
            });
        });
        applyEmotecraftDefaults();
        EntityRendererRegistry.register(net.minecraft.world.entity.EntityTypes.HUSK, AlienHuskEntityRenderer::new);

        com.axial.cosmetics.client.CapeObstruction.initialize();

        ArmorCosmeticRegistry.register(247, EquipmentSlot.FEET,
                id("geckolib/models/kroks.geo.json"), id("textures/item/kroks.png"));
        ArmorCosmeticRegistry.register(314, EquipmentSlot.CHEST,
                id("geckolib/models/sackofgoodies.geo.json"), id("textures/item/sackofgoodies.png"));

        ArmorCosmeticRegistry.register(311, EquipmentSlot.FEET,
                id("geckolib/models/cowboyboots.geo.json"), id("textures/item/cowboyboots.png"));

        ArmorCosmeticRegistry.register(281, EquipmentSlot.CHEST,
                id("geckolib/models/broodmother.geo.json"), id("textures/item/broodmother.png"));

        ArmorCosmeticRegistry.register(297, EquipmentSlot.HEAD,
                id("geckolib/models/reindeerantlers.geo.json"), id("textures/item/reindeer_antlers.png"));

        ArmorCosmeticRegistry.register(292, EquipmentSlot.HEAD,
                id("geckolib/models/knightshelmet.geo.json"), id("textures/item/knightshelmet.png"));

        ArmorCosmeticRegistry.register(248, EquipmentSlot.HEAD,
                id("geckolib/models/lampshade.geo.json"), id("textures/item/lampshade.png"));

        ArmorCosmeticRegistry.register(312, EquipmentSlot.HEAD,
                id("geckolib/models/witchhat.geo.json"), id("textures/item/witchhat.png"));

        ArmorCosmeticRegistry.register(293, EquipmentSlot.CHEST,
                id("geckolib/models/diamondnecklace.geo.json"), id("textures/item/diamondnecklace.png"));


        ArmorCosmeticRegistry.register(295, EquipmentSlot.FEET,
                id("geckolib/models/knightsboots.geo.json"), id("textures/item/knightsboots.png"));

        ArmorCosmeticRegistry.registerFullModel(
                294,
                EquipmentSlot.LEGS,
                id("geckolib/models/chainbelt.geo.json"),
                id("textures/item/chainbelt.png")
        );

        ArmorCosmeticRegistry.registerFullModel(
                310,
                EquipmentSlot.LEGS,
                id("geckolib/models/piebelt.geo.json"),
                id("textures/item/piebelt.png")
        );

        ArmorCosmeticRegistry.registerFullModel(
                277,
                EquipmentSlot.LEGS,
                id("geckolib/models/shocktherapy.geo.json"),
                id("textures/item/shocktherapy.png")
        );

        WeatherDetectorModelRegistry.register();
        EnchantGlintConfig.load();
        ThirdPersonNameTagsConfig.load();
        ItemScalerConfig.load();
        com.axial.cosmetics.client.PotionsHudConfig.load();
        com.axial.cosmetics.client.ScoreboardHudConfig.load();
        com.axial.cosmetics.client.BossBarHudConfig.load();
        com.axial.cosmetics.client.BlockOutlinerConfig.load();
        com.axial.cosmetics.client.HitVignetteConfig.load();
        InformationHudExtrasConfig.load();
        CrosshairConfigManager.load();
        ChunkBordersConfig.load();
        MenuMusicConfig.load();
        com.axial.cosmetics.client.ClientPresence.start();
        com.axial.cosmetics.client.FeedbackService.initialize();
        com.axial.cosmetics.client.PollService.initialize();
        com.axial.cosmetics.client.CosmeticAssignments.start();
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> com.axial.cosmetics.client.CosmeticAssignments.stop());
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> com.axial.cosmetics.client.ClientPresence.stop());
        WaypointWorldRenderer.register();
        com.axial.cosmetics.client.HitIndicators.register();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->MinimapRenderer.refreshWorld(client));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client,world)->MinimapRenderer.refreshWorld(client));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{
            com.axial.cosmetics.client.IslandXpPopup.clear();
            MinimapExploration.flush();MinimapRenderer.refreshWorld(client);
        });
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client->MinimapExploration.shutdown());

        reloadKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.axial_cosmetics.reload", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F9, Category.MISC));
        menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.axial_cosmetics.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, Category.MISC));
        modMenuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.axial_cosmetics.modmenu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, Category.MISC));
        createWaypointKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.axial_cosmetics.create_waypoint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, Category.MISC));
        chunkBordersToggleKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.axial_cosmetics.chunk_borders_toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, Category.MISC));
        minimapMapKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.axial_cosmetics.minimap_full_map", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, Category.MISC));

        try {
            LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
                if (entityRenderer instanceof AvatarRenderer playerRenderer) {
                    registrationHelper.register(new CosmeticFeatureRenderer(playerRenderer, COSMETIC_MANAGER));
                    registrationHelper.register(new com.axial.cosmetics.client.AuraFeatureRenderer(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.SwimBandsFeatureRenderer(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.DuckHandsFeatureRenderer(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.BunnyHandsFeatureRenderer(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.WhiteKicksFeatureRenderer(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.whiteSneakers(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.blackSneakers(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.korgie(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.CowboyHatFeatureRenderer(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.CowboyHatFeatureRenderer.glasses3d(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.CowboyHatFeatureRenderer.redSnorkle(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.CowboyHatFeatureRenderer.blueSnorkle(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.CowboyHatFeatureRenderer.santaHat(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.CowboyHatFeatureRenderer.blackHalo(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.santaBoots(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.flippers(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.winterBoots(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.yuletideBoots(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.bunnySlipper(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.RibcageFeatureRenderer(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.RibcageFeatureRenderer.steggy(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.BackpackFeatureRenderer(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.BackpackFeatureRenderer.snowFeathers(playerRenderer));
                    registrationHelper.register(new com.axial.cosmetics.client.ShoulderPetFeatureRenderer(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.ghostlyGhost(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.pookles(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.ufo(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.whiteGhost(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.snowmansGoldenPot(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.greenSlime(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.redSlime(playerRenderer));
                    registrationHelper.register(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.blueSlime(playerRenderer));
                }
            });
        } catch (Throwable t) {
            System.err.println("Axial cosmetic feature renderer disabled: " + t.getMessage());
        }

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            com.axial.cosmetics.client.HitVignette.tick(client);
            com.axial.cosmetics.client.PixelStarsTrail.tick(client);
            com.axial.cosmetics.client.EnchantmentGuide.tick(client);
            com.axial.cosmetics.client.GangDirectoryGuide.tick(client);
            MinimapRenderer.tick(client);
            applyEmotecraftDefaults();
            MenuMusicController.tick(client);
            ChunkBordersConfig.sync(client);
            if (client.player != null) {
                if (client.player.isDeadOrDying() && !minimapPlayerWasDead) {
                    MinimapExploration.markDeath(client);
                }
                minimapPlayerWasDead = client.player.isDeadOrDying();
            } else {
                minimapPlayerWasDead = false;
            }
            MinimapExploration.saveIfDue();
            VerifiedMobAttack.tick(client);
            if (client.player != null && client.gui.screen() == null && CrosshairConfigManager.get().enabled && CrosshairConfigManager.get().dynamicEnabled) {
                if (client.options.keyAttack.consumeClick() || client.options.keyUse.consumeClick()) {
                    CrosshairDynamicState.triggerPulse();
                }
            }
            while (reloadKey.consumeClick()) {
                COSMETIC_MANAGER.reload(client);
                System.out.println("[AxialCosmetics] Reloaded cosmetics.");
            }
            while (menuKey.consumeClick()) {
                if (client.player != null) {
                    openCosmeticMenu(client);
                }
            }
            while (modMenuKey.consumeClick()) {
                if (client.player != null) {
                    openAxialModMenu(client);
                }
            }
            while (createWaypointKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new CreateWaypointScreen());
                }
            }
            while (chunkBordersToggleKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    ChunkBordersConfig.setEnabled(!ChunkBordersConfig.enabled(), client);
                }
            }
            while (minimapMapKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new MinimapFullScreen());
                }
            }
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player != null && !COSMETIC_MANAGER.isInitialized()) {
                COSMETIC_MANAGER.reload(client);
            }
        });
    }

    private static void applyEmotecraftDefaults() {
        ClientConfig config = PlatformTools.getConfig();
        if (config == null) return;
        config.closeWheelType.set(CloseWheel.HOLD);
        config.oldChooseWheel.set(true);
        config.showIconsIfPossible.set(true);
        config.loadBuiltinEmotes.set(false);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static KeyMapping chunkBordersToggleKey() {
        return chunkBordersToggleKey;
    }

    public static KeyMapping createWaypointKey() {
        return createWaypointKey;
    }

    public static KeyMapping minimapMapKey() {
        return minimapMapKey;
    }

    private void openCosmeticMenu(net.minecraft.client.Minecraft client) {
        try {
            Class<?> screenClass = Class.forName("com.axial.cosmetics.client.CosmeticMenuScreen");
            Constructor<?> ctor = screenClass.getConstructor(CosmeticManager.class, net.minecraft.client.Minecraft.class);
            Object screen = ctor.newInstance(COSMETIC_MANAGER, client);

            Method setScreen = null;
            for (Method candidate : net.minecraft.client.Minecraft.class.getMethods()) {
                if (candidate.getName().equals("setScreen") && candidate.getParameterCount() == 1) {
                    setScreen = candidate;
                    break;
                }
            }
            if (setScreen == null) {
                throw new NoSuchMethodException("MinecraftClient.setScreen method not found");
            }
            setScreen.invoke(client, screen);
        } catch (ReflectiveOperationException | RuntimeException e) {
            System.err.println("Unable to open Axial cosmetic menu: " + e.getMessage());
        }
    }

    private void openAxialModMenu(net.minecraft.client.Minecraft client) {
        try {
            Class<?> screenClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen");
            java.lang.reflect.Field currentScreenField = net.minecraft.client.Minecraft.class.getDeclaredField("currentScreen");
            currentScreenField.setAccessible(true);
            Object parentScreen = currentScreenField.get(client);

            Constructor<?> ctor = null;
            for (Constructor<?> candidate : screenClass.getConstructors()) {
                if (candidate.getParameterCount() == 1) {
                    ctor = candidate;
                    break;
                }
            }
            if (ctor == null) {
                throw new NoSuchMethodException("AxialConfigScreen(Screen) constructor not found");
            }

            Object screen = ctor.newInstance(parentScreen);
            Method setScreen = null;
            for (Method candidate : net.minecraft.client.Minecraft.class.getMethods()) {
                if (candidate.getName().equals("setScreen") && candidate.getParameterCount() == 1) {
                    setScreen = candidate;
                    break;
                }
            }
            if (setScreen == null) {
                throw new NoSuchMethodException("MinecraftClient.setScreen method not found");
            }
            setScreen.invoke(client, screen);
        } catch (ReflectiveOperationException | RuntimeException e) {
            System.err.println("Unable to open Axial mod menu: " + e.getMessage());
        }
    }
}
