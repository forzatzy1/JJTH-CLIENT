package dev.forzatzy.aurora;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_265;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_638;
import net.minecraft.class_4587.class_4665;

final class PetRuntime implements Companion.Surface {
   private static final PetFollow preview = new PetFollow();
   private static final Map<Integer, PetFollow> paths = new LinkedHashMap<>(32, 0.75F, true);
   private static class_638 level;
   final class_4665 entry;
   final class_4588 consumer;

   PetRuntime(class_4665 var1, class_4588 var2) {
      this.entry = var1;
      this.consumer = var2;
   }

   private void emit(float[] var1, int var2, int var3, float var4, float var5, float var6) {
      this.consumer
         .method_56824(this.entry, var1[var2], var1[var2 + 1], var1[var2 + 2])
         .method_1336(var3 >>> 16, var3 >>> 8 & 0xFF, var3 & 0xFF, 255)
         .method_22913(0.5F, 0.5F)
         .method_22922(655360)
         .method_60803(15728880)
         .method_60831(this.entry, var4, var5, var6);
   }

   @Override
   public void quad(float[] var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8, float var9) {
      this.emit(var1, var2, var6, var7, var8, var9);
      this.emit(var1, var3, var6, var7, var8, var9);
      this.emit(var1, var4, var6, var7, var8, var9);
      this.emit(var1, var5, var6, var7, var8, var9);
   }

   static double floor(double var0, double var2, double var4) {
      if (level == null) {
         return var2;
      } else {
         class_638 var6 = level;
         double var7 = var0 - Math.floor(var0);
         double var9 = var4 - Math.floor(var4);

         for (int var11 = 0; var11 < 4; var11++) {
            double var12 = Math.floor(var2 + 0.07) - var11;
            class_2338 var14 = class_2338.method_49637(var0, var12, var4);
            class_265 var15 = var6.method_8320(var14).method_26220(var6, var14);
            double var16 = Double.NEGATIVE_INFINITY;

            for (class_238 var19 : var15.method_1090()) {
               if (var7 >= var19.field_1323
                  && var7 <= var19.field_1320
                  && var9 >= var19.field_1321
                  && var9 <= var19.field_1324
                  && var12 + var19.field_1325 <= var2 + 1.03) {
                  var16 = Math.max(var16, var12 + var19.field_1325);
               }
            }

            if (var16 >= var2 - 2.4) {
               return var16;
            }
         }

         return var2;
      }
   }

   static boolean right(class_10055 var0, int var1) {
      return Gallery.preview(var0) ? PetSides.right(var1) : Styles.right(Link.effect(var0));
   }

   static float fit(float var0, int var1) {
      if (Styles.item(var1 & 252) >= 36) {
         var0 = Math.min(var0, 0.67F);
      }

      return (var1 & 2113929216) != 0 ? Math.min(var0, 0.665F) : var0;
   }

   static float oldX(class_10055 var0) {
      return right(var0, 9) ? -0.82F : 0.82F;
   }

   static void render(class_4587 var0, class_11659 var1, class_10055 var2, int var3) {
      if ((var3 & 2113929216) != 0) {
         int var4 = Integer.numberOfTrailingZeros(var3 & 2113929216);
         boolean var5 = Gallery.preview(var2);
         class_638 var6 = class_310.method_1551().field_1687;
         if (level != var6) {
            level = var6;
            paths.clear();
         }

         PetFollow var7 = var5 ? preview : paths.computeIfAbsent(var2.field_53528, var0x -> new PetFollow());
         if (paths.size() > 128) {
            paths.remove(paths.keySet().iterator().next());
         }

         int var8 = var4 - 25;
         PetFollow.Frame var9 = var7.follow(
            var8,
            right(var2, var4),
            var5,
            Aurora.locker.reduce,
            System.nanoTime() * 1.0E-9,
            var5 ? 0.0 : var2.field_53325,
            var5 ? 0.0 : var2.field_53326,
            var5 ? 0.0 : var2.field_53327,
            var5 ? 0.0F : var2.field_53446,
            var5 ? 0.0F : var2.field_53451,
            var2.field_53334,
            PetRuntime::floor
         );
         Companion var10 = Companion.get(Festival.model(var8, var3));
         var1.method_73483(var0, class_12249.method_75994(Back.material.push(0, Back.white)), (var2x, var3x) -> var10.draw(new PetRuntime(var2x, var3x), var9));
      }
   }
}
