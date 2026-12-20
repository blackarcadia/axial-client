package com.zigythebird.playeranim.animation;

import com.zigythebird.playeranim.PlayerAnimLibMod;
import com.zigythebird.playeranimcore.PlayerAnimLib;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.loading.UniversalAnimLoader;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;

import net.minecraft.resource.ResourceReloader.Synchronizer;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerAnimResources implements net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener {
   public static final Identifier KEY = PlayerAnimLibMod.id("animation");
   private static final Map<Identifier, Animation> ANIMATIONS = new Object2ObjectOpenHashMap();

   @Nullable
   public static Animation getAnimation(Identifier id) {
      return ANIMATIONS.get(id);
   }

   @NotNull
   public static Optional<Animation> getAnimationOptional(@NotNull Identifier identifier) {
      return Optional.ofNullable(getAnimation(identifier));
   }

   public static Map<Identifier, Animation> getAnimations() {
      return Collections.unmodifiableMap(ANIMATIONS);
   }

   @NotNull
   public static Map<String, Animation> getModAnimations(@NotNull String modid) {
      HashMap<String, Animation> map = new HashMap<>();

      for (Entry<Identifier, Animation> entry : ANIMATIONS.entrySet()) {
         if (entry.getKey().getNamespace().equals(modid)) {
            map.put(entry.getKey().getPath(), entry.getValue());
         }
      }

      return map;
   }

   public static boolean hasAnimation(Identifier id) {
      return ANIMATIONS.containsKey(id);
   }

   public void reload(ResourceManager manager) {
      ANIMATIONS.clear();

      for (Entry<Identifier, Resource> resource : manager.findResources("player_animations", resourceLocation -> resourceLocation.getPath().endsWith(".json"))
         .entrySet()) {
         String namespace = resource.getKey().getNamespace();

         try (InputStream is = resource.getValue().getInputStream()) {
            for (Entry<String, Animation> entry : UniversalAnimLoader.loadAnimations(is).entrySet()) {
               ANIMATIONS.put(Identifier.of(namespace, entry.getKey()), entry.getValue());
            }
         } catch (Exception var10) {
            PlayerAnimLib.LOGGER.error("Player Animation Library failed to load animation {} because:", resource.getKey(), var10);
         }
      }
   }

   @Override public Identifier getFabricId() { return KEY; }
}
