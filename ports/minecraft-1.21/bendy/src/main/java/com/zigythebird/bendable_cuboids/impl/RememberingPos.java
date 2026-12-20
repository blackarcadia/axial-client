package com.zigythebird.bendable_cuboids.impl;

import java.util.Objects;
import org.joml.Vector3f;

public class RememberingPos {
   final Vector3f originPos;
   Vector3f currentPos = null;

   public RememberingPos(Vector3f originPos) {
      this.originPos = originPos;
   }

   public RememberingPos(float x, float y, float z) {
      this(new Vector3f(x, y, z));
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o instanceof RememberingPos that) {
         return !this.originPos.equals(that.originPos) ? false : Objects.equals(this.currentPos, that.currentPos);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = this.originPos.hashCode();
      return 31 * result + (this.currentPos != null ? this.currentPos.hashCode() : 0);
   }

   public Vector3f getOriginalPos() {
      return new Vector3f(this.originPos);
   }

   public Vector3f getPos() {
      return this.currentPos;
   }

   public void setPos(Vector3f vector3f) {
      this.currentPos = vector3f;
   }
}
