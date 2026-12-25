package dev.forzatzy.aurora;

final class Garden {
   static final double TAU = Math.PI * 2;
   static final int WHITE = -1;
   static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789.:-/!?+_ ";
   static final String WIDTH = "55555555355555555555555555555554551342555554545555555355555555114515553";
   TitleEmotes controls;
   final Garden.Paint out;
   final int w;
   final int h;
   final double unit;
   final double t;
   final double theta;

   static double fract(double var0) {
      return var0 - Math.floor(var0);
   }

   static double clamp(double var0) {
      return Math.max(0.0, Math.min(1.0, var0));
   }

   static double ease(double var0) {
      double var2 = clamp(var0);
      return var2 * var2 * (3.0 - 2.0 * var2);
   }

   static int alpha(int var0, double var1) {
      return (int)Math.round(clamp(var1) * 255.0) << 24 | var0 & 16777215;
   }

   static int idx(char var0) {
      int var1 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789.:-/!?+_ ".indexOf(var0);
      return var1 < 0 ? "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789.:-/!?+_ ".indexOf(63) : var1;
   }

   static int width(char var0) {
      return "55555555355555555555555555555554551342555554545555555355555555114515553".charAt(idx(var0)) - 48;
   }

   static Garden.Rect button(int var0, int var1, int var2) {
      return ThemeMenu.button(var0, var1, var2);
   }

   static int hover(int var0, int var1, int var2, int var3) {
      for (int var4 = 0; var4 < 5; var4++) {
         if (button(var4, var2, var3).hit(var0, var1)) {
            return var4;
         }
      }

      return -1;
   }

   Garden(Garden.Paint var1, int var2, int var3, double var4) {
      this.out = var1;
      this.w = var2;
      this.h = var3;
      this.unit = Math.min(this.w / 1600.0, this.h / 900.0);
      this.t = var4 % 12.0;
      this.theta = (Math.PI * 2) * this.t / 12.0;
   }

   void rect(int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11, int var13) {
      if (var13 >>> 24 > 0 && var9 > 0.0 && var11 > 0.0) {
         this.out.quad(1, var1, var2, var3, var4, var5, var7, var9, 0.0, 0.0, var11, var13);
      }
   }

   void fill(double var1, double var3, double var5, double var7, int var9) {
      this.rect(249, 701, 4, 4, var1, var3, var5, var7, var9);
   }

   void spin(int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11, double var13, int var15) {
      double var16 = Math.cos(var13);
      double var18 = Math.sin(var13);
      double var20 = var16 * var9;
      double var22 = var18 * var9;
      double var24 = -var18 * var11;
      double var26 = var16 * var11;
      if (!(var9 < 0.05) && !(var11 < 0.05) && var15 >>> 24 != 0) {
         this.out.quad(1, var1, var2, var3, var4, var5 - (var20 + var24) * 0.5, var7 - (var22 + var26) * 0.5, var20, var22, var24, var26, var15);
      }
   }

   void glow(double var1, double var3, double var5, int var7) {
      this.rect(0, 700, 96, 96, var1 - var5 / 2.0, var3 - var5 / 2.0, var5, var5, var7);
   }

   void glint(double var1, double var3, double var5, double var7) {
      this.glow(var1, var3, 2.3 * var5, alpha(9624831, var7 * 0.43));
      this.rect(220, 701, 19, 19, var1 - var5 / 2.0, var3 - var5 / 2.0, var5, var5, alpha(16187391, var7));
   }

   void caption(String var1, double var2, double var4, double var6) {
      int var8 = -1;

      for (int var9 = 0; var9 < var1.length(); var9++) {
         var8 += width(var1.charAt(var9)) + 1;
      }

      double var17 = var2 - var8 * var6 / 2.0;
      double var11 = var4 - var6 * 3.5;
      this.fill(var17 - var6 * 2.0, var11 - var6 * 1.7, (var8 + 4) * var6, 11.7 * var6, -1290462944);

      for (int var13 = 0; var13 < var1.length(); var13++) {
         char var14 = var1.charAt(var13);
         int var15 = width(var14);
         int var16 = idx(var14) * 8;
         if (var14 != ' ') {
            this.rect(var16, 850, var15, 8, var17 + 0.8 * var6, var11 + 0.8 * var6, var15 * var6, 8.0 * var6, -13029836);
            this.rect(var16, 850, var15, 8, var17, var11, var15 * var6, 8.0 * var6, -1);
         }

         var17 += var6 * (var15 + 1);
      }
   }

   void scenery() {
      this.out.quad(0, 0, 0, 1672, 941, 0.0, 0.0, this.w, 0.0, 0.0, this.h, -1);

      for (int var1 = 0; var1 < 48; var1++) {
         double var2 = fract(var1 * 0.732051 + 0.777);
         double var4 = 0.523 + var2 * 0.189;
         double var6 = 0.664 - 0.504 * var2;
         double var8 = 0.754 - 0.15 * var2 * var2;
         int var10 = (int)((var6 + fract(0.618034 * var1) * (var8 - var6)) * 1672.0);
         int var11 = (int)(941.0 * var4);
         int var12 = 20 + var1 * 23 % 38;
         int var13 = 1 + var1 % 3;
         double var14 = this.theta * (var1 % 3 + 2) + var1 * 0.823;
         double var16 = -Math.sin(var14) * (2.2 + var2 * 4.0);
         this.out
            .quad(
               0,
               var10,
               var11,
               var12,
               var13,
               (var10 + var16) * this.w / 1672.0,
               this.h * var11 / 941.0,
               this.w * var12 / 1672.0,
               0.0,
               0.0,
               this.h * var13 / 941.0,
               alpha(16777215, 0.52 + 0.25 * Math.cos(var14))
            );
      }

      for (int var18 = 0; var18 < 54; var18++) {
         double var19 = fract(var18 * 0.67531 + 0.26);
         double var20 = (0.625 - 0.325 * var19 + fract(0.618034 * var18) * (0.125 + 0.213 * var19)) * this.w;
         double var21 = (0.54 + 0.163 * var19) * this.h;
         double var22 = this.theta * (3 + var18 % 4) + var18 * 7.089;
         double var23 = Math.pow(0.5 + 0.5 * Math.sin(var22), 4.0);
         if (!(var23 < 0.07)) {
            double var24 = var20 + this.unit * 9.0 * Math.sin(this.theta * 2.0 + var18 * 0.61);
            double var25 = var21 + this.unit * 1.4 * Math.sin(var22);
            this.fill(var24 - 9.0 * this.unit * var23, var25, (7 + var18 % 6 * 3) * this.unit * var23, 1.85 * this.unit, alpha(16187391, 0.86 * var23));
            if (var18 % 3 == 0) {
               this.glint(var24, var25, (var18 % 2 == 0 ? 23 : 13) * this.unit * var23, 0.98 * var23);
            }
         }
      }

      this.glint(0.514 * this.w, 0.587 * this.h, 32.0 * this.unit, Math.pow(0.5 + 0.5 * Math.cos(this.theta * 3.0), 7.0));
      this.glint(0.646 * this.w, 0.656 * this.h, 28.0 * this.unit, Math.pow(0.5 + 0.5 * Math.sin(this.theta * 4.0), 7.0));
      this.glint(0.384 * this.w, 0.698 * this.h, 18.0 * this.unit, Math.pow(0.5 + 0.5 * Math.cos(this.theta * 5.0), 6.0));
      this.snow(0, 110);
      this.friend();
      this.snow(1, 72);
   }

   void friend() {
      double var1 = this.unit * 3.53;
      double var3 = this.w * 0.911;
      double var5 = this.h * 0.796;
      this.rect(0, 798, 96, 32, var3 - var1 * 19.0, var5 - 5.0 * var1, 51.0 * var1, 8.0 * var1, -2142672979);
      this.rect(0, 798, 96, 32, var3 - var1 * 19.0, var5 - 3.0 * var1, 39.0 * var1, 5.0 * var1, -1790614356);
      double var7 = fract((this.t + 0.45) / 4.0);
      int var9 = var7 > 0.967 ? 8 : (int)(this.t * 4.0) % 8;
      this.rect(80 + 62 * var9, 60, 56, 49, var3 - var1 * 24.0, var5 - var1 * 48.0, 56.0 * var1, 49.0 * var1, -1);
   }

   void snow(int var1, int var2) {
      for (int var3 = 0; var3 < var2; var3++) {
         int var4 = var3 + var1 * 131;
         double var5 = fract(0.61803399 * var4 + 0.147);
         double var7 = fract(fract(var4 * 0.856123 + 0.433) + this.t / 12.0 * (var1 == 0 ? 1 : (var1 == 1 ? 2 : 3)));
         double var9 = this.h * (var7 * 1.12 - 0.06);
         double var11 = Math.sin(this.theta * (2 + var1) + var4 * 2.68) * 0.024 + 0.014 * Math.sin(this.theta + var4 * 0.871);
         double var13 = fract(0.317314 * var4 + 0.556 + var1 * 0.236);
         double var15 = this.w * (var13 * 1.14 - 0.125 + 0.101 * var7 + var11 * (0.66 + var1 * 0.32));
         double var17 = clamp((0.6 + var5 * 0.35 + 0.085 * var1) * (0.9 + 0.1 * Math.sin(this.theta * 6.0 + var4)));
         double var19 = (var1 == 0 ? 2.65 + var5 * 2.4 : (var1 == 1 ? 5.2 + var5 * 3.9 : 6.0 + var5 * 6.0)) * this.unit;
         if (!(var15 < -var19 * 2.0) && !(var15 > this.w + var19 * 2.0)) {
            if (var1 == 2 && var3 % 3 == 0) {
               var19 = this.unit * (20.0 + var5 * 14.0);
               this.spin(0, 0, 42, 42, var15 + this.unit, var9 + this.unit, var19, var19, this.theta * (var3 % 3 + 1) + var4, alpha(4748456, 0.48 * var17));
               this.spin(0, 0, 42, 42, var15, var9, var19, var19, this.theta * (var3 % 3 + 1) + var4, alpha(16777215, var17));
            } else if (var1 == 2 && var3 % 4 == 0) {
               this.glow(var15, var9, var19 * 2.5, alpha(15137535, var17 * 0.92));
            } else {
               if (var1 > 0) {
                  this.spin(
                     49, 0, 12, 12, var15 + this.unit * 0.45, var9 + this.unit * 1.2, var19, var19, this.theta + var3 * 0.54, alpha(5404344, var17 * 0.44)
                  );
               }

               this.spin(49, 0, 12, 12, var15, var9, var19, var19, this.theta + var3 * 0.54, alpha(16777215, var17));
            }
         }
      }
   }

   void powder(double var1, double var3, double var5, double var7, double var9, double var11) {
      for (int var13 = 0; var13 < 12; var13++) {
         double var14 = fract(var7 + var13 * 0.257);
         double var16 = (1.0 - var14) * var5 * (0.66 + var13 % 3 * 0.21);
         double var18 = var1 - var11 * var5 * (3.0 + 10.0 * var14 + var13 * 0.33);
         double var20 = var3 - var5 * (0.3 + 4.0 * var14 * (1.0 - var14) * (2.3 + var13 % 4));
         if (var16 > 0.11 && var9 > 0.01) {
            this.fill(var18, var20, var16, var16, alpha(var13 % 3 == 1 ? 13036287 : 16777215, 0.93 * var9 * (1.0 - var14)));
         }
      }
   }

   void menu(int var1, double[] var2, boolean var3, int var4, boolean var5) {
      if (!var5) {
         double var6 = Math.min(this.w / 1510.0, this.h / 900.0);
         Garden.Rect var8 = button(0, this.w, this.h);
         double var9 = var8.x;
         double var11 = var8.y;
         Frost.shade.draw(this, 0.0, 0.0, var9 + var8.w + 200.0 * var6, this.h, -1);
         double var13 = 320.0 * var6;
         double var15 = var13 * 1.0185036202735318;
         double var17 = var9 + (var8.w - var15) / 2.0;
         double var19 = var11 - var13 - var6 * (28.0 + 3.0 * Math.sin(this.theta * 2.0));
         this.out.quad(3, 0, 0, 1266, 1243, var17, var19, var15, 0.0, 0.0, var13, -1);
         this.glint(var17 + 0.342 * var15, var19 + 0.168 * var13, 27.0 * var6, Math.pow(0.5 + 0.5 * Math.cos(this.theta * 2.0), 9.0));
         this.glint(var17 + 0.754 * var15, var19 + 0.404 * var13, 23.0 * var6, Math.pow(0.5 + 0.5 * Math.sin(this.theta * 3.0), 8.0));
         this.glint(var17 + 0.46 * var15, var19 + 0.955 * var13, 15.0 * var6, Math.pow(0.5 + 0.5 * Math.sin(this.theta * 4.0), 7.0));

         for (int var21 = 0; var21 < 5; var21++) {
            Garden.Rect var22 = button(var21, this.w, this.h);
            double var23 = var2[var21];
            boolean var25 = (var4 & 1 << var21) != 0;
            Frost[] var26 = var21 < 3 ? Frost.main : Frost.mini;
            int var27 = (var21 < 3 ? var21 : var21 - 3) * 2;
            double var28 = var22.x - 8.0 * var6 + (var21 < 3 ? 7 : 0) * var6 * var23;
            double var30 = var22.y - 6.0 * var6 - 2.0 * var23 * var6;
            var26[var27].draw(this, var28, var30, var22.w + 16.0 * var6, var22.h + 18.0 * var6, var25 ? -8157287 : -1);
            if (!var25 && var23 > 0.001) {
               var26[var27 + 1].draw(this, var28, var30, var22.w + 16.0 * var6, var22.h + 18.0 * var6, alpha(-1, var23));
               this.glint(var28 + var22.w - 16.0 * var6, var30 + 7.0 * var6, 18.0 * var6, var23 * (0.66 + 0.27 * Math.sin(this.theta * 9.0)));
            }
         }

         Frost.version.at(this, var9 + var8.w * 0.5, var11 + 405.0 * var6, var6, -1);
      }

      for (int var32 = var5 ? 6 : 5; var32 < 5; var32++) {
         Garden.Rect var7 = button(var32, this.w, this.h);
         boolean var33 = var1 == var32;
         Frost.tools[(var32 == 6 ? 4 : (var3 ? 2 : 0)) + (var33 ? 1 : 0)].draw(this, var7.x, var7.y - (var33 ? this.unit * 2.0 : 0.0), var7.w, var7.h, -1);
      }
   }

   void draw(String var1, boolean var2, int var3, double[] var4, boolean var5, int var6) {
      if (!Storm.draw(this, var1, var2, var3, var4, var5, var6)) {
         Seasons.scenery(this);
         if (this.controls == null) {
            Runner.draw(this, var1, var2);
         } else {
            this.controls.character(this, var1, var2);
         }

         Seasons.snow(this, 2, 44);
         if (this.controls == null || !this.controls.open) {
            Seasons.menu(this, var3, var4, var5, var6, false);
         }

         if (this.controls != null) {
            this.controls.overlay(this, var2);
         }
      }
   }

   interface Paint {
      void quad(int var1, int var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, double var14, double var16, int var18);
   }

   record Rect(double x, double y, double w, double h) {
      boolean hit(double var1, double var3) {
         return var1 >= this.x && var1 < this.x + this.w && var3 >= this.y && var3 < this.y + this.h;
      }
   }
}
