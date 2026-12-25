package dev.forzatzy.aurora;

import java.util.WeakHashMap;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_433;

public final class PauseCard {
   static final class_2960 LOGO = class_2960.method_60655("jjth", "textures/icon256.png");
   private static final WeakHashMap<Wardrobe, class_433> parents = new WeakHashMap<>();
   static final class_2960 FLAKES = class_2960.method_60655("jjth", "textures/garden/ornaments.png");

   static PauseCard.Layout layout(int var0, int var1) {
      int var2 = var0 / 2 - 108;
      if (var2 >= 30 && var1 >= 110) {
         int var3 = var2 - 4 & -2;
         int var4 = Math.min((int)(var1 * 0.53), (int)(var3 * 1.16));
         int var5 = Math.min(var3 - 4, Math.clamp((long)((int)(var4 * 0.325)), 24, 112)) & -2;
         int var6 = var2 >= 68 ? 13 : 0;
         return new PauseCard.Layout(var2 / 2 + 2, (var1 - var4 - var5 - var6 - 2) / 2, var3, var4, var5, var6);
      } else {
         return null;
      }
   }

   static void snow(class_332 var0, int var1, int var2, PauseCard.Layout var3, double var4) {
      int var6 = var1 / 2 - 110;
      if (var6 >= 18) {
         int var7 = Math.clamp((long)(var6 / 6), 6, 30);

         for (int var8 = 0; var8 < 2; var8++) {
            for (int var9 = 0; var9 < var7; var9++) {
               int var10 = var9 + var8 * 31;
               boolean var11 = var9 % 5 == 0;
               double var12 = Garden.fract(var10 * 0.618034 + 0.157);
               double var14 = Garden.fract(var10 * 0.7384 + 0.19 + var4 * (var11 ? 0.098 : 0.067));
               double var16 = Math.sin(var9 + var4 * 0.95) * 0.07 + Math.sin(var9 * 3.7 + var4 * 0.42) * 0.034;
               int var18 = var11 ? Math.clamp((long)(var2 / 49), 5, 15) : Math.clamp((long)((int)((0.0036 + 0.003 * var12) * var2)), 1, 5);
               int var19 = (int)((var6 - var18) * Math.clamp(0.11 + 0.78 * var12 + var16, 0.0, 1.0));
               if (var8 == 1) {
                  var19 = var1 - var19 - var18;
               }

               int var20 = (int)(var14 * (var2 + var18)) - var18;
               double var21 = Math.min(1.0, 9.0 * Math.min(var14, 1.0 - var14));
               int var23 = Garden.alpha(14940671, var21 * (var11 ? 0.88 : 0.53));
               if (var20 + var18 > 0
                  && var20 < var2
                  && var19 >= 0
                  && var19 + var18 <= var1
                  && (var8 != 0 || var20 <= var3.iconTop() - 2 || Math.abs(var19 - var3.mid) >= var3.side / 2 + var18)) {
                  int var24 = var11 ? 42 : 12;
                  var0.method_25293(class_10799.field_56883, FLAKES, var19, var20, var11 ? 0.0F : 49.0F, 0.0F, var18, var18, var24, var24, 1024, 1024, var23);
               }
            }
         }
      }
   }

   public static void draw(class_332 var0, int var1, int var2, int var3, int var4) {
      class_310 var5 = class_310.method_1551();
      PauseCard.Layout var6 = layout(var1, var2);
      if (var6 != null && var5.field_1724 != null && var5.field_1687 != null) {
         if (!Aurora.locker.reduce) {
            snow(var0, var1, var2, var6, System.nanoTime() * 1.0E-9);
         }

         Gallery.reset();
         float var7 = Aurora.locker.reduce ? 0.0F : Math.clamp((var3 - var6.mid) * 0.14F, -19.0F, 19.0F);
         Gallery.show(var0, var6.mid - var6.width / 2, var6.top, var6.width, var6.height, var7, false);
         boolean var8 = var6.hit(var3, var4);
         int var9 = var6.side - (var8 ? 0 : 4);
         int var10 = var6.mid - var9 / 2;
         int var11 = var6.iconTop() + (var6.side - var9) / 2;
         var0.method_25290(class_10799.field_56883, LOGO, var10, var11, 0.0F, 0.0F, var9, var9, var9, var9);
         if (var8) {
            for (int var15 : new int[]{-1, 1}) {
               for (int var19 : new int[]{-1, 1}) {
                  int var20 = var6.mid + var15 * (var6.side / 2);
                  int var21 = var6.iconTop() + var6.side / 2 + var19 * var6.side / 2;
                  var0.method_25294(var20 - (var15 == 1 ? 5 : 0), var21, var20 + (var15 == 1 ? 1 : 6), var21 + 1, -8848641);
                  var0.method_25294(var20, var21 - (var19 == 1 ? 5 : 0), var20 + 1, var21 + (var19 == 1 ? 1 : 6), -8848641);
               }
            }
         }

         if (var6.label > 0) {
            var0.method_25300(var5.field_1772, "JJTH Client", var6.mid, var6.iconTop() + var6.side + 3, var8 ? -1 : -9048833);
         }
      }
   }

   public static boolean click(class_433 var0, double var1, double var3) {
      class_310 var5 = class_310.method_1551();
      PauseCard.Layout var6 = layout(var0.field_22789, var0.field_22790);
      if (var6 != null && (var6.hit(var1, var3) || var6.skin(var1, var3)) && var5.field_1724 != null && var5.field_1687 != null && var5.field_1755 == var0) {
         Purse.tick();
         Extras.reset();
         Gallery.reset();
         if (var6.skin(var1, var3)) {
            var5.method_1507(new QuickWheel(var0));
            return true;
         } else {
            Wardrobe var7 = new Wardrobe();
            parents.put(var7, var0);
            var5.method_1507(var7);
            return true;
         }
      } else {
         return false;
      }
   }

   static void finish(Wardrobe var0) {
      class_310 var1 = class_310.method_1551();
      class_433 var2 = parents.remove(var0);
      boolean var3 = var0.emote >= 0 && Aurora.locker.get(3) >= 0;
      var1.method_1507(!var3 && var1.field_1687 != null ? var2 : null);
      if (var3) {
         EmoteCamera.begin();
      } else if (Aurora.locker.get(3) < 0) {
         EmoteCamera.finish();
      }
   }

   record Layout(int mid, int top, int width, int height, int side, int label) {
      int iconTop() {
         return this.top + this.height + 2;
      }

      boolean skin(double var1, double var3) {
         if (!(var3 < this.top) && !(var3 >= this.top + this.height)) {
            double var5 = (var3 - this.top) / this.height;
            return Math.abs(var1 - this.mid) < Math.min(this.width * 0.5, this.height * (var5 < 0.26 ? 0.17 : (var5 > 0.63 ? 0.155 : 0.264)));
         } else {
            return false;
         }
      }

      boolean hit(double var1, double var3) {
         return var3 >= this.iconTop()
            && var3 < this.iconTop() + this.side + this.label
            && Math.abs(var1 - this.mid) < (var3 < this.iconTop() + this.side ? this.side / 2.0 : Math.max(this.side / 2.0, 31.0));
      }
   }
}
