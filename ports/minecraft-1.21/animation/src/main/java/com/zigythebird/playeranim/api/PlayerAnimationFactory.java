package com.zigythebird.playeranim.api;

import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface PlayerAnimationFactory {
   PlayerAnimationFactory.FactoryHolder ANIMATION_DATA_FACTORY = new PlayerAnimationFactory.FactoryHolder();

   @Nullable
   IAnimation invoke(@NotNull AbstractClientPlayerEntity var1);

   public static class FactoryHolder {
      private static final List<Function<AbstractClientPlayerEntity, PlayerAnimationFactory.FactoryHolder.DataHolder>> factories = new ArrayList<>();

      private FactoryHolder() {
      }

      public void registerFactory(@Nullable Identifier id, int priority, @NotNull PlayerAnimationFactory factory) {
         factories.add(
            player -> Optional.ofNullable(factory.invoke(player))
               .map(animation -> new PlayerAnimationFactory.FactoryHolder.DataHolder(id, priority, animation))
               .orElse(null)
         );
      }

      @Internal
      public void prepareAnimations(AbstractClientPlayerEntity player, AvatarAnimManager playerStack, Map<Identifier, IAnimation> animationMap) {
         for (Function<AbstractClientPlayerEntity, PlayerAnimationFactory.FactoryHolder.DataHolder> factory : factories) {
            PlayerAnimationFactory.FactoryHolder.DataHolder dataHolder = factory.apply(player);
            if (dataHolder != null) {
               playerStack.addAnimLayer(dataHolder.priority(), dataHolder.animation());
               if (dataHolder.id() != null) {
                  animationMap.put(dataHolder.id(), dataHolder.animation());
               }
            }
         }
      }

      @Internal
      private record DataHolder(@Nullable Identifier id, int priority, @NotNull IAnimation animation) {
      }
   }
}
