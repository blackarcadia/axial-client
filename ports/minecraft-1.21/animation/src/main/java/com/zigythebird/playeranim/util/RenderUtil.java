package com.zigythebird.playeranim.util;

import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;

public final class RenderUtil {
   public static void rotateMatrixAroundBone(MatrixStack poseStack, PlayerAnimBone bone) {
      rotateZYX(poseStack.peek(), bone.getRotZ(), bone.getRotY(), bone.getRotX());
   }

   public static void translatePartToCape(ModelPart part, PlayerAnimBone bone, ModelTransform initialPose) {
      part.pivotX = bone.getPosX() + initialPose.pivotX;
      part.pivotY = -(bone.getPosY() + initialPose.pivotY);
      part.pivotZ = bone.getPosZ() + initialPose.pivotZ;
      part.pitch = bone.getRotX();
      part.yaw = bone.getRotY();
      part.roll = bone.getRotZ();
      part.xScale = bone.getScaleX();
      part.yScale = bone.getScaleY();
      part.zScale = bone.getScaleZ();
   }

   public static void translatePartToBone(ModelPart part, PlayerAnimBone bone, ModelTransform initialPose) {
      part.pivotX = bone.getPosX() + initialPose.pivotX;
      part.pivotY = -bone.getPosY() + initialPose.pivotY;
      part.pivotZ = bone.getPosZ() + initialPose.pivotZ;
      part.pitch = bone.getRotX();
      part.yaw = bone.getRotY() + initialPose.yaw;
      part.roll = bone.getRotZ();
      part.xScale = bone.getScaleX();
      part.yScale = bone.getScaleY();
      part.zScale = bone.getScaleZ();
   }

   public static void translateMatrixToBone(MatrixStack poseStack, PlayerAnimBone bone) {
      poseStack.translate(bone.getPosX() / 16.0F, bone.getPosY() / 16.0F, bone.getPosZ() / 16.0F);
      rotateMatrixAroundBone(poseStack, bone);
      poseStack.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
   }

   public static PlayerAnimBone copyVanillaPart(ModelPart part, PlayerAnimBone bone) {
      ModelTransform initialPose = part.getDefaultTransform();
      bone.setPosX(part.pivotX - initialPose.pivotX);
      bone.setPosY(-(part.pivotY - initialPose.pivotY));
      bone.setPosZ(part.pivotZ - initialPose.pivotZ);
      bone.setRotX(part.pitch);
      bone.setRotY(part.yaw);
      bone.setRotZ(part.roll);
      bone.setScaleX(part.xScale);
      bone.setScaleY(part.yScale);
      bone.setScaleZ(part.zScale);
      bone.setBend(0.0F);
      return bone;
   }

   public static void rotateZYX(Entry matrices, float angleZ, float angleY, float angleX) {
      matrices.getPositionMatrix().rotateZYX(angleZ, angleY, angleX);
      matrices.getNormalMatrix().rotateZYX(angleZ, angleY, angleX);
   }
}
