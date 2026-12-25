package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_9334;
import net.minecraft.class_4587.class_4665;

final class Back {
   static final int[] colors = new int[]{2382791, 11936838, 9511223, 7487935, 293780, 7485370, 11683369};
   static final Model[] cache = new Model[12];
   static final BufferedImage white = new BufferedImage(4, 4, 2);
   static final Dragon.Skin material = new Dragon.Skin("back_metal");

   static Model art(int var0) {
      int var1 = var0 - 11;
      if (cache[var1] == null) {
         cache[var1] = new Model(var1);
      }

      return cache[var1];
   }

   static void render(class_4587 var0, class_11659 var1, class_10055 var2, int var3, double var4) {
      if (!Retired.invalidModel(var3)) {
         boolean var6 = var2.field_53418 != null && var2.field_53418.method_57826(class_9334.field_54197);
         boolean var7 = var2.field_53418 != null && !var2.field_53418.method_7960();
         boolean var8 = !var6 && var2.field_53418 != null && false;
         Model.Pose var9 = Model.Pose.fit(var7, var6, var8, var2.field_53451, var2.field_53334);
         Model var10 = art(var3);
         double var11 = Aurora.locker.reduce ? -1.0 : var4;
         var1.method_73483(var0, class_12249.method_75994(material.push(0, white)), (var4x, var5) -> var10.draw(new Back.Sink(var4x, var5), var9, var11));
      }
   }

   static {
      Arrays.fill(Dragon.data(white), -1);
   }

   static final class Sink implements Model.Output {
      final class_4588 b;
      final class_4665 entry;

      Sink(class_4665 var1, class_4588 var2) {
         this.b = var2;
         this.entry = var1;
      }

      void vertex(float var1, float var2, float var3, int var4, float var5, float var6, float var7) {
         this.b
            .method_56824(this.entry, -var1 / 16.0F, var2 / 16.0F, var3 / 16.0F)
            .method_1336(var4 >>> 16, var4 >> 8 & 0xFF, var4 & 0xFF, 255)
            .method_22913(0.5F, 0.5F)
            .method_22922(655360)
            .method_60803(15728880)
            .method_60831(this.entry, -var5, var6, var7);
      }

      @Override
      public void triangle(
         float var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         float var7,
         float var8,
         float var9,
         int var10,
         float var11,
         float var12,
         float var13
      ) {
         this.vertex(var1, var2, var3, var10, var11, var12, var13);
         this.vertex(var4, var5, var6, var10, var11, var12, var13);
         this.vertex(var7, var8, var9, var10, var11, var12, var13);
         this.vertex(var7, var8, var9, var10, var11, var12, var13);
      }

      @Override
      public void gradient(
         float var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         float var7,
         float var8,
         float var9,
         int var10,
         int var11,
         int var12,
         float var13,
         float var14,
         float var15
      ) {
         this.vertex(var1, var2, var3, var10, var13, var14, var15);
         this.vertex(var4, var5, var6, var11, var13, var14, var15);
         this.vertex(var7, var8, var9, var12, var13, var14, var15);
         this.vertex(var7, var8, var9, var12, var13, var14, var15);
      }
   }
}
