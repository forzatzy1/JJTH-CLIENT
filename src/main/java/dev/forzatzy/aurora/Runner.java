package dev.forzatzy.aurora;

final class Runner {
   final Garden g;
   final double cx;
   final double cy;
   final double k;
   final double pitch = 0.135;

   Runner(Garden var1, double var2, double var4, double var6) {
      this.g = var1;
      this.cx = var2;
      this.cy = var4;
      this.k = var6;
   }

   void plane(Runner.P[] var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9) {
      double var10 = var1[var2].x;
      double var12 = var1[var2].y;
      double var14 = var1[var3].x - var10;
      double var16 = var1[var3].y - var12;
      double var18 = var1[var4].x - var10;
      double var20 = var1[var4].y - var12;
      if (var14 * var20 - var16 * var18 > 1.0E-4) {
         if (this.g.controls != null) {
            this.g.controls.face(this.cx + this.k * var10, this.cy + this.k * var12, this.k * var14, this.k * var16, this.k * var18, this.k * var20);
         }

         this.g
            .out
            .quad(
               2,
               var5,
               var6,
               var7,
               var8,
               this.cx + this.k * var10,
               this.cy + this.k * var12,
               this.k * var14,
               this.k * var16,
               this.k * var18,
               this.k * var20,
               var9
            );
      }
   }

   void block(Runner.P var1, double var2, double var4, double var6, int var8, int var9, int var10, double var11, int var13, int var14, double var15) {
      Runner.P[] var17 = new Runner.P[8];

      for (int var18 = 0; var18 < 8; var18++) {
         Runner.P var19 = new Runner.P(
            ((var18 & 1) - 0.5) * (var8 + var15), var11 + ((var18 >> 1 & 1) - 0.5) * (var9 + var15), (0.5 - (var18 >> 2)) * (var10 + var15)
         );
         Runner.P var20 = var19.rotate(var2, var4, var6).add(var1);
         var17[var18] = new Runner.P(var20.x, Math.cos(0.135) * var20.y + Math.sin(0.135) * var20.z, var20.z);
      }

      this.plane(var17, 0, 1, 2, var13 + var10, var14 + var10, var8, var9, -1805);
      this.plane(var17, 4, 0, 6, var13, var14 + var10, var10, var9, -1911858);
      this.plane(var17, 1, 5, 3, var13 + var10 + var8, var14 + var10, var10, var9, -4213584);
      this.plane(var17, 5, 4, 7, var13 + 2 * var10 + var8, var14 + var10, var8, var9, -2963253);
      this.plane(var17, 4, 5, 0, var13 + var10, var14, var8, var10, -1);
      this.plane(var17, 2, 3, 6, var13 + var10 + var8, var14, var8, var10, -6977134);
   }

   void part(Runner.P var1, double var2, double var4, double var6, int var8, int var9, int var10, double var11, int var13, int var14, int var15, int var16) {
      this.block(var1, var2, var4, var6, var8, var9, var10, var11, var13, var14, 0.0);
      this.block(var1, var2, var4, var6, var8, var9, var10, var11, var15, var16, var9 == 8 ? 0.88 : 0.42);
   }

   void leg(int var1, double var2, double var4, double var6) {
      Runner.P var8 = new Runner.P(var1 * 1.98, 0.0, 0.0).rotate(0.0, 0.0, var2);
      this.part(var8, var4 * var1, -var1 * var6, var2, 4, 12, 4, 6.0, var1 < 0 ? 0 : 16, var1 < 0 ? 16 : 48, var1 < 0 ? 0 : 0, var1 < 0 ? 32 : 48);
   }

   void arm(int var1, Runner.P var2, double var3, double var5, double var7, boolean var9) {
      int var10 = var9 ? 3 : 4;
      Runner.P var11 = var2.add(new Runner.P(var1 * (4.0 + var10 * 0.5), 1.8, 0.0).rotate(0.0, 0.0, var3));
      this.part(
         var11, -var5 * var1 + 0.038, -var1 * var7, var3, var10, 12, 4, 4.2, var1 < 0 ? 40 : 32, var1 < 0 ? 16 : 48, var1 < 0 ? 40 : 48, var1 < 0 ? 32 : 48
      );
   }

   static double travel(double var0) {
      double var2 = Garden.clamp(var0 / 6.0);
      double var4 = 0.119;
      if (var2 < var4) {
         return var2 * var2 / (2.0 * var4 * (1.0 - var4));
      } else {
         return var2 > 1.0 - var4 ? 1.0 - (1.0 - var2) * (1.0 - var2) / (2.0 * var4 * (1.0 - var4)) : (var2 - var4 * 0.5) / (1.0 - var4);
      }
   }

   static double ground(Garden var0, double var1) {
      return var0.h * (0.806 + 0.006 * Math.sin(var1 * Math.PI));
   }

   static void draw(Garden var0, String var1, boolean var2) {
      draw(var0, var1, var2, var0.t, 1.0);
   }

   static void draw(Garden var0, String var1, boolean var2, double var3, double var5) {
      double var7 = (var3 + 1.92) % 12.0;
      double var9 = var7 % 6.0;
      double var11 = var7 < 6.0 ? 1.0 : -1.0;
      double var13 = travel(var9);
      double var15 = var11 > 0.0 ? var13 : 1.0 - var13;
      double var17 = Garden.ease(var9 / 0.57) * Garden.ease((6.0 - var9) / 0.57);
      double var19 = var5 * Garden.ease(var9 / 0.66) * Garden.ease((6.0 - var9) / 0.66);
      double var21 = (Math.PI * 10) * var13;
      double var23 = var0.w * (0.447 + 0.342 * var15);
      double var25 = ground(var0, var15);
      double var27 = var0.unit * 6.82;
      double var29 = var11 * 1.08 * var17 * var5 + 0.145 * (1.0 - var5);
      double var31 = Garden.clamp(0.342 * var0.w / (240.0 * var27 * Math.sin(1.08)));
      double var33 = Math.asin(Math.min(0.479, var31) * (0.91 * Math.sin(var21) - 0.09 * Math.sin(3.0 * var21))) * var19;
      double var35 = 0.3 * var19 * Math.sin(var21 - 0.12);
      double var37 = var29 + 0.038 * Math.sin(var21) * var19;
      double var39 = var29 - 0.079 * Math.sin(var21) * var19;
      double var41 = -0.034 * var19 - 0.008 * Math.sin(var0.theta * 6.0);
      double var43 = 12.18 * Math.cos(var33) + 1.81 * Math.abs(Math.sin(var33));
      double var45 = var25 - var27 * var43;
      Runner var47 = new Runner(var0, var23, var45, var27);
      Runner.P var48 = new Runner.P(0.0, -12.0, 0.0).rotate(var41, 0.0, var39);
      double var49 = 0.075 + 0.019 * var19 + 0.007 * Math.cos(var0.theta * 6.0);

      for (int var51 = 0; var51 < 10; var51++) {
         double var52 = (var51 + 0.5) * 0.1;
         double var54 = var13 - var52;
         if (!(var54 < 0.0) && !(var54 > 0.29)) {
            double var56 = var11 > 0.0 ? var52 : 1.0 - var52;
            double var58 = var0.w * (0.447 + 0.342 * var56);
            double var60 = ground(var0, var56) + (var51 % 2 == 0 ? 1 : -1) * var27 * 0.67;
            double var62 = 0.67 * Garden.ease(var54 / 0.025) * Garden.ease((0.29 - var54) / 0.22) * var19;
            Seasons.shadow(var0, 0, 798, 96, 32, var58 - 2.54 * var27, var60 - 0.36 * var27, 5.05 * var27, 2.01 * var27, Garden.alpha(16777215, var62));
            Seasons.shadow(var0, 0, 798, 96, 32, var58 - 2.54 * var27, var60 - 0.81 * var27, 5.05 * var27, 1.92 * var27, Garden.alpha(4219553, var62));
         }
      }

      Seasons.powder(var0, var23, var25, var27 * 0.73, 10.0 * var13, 0.64 * var19, var11);
      double var64 = var27 * 18.0;
      double var53 = var27 * 3.58;
      Seasons.shadow(var0, 0, 798, 96, 32, var23 - var64 * 0.57, var25 - var53 * 0.43, var64, var53, Garden.alpha(2636918, 0.72));
      Seasons.shadow(var0, 0, 798, 96, 32, var23 - var64 * 1.33, var25 - var53 * 0.42, var64 * 1.83, var53 * 1.48, Garden.alpha(4744104, 0.42));
      int var55 = var11 > 0.0 ? 1 : -1;
      var47.arm(var55, var48, var39, var35, var49, var2);
      var47.leg(var55, var37, var33, 0.023);
      var47.leg(-var55, var37, var33, 0.023);
      var47.part(var48, var41, 0.0, var39, 8, 12, 4, 6.0, 16, 16, 16, 32);
      var47.arm(-var55, var48, var39, var35, var49, var2);
      var47.part(
         var48,
         -0.058 - 0.017 * Math.cos(2.0 * var21) * var19,
         0.014 * Math.sin(2.0 * var0.theta),
         var29 * (1.0 - var5 * (0.329 - 0.067 * Math.sin(var0.theta * 2.0))),
         8,
         8,
         8,
         -4.0,
         0,
         0,
         32,
         0
      );
      var0.caption(var1, var23, var45 - 23.64 * var27, var27 * 0.403);
   }

   record P(double x, double y, double z) {
      Runner.P rotate(double var1, double var3, double var5) {
         double var7 = this.z * Math.cos(var1) + this.y * Math.sin(var1);
         double var9 = this.y * Math.cos(var1) - this.z * Math.sin(var1);
         double var11 = this.x * Math.cos(var3) - var9 * Math.sin(var3);
         double var13 = var9 * Math.cos(var3) + this.x * Math.sin(var3);
         return new Runner.P(var11 * Math.cos(var5) + var7 * Math.sin(var5), var13, var7 * Math.cos(var5) - var11 * Math.sin(var5));
      }

      Runner.P add(Runner.P var1) {
         return new Runner.P(this.x + var1.x, this.y + var1.y, this.z + var1.z);
      }
   }
}
