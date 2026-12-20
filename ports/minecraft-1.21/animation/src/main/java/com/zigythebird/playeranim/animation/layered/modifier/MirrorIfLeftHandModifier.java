package com.zigythebird.playeranim.animation.layered.modifier;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.animation.layered.modifier.MirrorModifier;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Arm;
import org.jetbrains.annotations.NotNull;

public class MirrorIfLeftHandModifier extends MirrorModifier {
   @Override
   public PlayerAnimBone get3DTransform(@NotNull PlayerAnimBone bone) {
      return this.getController() instanceof PlayerAnimationController controller
            && controller.getAvatar() == MinecraftClient.getInstance().player
            && MinecraftClient.getInstance().options.getMainArm().getValue() == Arm.LEFT
         ? bone
         : super.get3DTransform(bone);
   }
}
