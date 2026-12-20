package io.github.kosmx.emotes.arch.screen.utils;

import com.google.gson.internal.UnsafeAllocator;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.ClientWorld.Properties;
import net.minecraft.entity.Entity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.collection.IdList;
import net.minecraft.util.function.LazyIterationConsumer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.EmptyChunk;


import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.entity.EntityLookup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UnsafeClientLevel extends ClientWorld implements EntityLookup<Entity> {
   public static final UnsafeClientLevel INSTANCE;
   private static final Properties CLIENT_LEVEL_DATA;


   private UnsafeClientLevel(
      ClientPlayNetworkHandler connection,
      Properties levelData,
      RegistryKey<World> dimension,
      RegistryEntry<DimensionType> dimensionTypeRegistration,
      int viewDistance,
      int serverSimulationDistance,
      WorldRenderer levelRenderer,
      boolean isDebug,
      long biomeZoomSeed,
      int seaLevel
   ) {
      super(
         connection, levelData, dimension, dimensionTypeRegistration, viewDistance, serverSimulationDistance, () -> net.minecraft.util.profiler.DummyProfiler.INSTANCE, levelRenderer, isDebug, biomeZoomSeed
      );
   }

   public int getLightLevel(LightType lightType, BlockPos blockPos) {
      return 0;
   }

   @NotNull
   public Scoreboard getScoreboard() {
      return new Scoreboard();
   }

   public boolean isOutOfHeightLimit(int y) {
      return true;
   }

   public int getBottomY() {
      return 1;
   }

   public int getHeight() {
      return 1;
   }

   public boolean isRaining() {
      return false;
   }

   @NotNull
   protected EntityLookup<Entity> getEntityLookup() {
      return this;
   }

   @Nullable
   public Entity get(int id) {
      return null;
   }

   @Nullable
   public Entity get(UUID uuid) {
      return null;
   }

   @NotNull
   public Iterable<Entity> iterate() {
      return Collections.emptyList();
   }

   public <U extends Entity> void forEach(TypeFilter<Entity, U> test, LazyIterationConsumer<U> consumer) {
   }

   public void forEachIntersects(Box boundingBox, Consumer<Entity> consumer) {
   }

   public <U extends Entity> void forEachIntersects(TypeFilter<Entity, U> test, Box bounds, LazyIterationConsumer<U> consumer) {
   }

   public Chunk getChunk(int x, int z, ChunkStatus chunkStatus, boolean requireChunk) {
      return new EmptyChunk(this, new ChunkPos(x, z), REGISTRIES.get(net.minecraft.registry.RegistryKeys.BIOME).getEntry(net.minecraft.world.biome.BiomeKeys.PLAINS).orElseThrow());
   }

   @NotNull
   public BlockState getBlockState(BlockPos pos) {
      return Blocks.VOID_AIR.getDefaultState();
   }

   private static final net.minecraft.world.border.WorldBorder PREVIEW_BORDER = new net.minecraft.world.border.WorldBorder();
   @Override public net.minecraft.world.border.WorldBorder getWorldBorder(){return PREVIEW_BORDER;}

   public long getTime() {
      return 0L;
   }

   public long getTimeOfDay() {
      return 0L;
   }

   @NotNull
   public Properties getLevelProperties() {
      return CLIENT_LEVEL_DATA;
   }

   @NotNull
   public List<Entity> getCrammedEntities(Entity entity, Box boundingBox) {
      return Collections.emptyList();
   }

   public boolean isClient() {
      return true;
   }

   static {
      try {
         INSTANCE = (UnsafeClientLevel)UnsafeAllocator.INSTANCE.newInstance(UnsafeClientLevel.class);
         INSTANCE.isClient=true;INSTANCE.random=net.minecraft.util.math.random.Random.create(0L);
      } catch (Exception var1) {
         throw new RuntimeException(var1);
      }

      CLIENT_LEVEL_DATA = new Properties(Difficulty.PEACEFUL, false, true);
      CLIENT_LEVEL_DATA.setSpawnPos(BlockPos.ORIGIN, 0f);
      INSTANCE.properties = CLIENT_LEVEL_DATA;
   }

   private static final net.minecraft.registry.DynamicRegistryManager REGISTRIES=createRegistries();
   private static net.minecraft.registry.DynamicRegistryManager createRegistries() {
      var lookup=net.minecraft.registry.BuiltinRegistries.createWrapperLookup();
      var registries=new java.util.ArrayList<net.minecraft.registry.Registry<?>>();
      lookup.streamAllRegistryKeys().forEach(key -> copyRegistry(lookup,key,registries));
      return new net.minecraft.registry.DynamicRegistryManager.ImmutableImpl(registries);
   }
   @SuppressWarnings({"unchecked","rawtypes"})
   private static void copyRegistry(net.minecraft.registry.RegistryWrapper.WrapperLookup lookup,net.minecraft.registry.RegistryKey key,java.util.List<net.minecraft.registry.Registry<?>> target) {
      var wrapper=lookup.getWrapperOrThrow(key);
      net.minecraft.registry.SimpleRegistry registry=new net.minecraft.registry.SimpleRegistry(key,com.mojang.serialization.Lifecycle.stable());
      wrapper.streamEntries().forEach(value -> {
         net.minecraft.registry.entry.RegistryEntry.Reference entry=(net.minecraft.registry.entry.RegistryEntry.Reference)value;
         net.minecraft.registry.Registry.register(registry,entry.registryKey(),entry.value());
      });
      target.add(registry.freeze());
   }
   @Override public net.minecraft.registry.DynamicRegistryManager getRegistryManager(){return REGISTRIES;}
   @Override public net.minecraft.registry.RegistryKey<World> getRegistryKey(){return World.OVERWORLD;}
   @Override public net.minecraft.registry.entry.RegistryEntry<DimensionType> getDimensionEntry(){return REGISTRIES.get(net.minecraft.registry.RegistryKeys.DIMENSION_TYPE).getEntry(net.minecraft.world.dimension.DimensionTypes.OVERWORLD).orElseThrow();}
   @Override public DimensionType getDimension(){return getDimensionEntry().value();}
   @Override public net.minecraft.entity.damage.DamageSources getDamageSources(){return new net.minecraft.entity.damage.DamageSources(REGISTRIES);}
   @Override public net.minecraft.resource.featuretoggle.FeatureSet getEnabledFeatures(){return net.minecraft.resource.featuretoggle.FeatureFlags.VANILLA_FEATURES;}
}
