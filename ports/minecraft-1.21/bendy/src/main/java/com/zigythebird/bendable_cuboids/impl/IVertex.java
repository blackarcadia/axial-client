package com.zigythebird.bendable_cuboids.impl;

import org.joml.Vector3f;

public interface IVertex {
   Vector3f getPos();

   float getU();

   float getV();

   IVertex remap(float var1, float var2);
}
