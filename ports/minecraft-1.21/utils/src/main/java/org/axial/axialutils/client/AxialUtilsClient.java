package org.axial.axialutils.client;

import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AfterEntities;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import com.axial.compat.DrawStyle;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.border.WorldBorder;
import com.axial.compat.GizmoDrawing;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticFeatureRenderer;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticItem;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRenderMode;
import org.axial.axialutils.client.cosmetics.ArmorSegment;

@Environment(EnvType.CLIENT)
public class AxialUtilsClient implements ClientModInitializer {
   private static final String MOD_ID = "axialutils";
   private static final Identifier LOCKED_PACK_ID = Identifier.of("axialutils", "nexo_required");

   public void onInitializeClient() {
      Registry.register(Registries.ITEM, ArmorCosmeticItem.ID, ArmorCosmeticItem.INSTANCE);
      ArmorCosmeticItem.registerSyncedAnimatable();
      CardNoteBlockTracker.registerModel();
      AxialModVerification.register();
      registerArmorCosmetics();
      LivingEntityFeatureRendererRegistrationCallback.EVENT.register(ArmorCosmeticFeatureRenderer::register);
      registerLockedResourcePack();
      AxialConfigManager.load();
      AxialKeybinds.register();
      HudRenderCallback.EVENT.register(AxialHudRenderer::render);
      HudRenderCallback.EVENT.register(SatchelHudRenderer::render);
      HudRenderCallback.EVENT.register(CpsHudRenderer::render);
      HudRenderCallback.EVENT.register(ArmorHudRenderer::render);
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         AxialKeybinds.tick(client);
         AxialVisualEffects.tick(client);
         CpsTracker.tick(client);
         MiningHudDataTracker.tick(client);
         WarpWaypointManager.tick(client);
         AxialModVerification.tick(client);
      });
      WorldRenderEvents.START.register(context -> RiotWorldOreRenderTracker.syncWorld(MinecraftClient.getInstance().world));
      WorldRenderEvents.AFTER_ENTITIES.register(context -> GizmoDrawing.withContext(context, () -> {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client.world != null && client.player != null) {
            if (Boolean.TRUE.equals(AxialConfigManager.get().showFissureHighlights)) {
               for (BlockPos pos : FissureHighlightTracker.highlightedPositions(client)) drawExposedFaces(client, pos);
            }
            RiotWorldOreRenderTracker.render(client);
            WaypointOverlayRenderer.render(context);
            WorldBorderOverlayRenderer.render(client);
         }
      }));
      HudRenderCallback.EVENT.register(WaypointOverlayRenderer::renderLabels);
   }

   private static void registerArmorCosmetics() {
      ArmorCosmeticRegistry.register(
         203,
         EquipmentSlot.CHEST,
         Identifier.of("axialutils", "geckolib/models/cursed_wings.geo.json"),
         Identifier.of("axialutils", "textures/entity/cursed_wings.png")
      );
      ArmorCosmeticRegistry.register(
         206,
         EquipmentSlot.CHEST,
         Identifier.of("axialutils", "geckolib/models/dayout_pack.geo.json"),
         Identifier.of("axialutils", "textures/entity/dayout_pack.png")
      );
      ArmorCosmeticRegistry.registerFullModel(
         225,
         EquipmentSlot.CHEST,
         Identifier.of("axialutils", "geckolib/models/luaulieworn.geo.json"),
         Identifier.of("axialutils", "textures/entity/luaulieworn.png")
      );
      ArmorCosmeticRegistry.register(
         209,
         EquipmentSlot.CHEST,
         Identifier.of("axialutils", "geckolib/models/kryochestplate.geo.json"),
         Identifier.of("axialutils", "textures/entity/kryochestplate.png"),
         Identifier.of("axialutils", "geckolib/animations/blank.animation.json"),
         ArmorCosmeticRenderMode.ARMOR_SEGMENTS,
         List.of(ArmorSegment.CHEST)
      );
      ArmorCosmeticRegistry.register(
         222,
         EquipmentSlot.CHEST,
         Identifier.of("axialutils", "geckolib/models/surfboardworn.geo.json"),
         Identifier.of("axialutils", "textures/entity/surfboardworn.png")
      );
      ArmorCosmeticRegistry.register(
         208,
         EquipmentSlot.LEGS,
         Identifier.of("axialutils", "geckolib/models/utilitybelt.geo.json"),
         Identifier.of("axialutils", "textures/entity/utilitybelt.png"),
         Identifier.of("axialutils", "geckolib/animations/blank.animation.json"),
         ArmorCosmeticRenderMode.ARMOR_SEGMENTS,
         List.of(ArmorSegment.CHEST)
      );
      ArmorCosmeticRegistry.register(
         207,
         EquipmentSlot.FEET,
         Identifier.of("axialutils", "geckolib/models/kryoboots.geo.json"),
         Identifier.of("axialutils", "textures/entity/kryoboots_worn.png")
      );
      ArmorCosmeticRegistry.register(
         210,
         EquipmentSlot.HEAD,
         Identifier.of("axialutils", "geckolib/models/kryohelmet.geo.json"),
         Identifier.of("axialutils", "textures/entity/kryohelmet.png")
      );
      ArmorCosmeticRegistry.register(
         220,
         EquipmentSlot.HEAD,
         Identifier.of("axialutils", "geckolib/models/tikimaskworn.geo.json"),
         Identifier.of("axialutils", "textures/entity/tikimaskworn.png")
      );
      ArmorCosmeticRegistry.register(
         221,
         EquipmentSlot.LEGS,
         Identifier.of("axialutils", "geckolib/models/hulaskirtworn.geo.json"),
         Identifier.of("axialutils", "textures/entity/hulaskirtworn.png"),
         Identifier.of("axialutils", "geckolib/animations/blank.animation.json"),
         ArmorCosmeticRenderMode.ARMOR_SEGMENTS,
         List.of(ArmorSegment.CHEST)
      );
      ArmorCosmeticRegistry.registerFullModel(
         212,
         EquipmentSlot.LEGS,
         Identifier.of("axialutils", "geckolib/models/flamingofloaty.geo.json"),
         Identifier.of("axialutils", "textures/entity/flamingofloaty.png"),
         Identifier.of("axialutils", "geckolib/animations/blank.animation.json")
      );
   }

   private static void registerLockedResourcePack() {
      FabricLoader.getInstance()
         .getModContainer("axialutils")
         .ifPresent(
            container -> ResourceManagerHelper.registerBuiltinResourcePack(
               LOCKED_PACK_ID, container, AxialUiTheme.uiText("AXIALUTILS REQUIRED PACK"), ResourcePackActivationType.ALWAYS_ENABLED
            )
         );
   }

   public static boolean shouldUseAxialBorderHighlight(MinecraftClient client) {
      return isAxialServer(client);
   }

   public static boolean isAxialServer(MinecraftClient client) {
      if (client != null && !client.isIntegratedServerRunning()) {
         ServerInfo serverEntry = client.getCurrentServerEntry();
         return serverEntry == null
            ? false
            : containsAxial(serverEntry.address) || containsAxial(serverEntry.name) || containsPrison(serverEntry.address) || containsPrison(serverEntry.name);
      } else {
         return false;
      }
   }

   public static boolean shouldRenderInsideAxialBorder(MinecraftClient client, Box box) {
      if (shouldUseAxialBorderHighlight(client) && client.world != null && box != null) {
         WorldBorder border = client.world.getWorldBorder();
         return box.maxX > border.getBoundWest() && box.minX < border.getBoundEast() && box.maxZ > border.getBoundNorth() && box.minZ < border.getBoundSouth();
      } else {
         return true;
      }
   }

   private static void drawExposedFaces(MinecraftClient client, BlockPos pos) {
      if (client.world != null) {
         Vec3d min = Vec3d.of(pos);
         Vec3d max = min.add(1.0, 1.0, 1.0);
         int fissureColor = AxialConfigManager.get().fissureHighlightColor;
         int fissureFillColor = fissureColor & 16777215 | -2013265920;
         int fissureOutlineColor = fissureColor & 16777215 | 0xFF000000;
         DrawStyle fissureFaceStyle = DrawStyle.filledAndStroked(fissureOutlineColor, 1.5F, fissureFillColor);

         for (Direction direction : Direction.values()) {
            if (client.world.getBlockState(pos.offset(direction)).isAir()) {
               GizmoDrawing.face(min, max, direction, fissureFaceStyle);
            }
         }
      }
   }

   private static boolean containsAxial(String value) {
      return value != null && value.toLowerCase().contains("axial");
   }

   static boolean containsPrison(String value) {
      if (value == null) {
         return false;
      } else {
         String lower = value.toLowerCase();
         return lower.contains("prison");
      }
   }
}
