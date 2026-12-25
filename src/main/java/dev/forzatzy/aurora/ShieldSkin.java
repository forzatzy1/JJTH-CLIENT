package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_600;
import net.minecraft.class_9307;
import net.minecraft.class_9323;
import net.minecraft.class_9334;

public final class ShieldSkin {
   private static final Dragon.Skin surface = new Dragon.Skin("shield_item");
   private static final int SIZE = 1024;
   private static BufferedImage atlas;
   private static int previous = -1;

   static BufferedImage atlas(int var0, BufferedImage var1) {
      boolean var2 = previous != var0 || atlas == null;
      if (atlas == null) {
         atlas = new BufferedImage(1024, 1024, 2);
      }

      int[] var3 = Dragon.data(atlas);
      int[] var4 = Dragon.data(var1);
      if (var2) {
         int var5 = Radiance.HUE[var0];

         for (int var6 = 0; var6 < 384; var6++) {
            for (int var7 = 0; var7 < 672; var7++) {
               int var8 = var7 >= 416 ? (var7 - 416) % 32 : var7 % 16;
               int var9 = var8 != 0 && var8 != 1 && var8 != 15 ? 1776691 : 6706291;
               if (var6 < 2 || var6 == 14 || var7 == 6 || var7 == 214 || var7 == 413 || var7 >= 416 && var8 == 3) {
                  var9 = var5;
               }

               var3[var6 * 1024 + var7] = 0xFF000000 | var9;
            }
         }

         previous = var0;
      }

      for (int var10 = 0; var10 < 352; var10++) {
         int var11 = (16 + var10) * 1024;
         System.arraycopy(var4, var10 * 192, var3, var11 + 16, 192);
         System.arraycopy(var4, var10 * 192, var3, var11 + 224, 192);
      }

      return atlas;
   }

   static class_2960 texture(Dragon var0) {
      int var1 = var0.tick();
      int var2 = 128 * var0.index + var1;
      if (ShieldOwners.surface(var0).last != var2) {
         boolean var3 = previous != var0.index;
         ShieldOwners.surface(var0).push(var2, atlas(var0.index, var0.frame(var1)), var3 ? 672 : 416, var3 ? 384 : 368);
      }

      return ShieldOwners.surface(var0).key;
   }

   public static boolean submit(class_600 var0, class_9323 var1, class_4587 var2, class_11659 var3, int var4, int var5, boolean var6, int var7) {
      if (Aurora.locker == null) {
         return false;
      } else {
         int var8 = ShieldOwners.current();
         if (var8 < 64) {
            return false;
         } else {
            if (var1 != null) {
               if (var1.method_57832(class_9334.field_49620)) {
                  return false;
               }

               Object var9 = var1.method_58694(class_9334.field_49619);
               if (var9 != null && !class_9307.field_49404.equals(var9)) {
                  return false;
               }
            }

            class_1921 var13 = class_12249.method_75982(texture(Dragon.art(var8, true)));
            var2.method_22903();

            try {
               var2.method_22905(1.0F, -1.0F, -1.0F);
               var3.method_73494(var0.method_23775(), var2, var13, var4, var5, null, true, var6, -1, null, var7);
               var3.method_73494(var0.method_23774(), var2, var13, 15728880, var5, null, true, var6, -1, null, var7);
            } finally {
               var2.method_22909();
            }

            return true;
         }
      }
   }
}
