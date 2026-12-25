package dev.jjth.motion;

import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;

public final class Props extends class_3887 {
   static final class_2960 WHITE = Motion.id("textures/solid.png");

   public Props(class_3883 var1) {
      super(var1);
   }

   public void method_4199(class_4587 var1, class_11659 var2, int var3, class_10017 var4, float var5, float var6) {
      Motion.Clip var7 = Bridge.lookup(var4);
      if (var4 instanceof class_10055 var8 && Bridge.present(var7, var8)) {
         float var9 = Bridge.frame(var7, var8, true);
         if (!(var9 < 0.0F) && !(var9 >= var7.frames.length - 1)) {
            Motion.Frame var10 = var7.frames[Math.round(var9)];
            if (var10.colors.length > 0) {
               var2.method_73483(var1, class_12249.method_75994(WHITE), (var1x, var2x) -> drawLayer(var10, var1x, var2x, false));
            }

            for (int var14 : var10.colors) {
               if (var14 >>> 24 != 0) {
                  var2.method_73483(var1, class_12249.method_76000(WHITE), (var1x, var2x) -> drawLayer(var10, var1x, var2x, true));
                  break;
               }
            }
         }
      }
   }

   static void draw(Motion.Frame var0, class_4665 var1, class_4588 var2) {
      drawLayer(var0, var1, var2, false);
      drawLayer(var0, var1, var2, true);
   }

   static void drawLayer(Motion.Frame var0, class_4665 var1, class_4588 var2, boolean var3) {
      float[] var4 = var0.boxes;

      for (int var5 = 0; var5 < var0.colors.length; var5++) {
         int var6 = var0.colors[var5] >>> 24;
         if (var6 != 0 == var3) {
            int var7 = var5 * 12;
            float var8 = -var4[var7];
            float var9 = 24.0F - var4[var7 + 1];
            float var10 = var4[var7 + 2];
            int var11 = var0.colors[var5];

            for (int var12 = 0; var12 < 3; var12++) {
               int var13 = var7 + 3 + var12 * 3;
               int var14 = var7 + 3 + (var12 + 1) % 3 * 3;
               int var15 = var7 + 3 + (var12 + 2) % 3 * 3;
               float var16 = -var4[var14];
               float var17 = -var4[var14 + 1];
               float var18 = var4[var14 + 2];
               float var19 = -var4[var15];
               float var20 = -var4[var15 + 1];
               float var21 = var4[var15 + 2];
               float var22 = var17 * var21 - var18 * var20;
               float var23 = var18 * var19 - var16 * var21;
               float var24 = var16 * var20 - var17 * var19;
               float var25 = (float)Math.sqrt(var22 * var22 + var23 * var23 + var24 * var24);
               if (!(var25 < 1.0E-6F)) {
                  var22 /= var25;
                  var23 /= var25;
                  var24 /= var25;
                  float var26 = -var4[var13];
                  float var27 = -var4[var13 + 1];
                  float var28 = var4[var13 + 2];
                  int var29 = var22 * var26 + var23 * var27 + var24 * var28 < 0.0F ? -1 : 1;

                  for (byte var30 = -1; var30 <= 1; var30 += 2) {
                     int var31 = var30 * var29;
                     float var32 = var8 + var30 * var26;
                     float var33 = var9 + var30 * var27;
                     float var34 = var10 + var30 * var28;

                     for (int var35 = 0; var35 < 4; var35++) {
                        float var36 = var35 != 0 && var35 != 3 ? 1.0F : -1.0F;
                        float var37 = var35 < 2 ? -var31 : var31;
                        var2.method_56824(
                              var1,
                              (var32 + var36 * var16 + var37 * var19) / 16.0F,
                              (var33 + var36 * var17 + var37 * var20) / 16.0F,
                              (var34 + var36 * var18 + var37 * var21) / 16.0F
                           )
                           .method_1336(var11 >> 16 & 0xFF, var11 >> 8 & 0xFF, var11 & 0xFF, var3 ? var6 : 255)
                           .method_22913(0.5F, 0.5F)
                           .method_22922(655360)
                           .method_60803(15728880)
                           .method_60831(var1, var31 * var22, var31 * var23, var31 * var24);
                     }
                  }
               }
            }
         }
      }
   }
}
