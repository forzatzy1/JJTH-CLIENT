package dev.forzatzy.aurora;

import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_591;
import net.minecraft.class_7833;
import net.minecraft.class_4587.class_4665;

public class GearLayer extends class_3887<class_10055, class_591> {
   public GearLayer(class_3883<class_10055, class_591> var1) {
      super(var1);
   }

   public void method_4199(class_4587 var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6) {
      Layers.render(var1, var2, var4, (class_591)this.method_17165());
      if (Gallery.cover(var4)) {
         int[] var7 = Gallery.look(var4);
         class_2960 var8 = Dragon.cloth(var4, var7[0]);
         if (var8 != null) {
            boolean var9 = Gallery.preview(var4);
            float var10 = Math.min(1.0F, var4.field_53451);
            int var11 = Aurora.locker.reduce ? 0 : var7[1];
            double var12 = (var9 ? Gallery.clock() : var4.field_53328 * 0.05) * var7[2] * 0.1;
            double var14 = var11 == 0 ? 0.0 : var7[4] * 0.01;
            double var16 = var7[5] * 0.01;
            var1.method_22903();
            class_591 var10000 = (class_591)this.method_17165();
            Dance.root(var10000, var1, var4);
            Dance.attachCape(var10000.field_3391, var1, var4);
            var1.method_22904(0.0, 0.017, var4.field_53418.method_7960() ? 0.18 : 0.235);
            float var18 = (float)(0.138 + 0.055 * var14 * Math.sin(var12 * 2.15) + 0.45 * var10 + (var4.field_53334 ? 0.14 : 0.0));
            var1.method_22907(class_7833.field_40714.rotation(var18));
            var1.method_22907(class_7833.field_40718.rotation((float)(var14 * 0.047 * Math.sin(var12 * 1.63))));
            int var19 = Aurora.locker.quality;
            int var20 = var11 == 0 ? 1 : (var19 == 0 ? 9 : (var19 == 1 ? 20 : 32));
            int var21 = var11 < 2 ? 2 : (var19 == 0 ? 3 : (var19 == 1 ? 6 : 10));
            var2.method_73483(var1, class_12249.method_75994(var8), (var10x, var11x) -> {
               for (int var12x = 0; var12x < var20; var12x++) {
                  float var13 = (float)var12x / var20;
                  float var14x = (float)(var12x + 1) / var20;

                  for (int var15 = 0; var15 < var21; var15++) {
                     float var16x = (float)var15 / var21;
                     float var17 = (float)(var15 + 1) / var21;
                     vertex(var10x, var11x, var16x, var13, var12, var11, var14, var16, var10);
                     vertex(var10x, var11x, var17, var13, var12, var11, var14, var16, var10);
                     vertex(var10x, var11x, var17, var14x, var12, var11, var14, var16, var10);
                     vertex(var10x, var11x, var16x, var14x, var12, var11, var14, var16, var10);
                  }
               }
            });
            var1.method_22909();
         }
      }
   }

   private static void vertex(class_4665 var0, class_4588 var1, float var2, float var3, double var4, int var6, double var7, double var9, float var11) {
      double var12 = var4 * 3.1 - var3 * 6.22 + var2 * 1.25;
      double var14 = Math.abs(0.5 - var2) * 2.0;
      double var16 = (var2 - 0.5) * 10.42 + var7 * var3 * var3 * 0.84 * Math.sin(var12 * 0.8);
      double var18 = 16.62 * var3 + var7 * var3 * var3 * 0.29 * Math.sin(var12 + var2 * 3.3);
      double var20 = var3 * (0.15 + var7 * (0.83 + 0.83 * Math.sin(var12) + 0.49 * Math.sin(var12 * 1.31 - var2 * 5.55) + 0.54 * var14 * var14 + var11 * 1.42));
      double var22 = var4 * 0.37 % 2.13 - 0.6;
      double var24 = Math.max(0.0, 1.0 - Math.abs(var22 - var3 - 0.46 * (var2 - 0.49)) * 4.65);
      double var26 = var6 == 2
         ? 1.0 - var9 * 0.33 * (1.0 - var24 * var24)
         : (var6 == 3 ? 1.0 - var9 * (0.22 + 0.21 * Math.sin(var4 * 3.1 - 7.0F * var3 + var2 * 3.0F)) : 1.0);
      var26 *= 1.0 - var7 * 0.053 * (1.0 + Math.cos(var12));
      int var28 = (int)Math.min(255.0, 255.0 * var26);
      int var29 = (int)Math.min(255.0, var28 + (var6 == 2 ? 13.0 * var24 : 0.0));
      int var30 = (int)Math.min(255.0, var29 + (var6 == 2 ? 22.0 * var24 : 0.0));
      var1.method_56824(var0, (float)var16 / 16.0F, (float)var18 / 16.0F, (float)var20 / 16.0F)
         .method_1336(var28, var29, var30, 255)
         .method_22913(1.0F - var2, var3)
         .method_22922(class_4608.field_21444)
         .method_60803(15728880)
         .method_60831(var0, 0.0F, 0.0F, 1.0F);
   }
}
