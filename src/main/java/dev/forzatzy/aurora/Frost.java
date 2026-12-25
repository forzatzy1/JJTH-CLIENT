package dev.forzatzy.aurora;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

final class Frost {
   static final int SIZE = 2048;
   static final ArrayList<Frost> all = new ArrayList<>();
   final int w;
   final int h;
   int u;
   int v;
   static final Frost[] main = repeat(6, 472, 92);
   static final Frost[] mini = repeat(4, 236, 92);
   static final Frost[] tools = repeat(6, 54, 54);
   static final Frost version = new Frost(400, 40);
   static final Frost shade = new Frost(200, 8);
   static final Frost[] open = repeat(2, 252, 66);
   static final Frost[] stop = repeat(2, 212, 66);
   static final Frost panel = new Frost(352, 362);
   static final Frost heading = new Frost(320, 60);
   static final Frost[] tile = repeat(2, 210, 184);
   static final Frost[] number = repeat(8, 27, 27);
   static final Frost[] move = repeat(24, 192, 32);
   static final Frost[] pages = repeat(3, 72, 62);
   static final Frost[] arrows = repeat(4, 54, 54);
   static final Frost[] close = repeat(2, 148, 43);
   static final Frost[] keys = repeat(36, 32, 32);

   Frost(int var1, int var2) {
      this.w = var1;
      this.h = var2;
      all.add(this);
   }

   static Frost[] repeat(int var0, int var1, int var2) {
      Frost[] var3 = new Frost[var0];

      for (int var4 = 0; var4 < var0; var4++) {
         var3[var4] = new Frost(var1, var2);
      }

      return var3;
   }

   void draw(Garden var1, double var2, double var4, double var6, double var8, int var10) {
      if (var10 >>> 24 != 0) {
         var1.out.quad(4, this.u, this.v, this.w * 2, this.h * 2, var2, var4, var6, 0.0, 0.0, var8, var10);
      }
   }

   void at(Garden var1, double var2, double var4, double var6, int var8) {
      this.draw(var1, var2 - this.w * var6 / 2.0, var4 - this.h * var6 / 2.0, this.w * var6, this.h * var6, var8);
   }

   static {
      all.sort(Comparator.<Frost>comparingInt(var0x -> var0x.h).reversed().thenComparingInt(var0x -> -var0x.w));
      int[] var0 = new int[2048];

      for (Frost var2 : all) {
         int var3 = 2048;
         int var4 = 0;
         int var5 = 2 * var2.w + 2;
         int var6 = 2 * var2.h + 2;

         for (int var7 = 0; var7 <= 2048 - var5; var7 += 2) {
            int var8 = var0[var7];

            for (int var9 = var7 + 2; var9 < var7 + var5 && var8 < var3; var9 += 2) {
               var8 = Math.max(var8, var0[var9]);
            }

            if (var8 < var3) {
               var3 = var8;
               var4 = var7;
            }
         }

         if (var3 + var6 > 2048) {
            throw new AssertionError("Atlas overflow at " + (var3 + var6));
         }

         var2.u = var4 + 1;
         var2.v = var3 + 1;
         Arrays.fill(var0, var4, var4 + var5, var3 + var6);
      }
   }
}
