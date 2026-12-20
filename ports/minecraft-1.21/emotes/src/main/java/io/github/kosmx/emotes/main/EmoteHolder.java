package io.github.kosmx.emotes.main;

import com.mojang.blaze3d.systems.RenderSystem;
import com.zigythebird.playeranim.util.ClientUtil;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.ExtraAnimationData;
import com.zigythebird.playeranimcore.animation.Animation.LoopType;
import com.zigythebird.playeranimcore.loading.UniversalAnimLoader;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.api.proxy.INetworkInstance;
import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.common.tools.MathHelper;
import io.github.kosmx.emotes.common.tools.UUIDMap;
import io.github.kosmx.emotes.main.network.ClientEmotePlay;
import io.github.kosmx.emotes.mc.McUtils;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EmoteHolder implements Supplier<UUID> {
   public final Animation emote;
   public final Text name;
   public final Text description;
   public final Text author;
   public final List<Text> folder;
   public final List<Text> bages;
   @Nullable
   public final Text fileName;
   public AtomicInteger hash = null;
   public static UUIDMap<EmoteHolder> list = new UUIDMap<>();
   @Nullable
   private Identifier iconIdentifier = null;
   @Nullable
   private INetworkInstance fromInstance = null;

   public EmoteHolder(Animation emote) {
      this.emote = emote;
      this.name = emote.data().get("name").map(McUtils::fromJson).orElseThrow();
      this.description = emote.data().get("description").map(McUtils::fromJson).orElse(ScreenTexts.EMPTY);
      this.author = emote.data().get("author").map(McUtils::fromJson).orElse(ScreenTexts.EMPTY);
      this.folder = computeFolderPath((String)emote.data().getRaw("folderpath"));
      this.bages = computeBages((List<String>)emote.data().getRaw("bages"));
      this.fileName = emote.data().get("fileName").map(McUtils::fromJson).orElse(null);
   }

   private static List<Text> computeFolderPath(String folderPath) {
      return StringUtils.isBlank(folderPath)
         ? Collections.emptyList()
         : Arrays.stream(folderPath.split("/")).<Text>map(Text::literal).collect(Collectors.toUnmodifiableList());
   }

   private static List<Text> computeBages(List<String> bages) {
      if (bages != null && !bages.isEmpty()) {
         List<Text> components = new ArrayList<>(bages.size());

         for (String element : bages) {
            try {
               components.add(McUtils.fromJson(element, DynamicRegistryManager.EMPTY));
            } catch (Throwable var5) {
               CommonData.LOGGER.warn("Failed to serialize bage!", var5);
            }
         }

         return Collections.unmodifiableList(components);
      } else {
         return Collections.emptyList();
      }
   }

   public static void clearEmotes() {
      clearEmotes(null);
   }

   public static void clearEmotes(INetworkInstance networkInstance) {
      list.removeIf(emoteHolder -> {
         if (emoteHolder.fromInstance != networkInstance) {
            return false;
         } else {
            emoteHolder.closeIcon();
            return true;
         }
      });
   }

   @Nullable
   public Identifier getIconIdentifier() {
      ByteBuffer var2 = this.emote.data().getBinary("iconData");
      if (var2 instanceof ByteBuffer && this.iconIdentifier == null) {
         this.registerIcon(var2);
      }

      return this.iconIdentifier;
   }

   private void registerIcon(ByteBuffer buffer) {
      RenderSystem.assertOnRenderThread();

      try (InputStream stream = new ByteArrayInputStream(MathHelper.safeGetBytesFromBuffer(buffer))) {
         this.iconIdentifier = McUtils.newIdentifier("icon" + this.hashCode());
         MinecraftClient.getInstance()
            .getTextureManager()
            .registerTexture(this.iconIdentifier, new NativeImageBackedTexture(NativeImage.read(stream)));
      } catch (Throwable var7) {
         CommonData.LOGGER.warn("Can't open emote {} icon!", this.emote, var7);
      }
   }

   private void closeIcon() {
      if (this.iconIdentifier != null) {
         if (RenderSystem.isOnRenderThread()) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(this.iconIdentifier);
         } else {
            Identifier iconIdentifier = this.iconIdentifier;
            MinecraftClient.getInstance().submitAndJoin(() -> MinecraftClient.getInstance().getTextureManager().destroyTexture(iconIdentifier));
         }

         this.iconIdentifier = null;
      }
   }

   public Animation getEmote() {
      return this.emote;
   }

   public static EmoteHolder getEmoteFromUuid(UUID uuid) {
      return list.get(uuid);
   }

   public static EmoteHolder findIfPresent(Animation animation) {
      if (animation == null) {
         return null;
      } else {
         EmoteHolder fast = getEmoteFromUuid(animation.uuid());
         if (fast != null && fast.emote != null && fast.emote.equals(animation)) {
            return fast;
         } else {
            for (EmoteHolder holder : list) {
               if (holder.emote != null && holder.emote.equals(animation)) {
                  return holder;
               }
            }

            return null;
         }
      }
   }

   public static void addEmoteToList(Iterable<Animation> emotes, @Nullable INetworkInstance fromInstance) {
      for (Animation emote : emotes) {
         addEmoteToList(emote, fromInstance);
      }
   }

   public static EmoteHolder addEmoteToList(Animation emote, @Nullable INetworkInstance fromInstance) {
      EmoteHolder old = findIfPresent(emote);
      if (old != null) {
         return old;
      } else {
         EmoteHolder newEmote = new EmoteHolder(emote);
         newEmote.fromInstance = fromInstance;
         list.add(newEmote);
         return newEmote;
      }
   }

   public static boolean playEmote(AbstractClientPlayerEntity player, Animation emote) {
      return canPlayEmote(player) && ClientEmotePlay.clientStartLocalEmote(emote);
   }

   private static boolean canPlayEmote(AbstractClientPlayerEntity entity) {
      return !canRunEmote(entity) ? false : ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)entity).isMainAvatar();
   }

   public static boolean canRunEmote(AbstractClientPlayerEntity player) {
      return !(
         new Vec3d(player.getX(), player.getY(), player.getZ())
               .distanceTo(
                  new Vec3d(
                     player.prevX,
                     net.minecraft.util.math.MathHelper.lerp(PlatformTools.getConfig().yRatio.get().floatValue(), player.prevY, player.getY()),
                     player.prevZ
                  )
               )
            > PlatformTools.getConfig().stopThreshold.get().floatValue()
      );
   }

   public boolean playEmote() {
      return playEmote(ClientUtil.getClientPlayer(), this.emote);
   }

   @Override
   public int hashCode() {
      if (this.hash == null) {
         this.hash = new AtomicInteger(this.emote.hashCode());
      }

      return this.hash.get();
   }

   public UUID getUuid() {
      return this.emote.uuid();
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof EmoteHolder other && this.emote.equals(other.emote);
   }

   public UUID get() {
      return this.emote.get();
   }

   public static void handleKeyPress(Key key) {
      if (canRunEmote(ClientUtil.getClientPlayer())) {
         UUID uuid = PlatformTools.getConfig().emoteKeyMap.getL(key);
         if (uuid != null) {
            EmoteHolder emoteHolder = list.get(uuid);
            if (emoteHolder != null) {
               emoteHolder.playEmote();
            }
         }
      }
   }

   public static EmoteHolder getNonNull(@NotNull UUID emote) {
      EmoteHolder emoteHolder = list.get(emote);
      return (EmoteHolder)(emoteHolder == null ? new EmoteHolder.Empty(emote) : emoteHolder);
   }

   public static class Empty extends EmoteHolder {
      public Empty(UUID uuid) {
         super(
            new Animation(
               new ExtraAnimationData("name", "{\"color\":\"red\",\"text\":\"INVALID\"}"),
               0.0F,
               LoopType.PLAY_ONCE,
               Collections.emptyMap(),
               UniversalAnimLoader.NO_KEYFRAMES,
               new HashMap(),
               new HashMap()
            )
         );
         this.emote.data().put("uuid", uuid);
      }
   }
}
