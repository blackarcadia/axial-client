package com.zigythebird.bendable_cuboids.impl;

import org.joml.Vector3f;

public class Plane {
   public final Vector3f normal;
   private final float normDistance;

   public Plane(Vector3f normal, Vector3f position) {
      this.normal = normal;
      this.normal.normalize();
      this.normDistance = -this.normal.dot(position);
   }

   public Plane(Vector3f normal, float normDistance) {
      this.normal = normal;
      this.normDistance = normDistance;
   }

   public Plane scaled(float scalar) {
      return new Plane(new Vector3f(this.normal), this.normDistance * scalar);
   }

   public float distanceTo(Vector3f pos) {
      return this.normal.dot(pos) + this.normDistance;
   }

   public float distanceTo(Plane otherPlane) {
      Vector3f tmp = new Vector3f(this.normal);
      tmp.cross(otherPlane.normal);
      return tmp.dot(tmp) < 0.01 ? this.normDistance + this.normal.dot(otherPlane.normal) * otherPlane.normDistance : 0.0F;
   }
}
