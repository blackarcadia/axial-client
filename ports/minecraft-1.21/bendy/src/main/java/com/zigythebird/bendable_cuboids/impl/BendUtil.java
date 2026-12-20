package com.zigythebird.bendable_cuboids.impl;

import com.zigythebird.bendable_cuboids.api.BendableCube;
import java.util.function.Function;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class BendUtil {
   private static final Vector3f Z_AXIS = new Vector3f(0.0F, 0.0F, 1.0F);

   public static Function<Vector3f, Vector3f> getBend(BendableCube cuboid) {
      return getBend(cuboid, cuboid.getBend());
   }

   public static Function<Vector3f, Vector3f> getBend(BendableCube cuboid, float bendValue) {
      return getBend(
         cuboid.getBendX(),
         cuboid.getBendY(),
         cuboid.getBendZ(),
         cuboid.getBasePlane(),
         cuboid.getOtherPlane(),
         cuboid.isBendInverted(),
         false,
         cuboid.bendHeight(),
         cuboid.getExtentZ(),
         bendValue
      );
   }

   public static Function<Vector3f, Vector3f> getBend(
      float bendX,
      float bendY,
      float bendZ,
      Plane basePlane,
      Plane otherPlane,
      boolean isBendInverted,
      boolean mirrorBend,
      float bendHeight,
      float extentZ,
      float bendValue
   ) {
      if (bendValue == 0.0F) {
         return Function.identity();
      } else {
         if (mirrorBend) {
            bendValue *= -1.0F;
         }

         float finalBend = bendValue;
         Matrix4f transformMatrix = applyBendToMatrix(new Matrix4f(), bendX, bendY, bendZ, bendValue);
         float halfSize = bendHeight / 2.0F;
         return pos -> {
            float distFromBase = Math.abs(basePlane.distanceTo(pos));
            float distFromOther = Math.abs(otherPlane.distanceTo(pos));
            float s = (float)Math.tan(finalBend / 2.0F) * (pos.z * 2.0F / extentZ);
            if (mirrorBend || !isBendInverted) {
               float temp = distFromBase;
               distFromBase = distFromOther;
               distFromOther = temp;
            }

            float v = halfSize - ((isBendInverted ? !(s < 0.0F) : !(s >= 0.0F)) ? Math.abs(s) : Math.min(Math.abs(s) / 2.0F, 1.0F));
            boolean isAboveNinetyDegrees = Math.abs(clampToRadian(finalBend)) > 1.5708;
            if (distFromBase < distFromOther) {
               if (!isAboveNinetyDegrees && distFromBase + distFromOther <= bendHeight && distFromBase > v) {
                  pos.y = bendY + s;
               }

               Vector4f reposVector = new Vector4f(pos, 1.0F);
               reposVector.mul(transformMatrix);
               pos = new Vector3f(reposVector.x, reposVector.y, reposVector.z);
            } else if (!isAboveNinetyDegrees && distFromBase + distFromOther <= bendHeight && distFromOther > v) {
               pos.y = bendY - s;
            }

            return pos;
         };
      }
   }

   public static Function<Vector3f, Vector3f> getBendLegacy(BendableCube cuboid, float bendValue) {
      return getBendLegacy(
         cuboid.getBendDirection(),
         cuboid.getBendX(),
         cuboid.getBendY(),
         cuboid.getBendZ(),
         cuboid.getBasePlane(),
         cuboid.getOtherPlane(),
         cuboid.isBendInverted(),
         false,
         cuboid.bendHeight(),
         bendValue
      );
   }

   public static Function<Vector3f, Vector3f> getBendLegacy(
      Direction bendDirection,
      float bendX,
      float bendY,
      float bendZ,
      Plane basePlane,
      Plane otherPlane,
      boolean isBendInverted,
      boolean mirrorBend,
      float bendHeight,
      float bendValue
   ) {
      if (mirrorBend) {
         bendValue *= -1.0F;
      }

      float finalBend = bendValue;
      Matrix4f transformMatrix = applyBendToMatrix(new Matrix4f(), bendX, bendY, bendZ, bendValue);
      Vector3f directionUnit = bendDirection.getUnitVector();
      directionUnit.cross(Z_AXIS);
      Plane bendPlane = new Plane(directionUnit, new Vector3f(bendX, bendY, bendZ));
      float halfSize = bendHeight / 2.0F;
      return pos -> {
         float distFromBend = isBendInverted ? -bendPlane.distanceTo(pos) : bendPlane.distanceTo(pos);
         float distFromBase = basePlane.distanceTo(pos);
         float distFromOther = otherPlane.distanceTo(pos);
         Vector3f x = bendDirection.getUnitVector();
         if (mirrorBend) {
            float temp = distFromBase;
            distFromBase = distFromOther;
            distFromOther = temp;
            distFromBend *= -1.0F;
         }

         double s = Math.tan(finalBend / 2.0F) * distFromBend;
         boolean isInBendArea = Math.abs(distFromBase) + Math.abs(distFromOther) <= Math.abs(bendHeight);
         if (Math.abs(distFromBase) < Math.abs(distFromOther)) {
            if (isInBendArea) {
               x.mul((float)(-distFromBase / halfSize * s));
               pos.add(x);
            }

            Vector4f reposVector = new Vector4f(pos, 1.0F);
            reposVector.mul(transformMatrix);
            pos = new Vector3f(reposVector.x, reposVector.y, reposVector.z);
         } else if (isInBendArea) {
            x.mul((float)(-distFromOther / halfSize * s));
            pos.add(x);
         }

         return pos;
      };
   }

   public static Matrix4f applyBendToMatrix(Matrix4f transformMatrix, float bendX, float bendY, float bendZ, float bendValue) {
      transformMatrix.translate(bendX, bendY, bendZ);
      transformMatrix.rotateX(bendValue);
      transformMatrix.translate(-bendX, -bendY, -bendZ);
      return transformMatrix;
   }

   public static MatrixStack applyBendToMatrix(MatrixStack transformMatrix, float bendX, float bendY, float bendZ, float bendValue) {
      transformMatrix.translate(bendX, bendY, bendZ);
      transformMatrix.multiply(RotationAxis.POSITIVE_X.rotation(bendValue));
      transformMatrix.translate(-bendX, -bendY, -bendZ);
      return transformMatrix;
   }

   public static float clampToRadian(float f) {
      double a = Math.PI * 2;
      double b = (f + Math.PI) % (Math.PI * 2);
      if (b < 0.0) {
         b += Math.PI * 2;
      }

      return (float)(b - Math.PI);
   }
}
