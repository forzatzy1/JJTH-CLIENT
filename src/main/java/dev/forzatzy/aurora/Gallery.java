package dev.forzatzy.aurora;

import net.minecraft.class_10055;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4050;
import net.minecraft.class_746;
import net.minecraft.class_9334;
import net.minecraft.class_572.class_573;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Gallery {
   static class_10055 main;
   private static int[] outfit;
   private static final long begin = System.nanoTime();

   static float clock() {
      return (float)(System.nanoTime() - begin) * 1.0E-9F;
   }

   static boolean basePreview(class_10055 var0) {
      return var0 == main;
   }

   static boolean small(class_10055 var0) {
      return Dance.small(var0);
   }

   static int[] baseLook(class_10055 var0) {
      if (preview(var0)) {
         return outfit;
      } else {
         Link.Peer var1 = Link.peer(var0);
         return var1 == null ? Aurora.locker.wearable() : var1.outfit().look();
      }
   }

   public static boolean cover(class_10055 var0) {
      if (Aurora.mine(var0) && !var0.field_53418.method_57826(class_9334.field_54197)) {
         int[] var1 = look(var0);
         return var1[0] >= 0 && (!Locker.custom(var1) || Link.peer(var0) != null || ClothArt.own() != null);
      } else {
         return false;
      }
   }

   static void reset() {
      main = null;
      outfit = null;
   }

   private static class_10055 player(int[] var0, float var1) {
      class_310 var2 = class_310.method_1551();
      class_746 var3 = var2.field_1724;
      if (!(var2.method_1561().method_3953(var3).method_62425(var3, 1.0F) instanceof class_10055 var5)) {
         return null;
      } else {
         var5.field_53520 = var3.method_52814();
         var5.field_53333 = false;
         var5.field_53542 = false;
         var5.field_61820 = 15728880;
         var5.field_61823.clear();
         var5.field_61821 = 0;
         var5.field_53337 = null;
         var5.field_53525 = null;
         var5.field_53446 = 180.0F + var1;
         var5.field_53447 = 0.0F;
         var5.field_53448 = 0.0F;
         var5.field_53330 = var5.field_53330 / var5.field_53453;
         var5.field_53329 = var5.field_53329 / var5.field_53453;
         var5.field_53453 = 1.0F;
         var5.field_53334 = false;
         var5.field_53410 = false;
         var5.field_53411 = false;
         var5.field_53412 = false;
         var5.field_53465 = class_4050.field_18076;
         var5.field_53413 = false;
         var5.field_53403 = 0.0F;
         var5.field_53451 = 0.0F;
         var5.field_53414 = false;
         var5.field_63604 = 0.0F;
         var5.field_55309 = class_1799.field_8037;
         var5.field_53418 = Dragon.chest(var5, var0);
         var5.field_53419 = class_1799.field_8037;
         var5.field_53420 = class_1799.field_8037;
         var5.field_53532 = false;
         var5.field_53526 = null;
         var5.field_53527 = null;
         var5.field_55307.method_65605();
         var5.field_55305.method_65605();
         var5.field_53467.method_65605();
         var5.field_63602 = var5.field_63601 = class_1799.field_8037;
         var5.field_55306 = var5.field_55304 = class_573.field_3409;
         var5.field_53540 = 0;
         var5.field_53539 = 0;
         var5.field_53328 = clock() * 20.0F;
         return var5;
      }
   }

   static void show(class_332 var0, int var1, int var2, int var3, int var4, float var5, boolean var6) {
      if (class_310.method_1551().field_1724 != null) {
         outfit = var6 ? Locker.initial(-1) : Aurora.locker.wearable();
         main = player(outfit, var5);
         if (main != null) {
            float var7 = Effects.fit(Math.min(var3 / 1.72F, var4 / 2.14F));
            Quaternionf var8 = new Quaternionf().rotateX(0.015F);
            var0.method_70856(
               main, var7, new Vector3f(0.0F, 1.0F, 0.0F), new Quaternionf().rotateZ((float) Math.PI).mul(var8), var8, var1, var2, var1 + var3, var2 + var4
            );
         }
      }
   }

   static boolean preview(class_10055 var0) {
      return Dance.preview(var0);
   }

   static int[] look(class_10055 var0) {
      return Dance.look(var0);
   }
}
