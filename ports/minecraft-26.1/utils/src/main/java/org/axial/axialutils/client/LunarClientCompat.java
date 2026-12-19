package org.axial.axialutils.client;

import java.util.Locale;

public final class LunarClientCompat {
   private static volatile Boolean lunarClient;

   private LunarClientCompat() {
   }

   public static boolean isLunarClient() {
      Boolean cached = lunarClient;
      if (cached != null) {
         return cached;
      } else {
         boolean detected = detectLunarClient();
         lunarClient = detected;
         return detected;
      }
   }

   private static boolean detectLunarClient() {
      if (containsLunar(System.getProperty("sun.java.command"))) {
         return true;
      } else if (containsLunar(System.getProperty("minecraft.launcher.brand"))) {
         return true;
      } else if (containsLunar(System.getProperty("launcher.brand"))) {
         return true;
      } else if (containsLunar(System.getProperty("client.brand"))) {
         return true;
      } else if (containsLunar(System.getProperty("lunarclient"))) {
         return true;
      } else if (containsLunar(System.getProperty("lunarclient.launcher"))) {
         return true;
      } else {
         try {
            Class.forName("com.lunarclient.LunarClient", false, LunarClientCompat.class.getClassLoader());
            return true;
         } catch (ClassNotFoundException var1) {
            return false;
         }
      }
   }

   private static boolean containsLunar(String value) {
      return value != null && value.toLowerCase(Locale.ROOT).contains("lunar");
   }
}
