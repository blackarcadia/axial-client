package com.zigythebird.playeranim.accessors;

import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.ModelPart;
import org.jetbrains.annotations.Nullable;

public interface IBoneUpdater {
   default void pal$updatePart(AvatarAnimManager emote, ModelPart part, PlayerAnimBone bone) {
   }

   default void pal$resetAll(@Nullable AvatarAnimManager emote) {
   }
}
