package dev.forzatzy.aurora;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class Seasons {
   static final int ANGKOR = 20;
   static final int WINTER = 21;
   static boolean winter = load();

   static boolean load() {
      try {
         Path var0 = Coins.dir().resolve("menu-theme.txt");
         return Files.isRegularFile(var0) && Files.size(var0) < 64L && Files.readString(var0).strip().equalsIgnoreCase("winter");
      } catch (RuntimeException | LinkageError | IOException var1) {
         return false;
      }
   }

   static Garden.Rect bar(int var0, int var1) {
      return ThemeMenu.bar(var0, var1);
   }

   static int hit(TitleEmotes var0, double var1, double var3, int var5, int var6) {
      return ThemeMenu.hit(var0, var1, var3, var5, var6);
   }

   static boolean act(TitleEmotes var0, int var1) {
      return ThemeMenu.act(var0, var1);
   }

   static void scenery(Garden var0) {
      if (!ThemeMenu.moon(var0)) {
         if (winter) {
            var0.scenery();
         } else {
            var0.out.quad(6, 0, 0, 1672, 941, 0.0, 0.0, var0.w, 0.0, 0.0, var0.h, -1);
            double var1 = var0.unit;
            double var3 = var0.theta;

            for (int var5 = 0; var5 < 56; var5++) {
               double var6 = (Math.PI * 2) * Garden.fract(var5 * 0.69113);
               double var8 = Garden.fract(0.3584 + var5 * 0.618034);
               double var10 = Garden.fract(0.381 + var5 * 0.7349);
               double var12 = (0.455 + 0.31 * var8 + 0.007 * Math.sin(var6 + var3)) * var0.w;
               double var14 = (0.536 + 0.205 * var10 + 0.0016 * Math.sin(var6 + 3.0 * var3)) * var0.h;
               double var16 = Math.pow(Math.max(0.0, Math.cos(var6 + (2 + var5 % 4) * var3)), 4.0);
               if (!(var16 < 0.02)) {
                  double var18 = var1 * (9.0 + 22.0 * Garden.fract(0.356 * var5));
                  var0.rect(0, 700, 96, 96, var12 - var18, var14 - 2.0 * var1, var18 * 2.0, 4.0 * var1, Garden.alpha(16768888, var16 * 0.82));
                  var0.fill(var12 - var18 * 0.36, var14 - 0.44 * var1, var18 * 0.72, 0.88 * var1, Garden.alpha(16774320, var16 * 0.9));
                  if (var5 % 4 == 0) {
                     double var20 = var1 * (4.0 + 11.0 * var16);
                     var0.rect(220, 701, 19, 19, var12 - var20 / 2.0, var14 - var20 / 2.0, var20, var20, Garden.alpha(16775357, var16));
                  }
               }
            }

            for (int var22 = 0; var22 < 38; var22++) {
               double var23 = Garden.fract(var22 * 0.618033989);
               double var24 = Garden.fract(var22 * 0.372713 + 0.23);
               double var25 = (Math.PI * 2) * Garden.fract(var22 * 0.28916);
               double var26 = (0.03 + 0.94 * var23) * var0.w + var1 * (18.0 * Math.sin(var3 + var25) + 10.0 * Math.sin(var3 * 3.0 + var25));
               double var27 = (0.2 + 0.526 * var24) * var0.h + var1 * (23.0 * Math.cos(var3 + var25) + 6.0 * Math.sin(4.0 * var3 + var25));
               double var28 = 0.5 + 0.5 * Math.cos((2 + var22 % 3) * var3 + var25);
               double var29 = var1 * (1.7 + 1.7 * Garden.fract(var22 * 0.28601));
               var0.glow(var26, var27, var29 * 6.0, Garden.alpha(16763971, 0.52 * var28));
               var0.rect(49, 0, 12, 12, var26 - var29 / 2.0, var27 - var29 / 2.0, var29, var29, Garden.alpha(16772509, 0.92 * var28));
            }
         }
      }
   }

   static void snow(Garden var0, int var1, int var2) {
      if (winter) {
         var0.snow(var1, var2);
      }
   }

   static void powder(Garden var0, double var1, double var3, double var5, double var7, double var9, double var11) {
      if (winter) {
         var0.powder(var1, var3, var5, var7, var9, var11);
      }
   }

   static void shadow(Garden var0, int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11, int var13) {
      if (!winter && var2 == 798) {
         int var14 = var13 & 16777215;
         if (var14 == 16777215 || var14 == 4219553) {
            return;
         }

         var13 = var13 & 0xFF000000 | 3875083;
      }

      var0.rect(var1, var2, var3, var4, var5, var7, var9, var11, var13);
   }

   static void menu(Garden var0, int var1, double[] var2, boolean var3, int var4, boolean var5) {
      ThemeMenu.menu(var0, var1, var2, var3, var4, var5);
   }
}
