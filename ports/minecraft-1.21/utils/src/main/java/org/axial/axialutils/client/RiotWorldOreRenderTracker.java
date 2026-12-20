package org.axial.axialutils.client;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import com.axial.compat.DrawStyle;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import com.axial.compat.GizmoDrawing;

@Environment(EnvType.CLIENT)
public final class RiotWorldOreRenderTracker {
   private static final int WHITE_OVERLAY_COLOR = -1;
   private static final float WHITE_OVERLAY_WIDTH = 1.0F;
   private static final DrawStyle WHITE_OVERLAY_STYLE = DrawStyle.filledAndStroked(-1, 1.0F, -1);
   private static final double OVERLAY_EXPANSION = 0.01;
   private static final Set<BlockPos> ORE_POSITIONS = new LinkedHashSet<>();
   private static World cachedWorld;

   private RiotWorldOreRenderTracker() {
   }

   public static void syncWorld(World world) {
      if (world != cachedWorld) {
         cachedWorld = world;
         ORE_POSITIONS.clear();
      }
   }

   public static void captureBlock(World world, BlockPos pos, BlockState state) {
      if (world != null && pos != null && state != null && isRiotWorld(world) && isOreBlock(state)) {
         syncWorld(world);
         ORE_POSITIONS.add(pos.toImmutable());
      }
   }

   public static void render(MinecraftClient client) {
      if (client != null && client.world != null && client.player != null && isRiotWorld(client.world)) {
         syncWorld(client.world);

         for (BlockPos pos : ORE_POSITIONS) {
            drawOpaqueWhiteFaces(client.world, pos);
         }
      }
   }

   private static void drawOpaqueWhiteFaces(World world, BlockPos pos) {
      Vec3d min = Vec3d.of(pos).subtract(0.01, 0.01, 0.01);
      Vec3d max = min.add(1.02, 1.02, 1.02);

      for (Direction direction : Direction.values()) {
         if (world.getBlockState(pos.offset(direction)).isAir()) {
            GizmoDrawing.face(min, max, direction, WHITE_OVERLAY_STYLE);
         }
      }
   }

   private static boolean isRiotWorld(World world) {
      String dimensionId = world.getRegistryKey().getValue().toString().toLowerCase(Locale.ROOT);
      if (dimensionId.contains("riotworld")) {
         return true;
      } else {
         MinecraftClient client = MinecraftClient.getInstance();
         ServerInfo serverEntry = client == null ? null : client.getCurrentServerEntry();
         return serverEntry == null ? false : containsRiotWorld(serverEntry.address) || containsRiotWorld(serverEntry.name);
      }
   }

   private static boolean isOreBlock(BlockState state) {
      Identifier id = Registries.BLOCK.getId(state.getBlock());
      String path = id.getPath().toLowerCase(Locale.ROOT);
      return path.contains("_ore") || path.equals("ancient_debris");
   }

   private static boolean containsRiotWorld(String value) {
      return value != null && value.toLowerCase(Locale.ROOT).contains("riotworld");
   }
}
