package dev.forzatzy.aurora;

final class PetFollow {
   int active = -1;
   double last;
   double px;
   double pz;
   double wx;
   double wz;
   double wy;
   double arc;
   double speed;
   double step;
   double turn;
   double sampleTime;
   double ground;
   static final double[] heights = new double[]{0.0, 0.0, 0.0, 0.965, 0.891, 1.014};
   static final float[] sizes = new float[]{0.94F, 0.9F, 0.91F, 0.83F, 0.8F, 0.91F};

   static double ease(double var0, double var2, double var4, double var6) {
      return var0 + (var2 - var0) * (1.0 - Math.exp(-var4 * var6));
   }

   PetFollow.Frame follow(
      int var1,
      boolean var2,
      boolean var3,
      boolean var4,
      double var5,
      double var7,
      double var9,
      double var11,
      float var13,
      float var14,
      boolean var15,
      PetFollow.Floor var16
   ) {
      boolean var17 = var1 >= 3;
      double var18 = var5 - this.last;
      boolean var20 = this.active != var1
         || var18 > 0.7
         || var18 < 0.0
         || Math.abs(var7 - this.px) + Math.abs(var11 - this.pz) > 4.0
         || Math.abs(var9 - this.wy) > 3.0;
      double var21 = Math.min(0.1, Math.max(0.0, var18));
      double var23 = var2 ? Math.PI : 0.0;
      double var25 = Math.toRadians(var13);
      double var27 = Math.cos(var25);
      double var29 = Math.sin(var25);
      if (!var20 && !var4) {
         this.arc = this.arc + Math.clamp(var23 - this.arc, -var21 * 5.75, var21 * 5.75);
      } else {
         this.arc = var23;
      }

      double var31 = Math.cos(this.arc);
      double var33 = Math.sin(this.arc);
      double var35 = var4 ? 0.0 : var5 % 6.0;
      double var37 = var17 && !var4 ? 0.064 * Math.sin(2.0943951 * var35 + 0.51 * var1) : 0.0;
      double var39 = var31 * ((var3 ? 0.817 : (var17 ? 1.04 : 0.927)) + var37 + (var1 == 5 ? 0.09 : 0.0));
      double var41 = (var3 ? -0.098 : (var17 ? 0.236 : 0.336)) + var33 * (var17 ? 1.09 : 0.855);
      double var43 = var7 + var27 * var39 + var29 * var41;
      double var45 = var11 + var29 * var39 - var27 * var41;
      double var47 = 0.0;
      double var49 = 0.0;
      if (!var20 && !var4 && !var3) {
         double var51 = this.wx;
         double var53 = this.wz;
         double var55 = var17 ? 8.2 : 10.8;
         this.wx = ease(this.wx, var43, var21, var55);
         this.wz = ease(this.wz, var45, var21, var55);
         double var57 = Math.hypot(this.wx - var43, this.wz - var45);
         if (var57 > 0.68) {
            this.wx = var43 + (this.wx - var43) * 0.68 / var57;
            this.wz = var45 + (this.wz - var45) * 0.68 / var57;
         }

         var47 = this.wx - var51;
         var49 = this.wz - var53;
      } else {
         this.wx = var43;
         this.wz = var45;
         if (var20 || var4) {
            this.speed = 0.0;
            this.step = 0.0;
            this.turn = 0.0;
            this.sampleTime = -1.0;
         }
      }

      double var62 = (this.wx - var7) * var27 + (this.wz - var11) * var29;
      double var63 = (this.wx - var7) * var29 - (this.wz - var11) * var27;
      if (!var3 && Math.hypot(var62, var63) < 0.72) {
         var63 = Math.max(var63, Math.sqrt(Math.max(0.0, 0.5184 - var62 * var62)));
         this.wx = var7 + var27 * var62 + var29 * var63;
         this.wz = var11 + var29 * var62 - var27 * var63;
      }

      double var64 = var21 > 1.0E-5 ? Math.hypot(var47, var49) / var21 : 0.0;
      double var65 = var3 ? Math.abs(Math.sin(this.arc)) : Math.min(1.0, Math.max(var64 * 0.48, var14 * 1.8));
      this.speed = var4 ? 0.0 : ease(this.speed, var65, var21, 13.0);
      if (!var4) {
         this.step = (this.step + var21 * Math.min(20.0, 8.7 * this.speed + Math.min(11.0, var64 * 2.2))) % (Math.PI * 2);
      }

      double var59 = -0.22 * var31;
      if (var64 > 0.32) {
         var59 = 0.69 * Math.atan2(var47 * var27 + var49 * var29, Math.max(0.025 * var21, var49 * var27 - var47 * var29));
      }

      if (var3) {
         var59 = -var31 * 0.28;
      }

      this.turn = !var20 && !var4 ? ease(this.turn, var59, var21, 10.0) : var59;
      if (!var17 && !var3 && var16 != null) {
         if (var20 || var5 - this.sampleTime > 0.04 || this.sampleTime < 0.0) {
            this.sampleTime = var5;
            this.ground = var16.below(this.wx, var9, this.wz);
         }
      } else {
         this.ground = var9;
      }

      if (var17) {
         this.ground = var9 + heights[var1] + (var4 ? 0.0 : 0.058 * Math.sin(2.0943951 * var35 + var1));
      }

      if (!var20 && !var3 && !var4 && !(Math.abs(this.ground - this.wy) > 1.5)) {
         this.wy = ease(this.wy, this.ground, var21, var17 ? 8.0 : (this.ground > this.wy ? 32.0 : 15.0));
      } else {
         this.wy = this.ground;
      }

      this.last = var5;
      this.px = var7;
      this.pz = var11;
      this.active = var1;
      float var61 = (float)(this.wy - var9 + (var15 && !var3 ? 0.125 : 0.0) + 0.014);
      if (!var3) {
         var62 /= 0.9375;
         var63 /= 0.9375;
         var61 /= 0.9375F;
      }

      return new PetFollow.Frame(
         (float)var35,
         sizes[var1],
         (float)var62,
         (float)var63,
         var61,
         (float)this.turn,
         var17 && !var4 ? (float)(-0.139 * this.turn + 0.044 * Math.sin(3.14159265 * var35 + var1)) : 0.0F,
         var17 ? 0.0F : (float)this.speed,
         (float)this.step
      );
   }

   interface Floor {
      double below(double var1, double var3, double var5);
   }

   record Frame(float time, float scale, float x, float back, float lift, float turn, float bank, float walk, float step) {
   }
}
