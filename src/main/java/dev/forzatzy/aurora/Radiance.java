package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;

final class Radiance {
   static final int[] HUE = new int[]{
      11494399,
      16728968,
      16722036,
      9020927,
      2542847,
      1114049,
      16716848,
      3718655,
      16734498,
      16757786,
      16721199,
      4974746,
      11959807,
      11240191,
      6347775,
      3640063,
      16726344,
      16749630,
      16367448,
      9081599,
      9787391
   };
   static final double TAU = Math.PI * 2;
   final int w;
   final int h;
   final int color;
   final int[] rgb;
   final double t;
   final double a;

   static void paint(BufferedImage var0, int var1, double var2) {
      new Radiance(var0, var1, var2).draw(var1);
   }

   Radiance(BufferedImage var1, int var2, double var3) {
      this.rgb = Dragon.data(var1);
      this.w = var1.getWidth();
      this.h = var1.getHeight();
      this.t = var3;
      this.a = var3 * (Math.PI * 2);
      this.color = HUE[var2];
   }

   void spark(double var1, double var3, double var5, double var7, int var9, double var10) {
      if (!(var10 <= 0.0)) {
         double var12 = this.w / 120.0;
         double var14 = this.h / 192.0;
         var1 *= var12;
         var3 *= var14;
         var5 *= var12;
         var7 *= var14;
         int var16 = Math.max(0, (int)(var1 - var5));
         int var17 = Math.min(this.w - 1, (int)(var1 + var5));
         int var18 = Math.max(0, (int)(var3 - var7));
         int var19 = Math.min(this.h - 1, (int)(var3 + var7));
         double var20 = (var9 >> 16 & 0xFF) * var10;
         double var22 = (var9 >> 8 & 0xFF) * var10;
         double var24 = (var9 & 0xFF) * var10;
         double var26 = 1.0 / (var5 * var5);
         double var28 = 1.0 / (var7 * var7);

         for (int var30 = var18; var30 <= var19; var30++) {
            double var31 = 1.0 - (var30 - var3) * (var30 - var3) * var28;
            int var33 = var16;

            for (int var34 = var30 * this.w + var16; var33 <= var17; var34++) {
               double var35 = var31 - (var33 - var1) * (var33 - var1) * var26;
               if (!(var35 <= 0.0)) {
                  var35 *= var35;
                  int var37 = this.rgb[var34];
                  this.rgb[var34] = 0xFF000000
                     | Math.min(255, (var37 >> 16 & 0xFF) + (int)(var20 * var35)) << 16
                     | Math.min(255, (var37 >> 8 & 0xFF) + (int)(var22 * var35)) << 8
                     | Math.min(255, (var37 & 0xFF) + (int)(var24 * var35));
               }

               var33++;
            }
         }
      }
   }

   void star(double var1, double var3, double var5, int var7) {
      this.spark(var1, var3, 11.0 * var5, 11.0 * var5, var7, 0.85 * var5);
      this.spark(var1, var3, 1.35 * var5, 9.0 * var5, 15990783, var5 * 1.8);
      this.spark(var1, var3, 15.0 * var5, 1.1 * var5, var7, var5 * 2.0);
      this.spark(var1, var3, 2.4 * var5, 2.4 * var5, 16777215, var5 * 2.0);
   }

   void segment(double var1, double var3, double var5, double var7, double var9, int var11, double var12) {
      int var14 = (int)Math.ceil(Math.hypot(var1 - var5, var3 - var7) * 1.5);

      for (int var15 = 0; var15 < var14; var15++) {
         double var16 = (double)var15 / var14;
         double var18 = var1 + (var5 - var1) * var16;
         double var20 = var3 + (var7 - var3) * var16;
         this.spark(var18, var20, var9 * 4.0, var9 * 4.0, var11, var12 * 0.086);
         this.spark(var18, var20, var9 * 1.5, var9 * 1.5, var11, var12 * 0.58);
         this.spark(var18, var20, var9 * 0.72, var9 * 0.72, 15399423, var12);
      }
   }

   void arc(double var1, double var3, double var5, double var7, double var9, double var11, double var13, int var15) {
      double var16 = var9 + var11;
      int var18 = (int)(Math.abs(var11) * Math.max(var5, var7) * 1.3) + 1;

      for (int var19 = 0; var19 < var18; var19++) {
         double var20 = (double)var19 / var18;
         double var22 = var9 + var11 * var20;
         double var24 = var1 + Math.cos(var22) * var5;
         double var26 = var3 + Math.sin(var22) * var7;
         this.spark(var24, var26, var13 * 3.6, var13 * 3.6, var15, var20 * 0.16);
         this.spark(var24, var26, var13, var13, var15, var20 * 1.5);
      }

      this.star(var1 + Math.cos(var16) * var5, var3 + Math.sin(var16) * var7, var13 * 0.79, var15);
   }

   void bolt(double var1, double var3, double var5, double var7, int var9, double var10, double var12) {
      double var14 = var1;
      double var16 = var3;
      double var18 = var5 - var1;
      double var20 = var7 - var3;
      double var22 = Math.hypot(var18, var20);
      int var24 = (int)(var22 * 0.28) + 3;
      double var25 = 0.5 + 0.5 * Math.cos(var10 * 2.0);

      for (int var27 = 1; var27 <= var24; var27++) {
         double var28 = (double)var27 / var24;
         double var30 = var12 * Math.sin(var28 * Math.PI) * (0.6 * Math.sin(var27 * 11.11 + var10 * 3.0) + 0.4 * Math.sin(var27 * 5.34 - var10 * 2.0));
         double var32 = var1 + var28 * var18 + var20 / var22 * var30;
         double var34 = var3 + var28 * var20 - var18 / var22 * var30;
         this.segment(var14, var16, var32, var34, 1.0, var9, 0.35 + 0.78 * var25);
         if (var27 % 7 == 4 && var25 > 0.24) {
            this.segment(var32, var34, var32 + 0.18 * var18 + 0.15 * var20, var34 + 0.18 * var20 - 0.15 * var18, 0.66, var9, 0.75 * var25);
         }

         var14 = var32;
         var16 = var34;
      }
   }

   void eye(double var1, double var3, double var5, int var7) {
      this.spark(var1, var3, 14.0, 9.0, var7, var5 * 0.83);
      this.spark(var1, var3, 38.0, 1.35, var7, var5 * 1.3);
      this.spark(var1, var3, 6.5, 3.0, var7, var5 * 1.3);
      this.spark(var1, var3, 2.0, 4.0, 16777215, var5);
   }

   void draw(int var1) {
      double var2 = 0.5 - 0.5 * Math.cos(3.0 * this.a);
      double var4 = 0.5 + 0.5 * Math.sin(2.0 * this.a);
      int var6 = this.color;
      switch (var1) {
         case 0:
            this.bolt(59.0, 57.0, 60.0, 177.0, var6, this.a, 4.8);
            this.bolt(111.0, 1.0, 62.0, 55.0, var6, this.a + 2.0, 7.0);
            this.star(60.0, 173.0, 1.4 + 0.45 * var2, var6);
            this.star(41.0, 89.0, 0.76 + 0.47 * var4, var6);
            this.arc(60.0, 178.0, 52.0, 7.0, this.a * 2.0, 3.5, 1.15, var6);
            break;
         case 1:
            this.arc(58.0, 62.0, 48.0, 47.0, 2.0 * this.a, 3.4, 1.16, var6);
            this.arc(58.0, 62.0, 42.0, 41.0, Math.PI - 3.0 * this.a, -2.9, 0.95, 16751006);
            this.arc(58.0, 173.0, 54.0, 9.0, 3.0 * this.a, 3.9, 1.3, var6);
            this.spark(58.0, 171.0, 55.0, 10.0, var6, 0.3 + 0.5 * var4);
            this.star(61.0, 17.0, 1.5 - 0.55 * var4, var6);
            break;
         case 2:
            double var20 = 11.0 + 167.0 * this.t;
            this.spark(60.0, var20, 9.0, 33.0, 16719443, 1.35);
            this.star(60.0, var20, 1.21, var6);
            this.bolt(60.0, 16.0, 60.0, 167.0, 16718409, this.a, 3.8);

            for (int var26 = 0; var26 < 11; var26++) {
               double var28 = (var26 * 47 + this.t * 192.0) % 192.0;
               double var31 = 58.0 + 42.0 * Math.sin(var26 * 9.6 + this.a);

               for (int var33 = -4; var33 <= 4; var33++) {
                  this.spark(var31 + var33 * 0.35, var28 + var33 * 0.28, 1.4, 0.92, 16730508, 0.42);
               }
            }
            break;
         case 3:
            this.eye(46.0, 50.0, 0.85 + var2, 16716074);
            this.spark(80.0, 37.0, 47.0, 47.0, 8039167, 0.4 * var4);
            this.arc(79.0, 39.0, 39.0, 39.0, 2.0 * this.a, 1.8, 0.87, var6);
            this.star(92.0, 122.0, 0.94 * var2, var6);
            break;
         case 4:
            this.eye(43.0, 87.0, 0.96 + var2, var6);
            this.eye(73.0, 87.0, 1.12 + 0.84 * var2, var6);
            this.bolt(44.0, 87.0, 0.0, 70.0 + 19.0 * var4, var6, this.a, 5.0);
            this.bolt(74.0, 87.0, 120.0, 81.0 + 10.0 * var2, var6, this.a + 2.0, 5.0);
            this.star(43.0, 87.0, 0.9 + 0.42 * var4, var6);
            this.star(74.0, 87.0, 1.2 - 0.55 * var4, var6);
            break;
         case 5:
            for (int var19 = 0; var19 < 4; var19++) {
               double var23 = 39 + 14 * var19 + 6.0 * Math.sin(this.a + var19);
               this.spark(var23, 41.0, 10.0, 84.0, var6, 0.29 + 0.26 * Math.sin(this.a + var19));
               this.spark(var23, 110.0 - this.t * 100.0, 2.0, 34.0, 7667663, 0.67);
            }

            this.arc(60.0, 184.0, 41.0, 6.0, 2.0 * this.a, 3.3, 1.0, var6);
            this.star(55.0, 99.0, 0.63 + 0.4 * var4, 6750154);
            break;
         case 6:
            this.eye(53.0, 55.0, 1.1 + var4, var6);
            this.bolt(53.0, 55.0, 120.0, 21.0, var6, this.a, 7.0);
            this.bolt(51.0, 55.0, 0.0, 35.0, var6, this.a + 2.0, 7.0);
            this.bolt(57.0, 90.0, 59.0, 189.0, 16718609, this.a + 3.0, 5.0);
            this.spark(59.0, 144.0, 7.0, 55.0, var6, 0.44 + var2 * 0.5);
            this.star(59.0, 185.0, 1.1, var6);
            break;
         case 7:
            double var18 = this.t * 2.0 % 1.0;
            this.segment(3.0, 111.0, 90.0, 144.0, 1.0, var6, 1.1);
            this.star(3.0 + var18 * 87.0, 111.0 + var18 * 33.0, 1.32, var6);
            this.segment(3.0, 185.0, 79.0, 146.0, 1.0, var6, 1.0);
            this.star(3.0 + (1.0 - var18) * 76.0, 185.0 - (1.0 - var18) * 39.0, 1.15, var6);
            this.eye(53.0, 75.0, 0.83 + 0.66 * var4, var6);
            this.arc(60.0, 48.0, 55.0, 48.0, Math.PI + this.a, 1.7, 1.05, 2460415);
            break;
         case 8:
            for (int var17 = 0; var17 < 42; var17++) {
               double var8 = var17 / 42.0;
               double var27 = 160.0 - 140.0 * var8;
               double var30 = 57.0 + 43.0 * Math.sin(var8 * 5.7 + this.a * 2.0);
               int var14 = Math.cos(var8 * 5.7 + this.a * 2.0) > 0.0 ? 16730633 : 1031423;
               this.spark(var30, var27, 7.0, 7.0, var14, 0.29);
               this.spark(var30, var27, 1.5, 2.0, var14, 0.91);
            }

            this.arc(55.0, 112.0, 45.0, 26.0, (Math.PI / 2) + var4 * 0.66, 2.18, 1.65, 1161983);
            this.arc(63.0, 111.0, 43.0, 48.0, -1.1 - var2 * 0.45, 2.62, 1.6, 16734998);
            this.star(58.0, 174.0, 1.38, 16750090);
            break;
         case 9:
            this.bolt(101.0, 1.0, 47.0, 32.0, var6, this.a, 5.5);
            this.bolt(48.0, 32.0, 118.0, 97.0, var6, this.a + 3.0, 10.0);
            this.bolt(117.0, 94.0, 62.0, 191.0, var6, this.a + 1.0, 10.0);
            this.bolt(4.0, 72.0, 90.0, 151.0, var6, this.a + 2.0, 7.0);
            this.star(54.0, 33.0, 1.32 + 0.4 * var2, var6);
            this.spark(86.0, 119.0, 29.0, 47.0, var6, 0.35 * var4);
            break;
         case 10:
            double var7 = 0.5 - 0.5 * Math.cos(this.a * 2.0);
            this.segment(15.0, 84.0, 103.0, 78.0, 1.1, 16750363, 0.86);
            this.star(15.0 + var7 * 88.0, 84.0 - var7 * 6.0, 1.4, 16757796);
            this.arc(58.0, 103.0, 49.0, 40.0, 2.0 * this.a, 2.9, 1.2, var6);

            for (int var9 = 0; var9 < 11; var9++) {
               double var10 = (var9 * 17 + 95.0 * this.t) % 128.0;
               double var12 = 192.0 - (var9 * 27 + 192.0 * this.t) % 192.0;
               this.segment(var10, var12, var10 + 4.0, var12 - 7.0, 1.1, var6, 0.8);
            }
      }

      for (int var21 = 0; var21 < 34; var21++) {
         double var24 = (var21 * 0.618033989 + this.t * (1 + var21 % 2)) % 1.0;
         double var29 = 60.0 + Math.sin(4.12 * var21 + this.a) * 55.0;
         double var32 = 192.0 * (1.0 - var24);
         int var34 = var1 == 5 && var21 % 2 == 0 ? 16750378 : (var1 == 8 && var29 < 58.0 ? 1359871 : var6);
         double var15 = Math.sin(Math.PI * var24) * (0.5 + 0.5 * Math.cos(this.a * 4.0 + var21 * 2.77));
         if (var21 % 4 == 1) {
            this.star(var29, var32, var15 * 0.83, var34);
         } else {
            this.spark(var29, var32, 3.0, 4.0, var34, 0.85 * var15);
            this.spark(var29, var32, 1.0, 1.8, 16773077, var15 * 1.45);
         }
      }

      for (int var22 = 0; var22 < 2; var22++) {
         double var25 = (this.t * 2.0 + var22 * 0.5) % 1.0;
         this.star(3 + 114 * var22, 4.0 + 184.0 * (var22 == 0 ? var25 : 1.0 - var25), 0.89, var6);
         this.spark(3 + 114 * var22, 4.0 + 184.0 * (var22 == 0 ? var25 : 1.0 - var25), 3.6, 30.0, var6, 0.8);
      }
   }
}
