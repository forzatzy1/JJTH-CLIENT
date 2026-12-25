package dev.forzatzy.aurora;

final class Dial {
   static final int OPEN = 8;
   static final int STOP = 9;
   static final int PREV = 10;
   static final int NEXT = 11;
   static final int CLOSE = 12;
   static final int EDIT = 13;
   static final int NONE = -1;
   static final int INSIDE = -2;
   static final int[] direction = new int[]{7, 0, 1, 6, 2, 5, 4, 3};
   static final int[] slot = new int[]{1, 2, 4, 7, 6, 5, 3, 0};
   static final double STEP = Math.PI / 4;
   static final int SIZE = 2048;
   static final double[] xx = new double[8];
   static final double[] yy = new double[8];
   final double x;
   final double y;
   final double s;
   final boolean game;
   final boolean canStop;

   Dial(int var1, int var2, boolean var3, boolean var4) {
      this.x = var1 * 0.5;
      this.y = var2 * 0.5;
      this.s = Math.min(var1 / 956.0, var2 / 900.0);
      this.game = var3;
      this.canStop = var4 || var3;
   }

   static Garden.Rect box(double var0, double var2, double var4, double var6, double var8) {
      return new Garden.Rect(var0 - var4 * var8 / 2.0, var2 - var6 * var8 / 2.0, var4 * var8, var6 * var8);
   }

   Garden.Rect bounds(int var1) {
      if (var1 >= 0 && var1 < 8) {
         return box(this.x + xx[var1] * 245.0 * this.s, this.y + yy[var1] * 245.0 * this.s, 98.0, 98.0, this.s);
      } else {
         return switch (var1) {
            case 9 -> box(this.x - 232.0 * this.s, this.y + 406.0 * this.s, 132.0, 48.0, this.s);
            case 10, 11 -> box(this.x + (var1 == 10 ? -105 : 105) * this.s, this.y + 406.0 * this.s, 56.0, 56.0, this.s);
            case 12 -> box(this.x + 410.0 * this.s, this.y - 394.0 * this.s, 54.0, 54.0, this.s);
            case 13 -> box(this.x + 238.0 * this.s, this.y + 406.0 * this.s, 144.0, 48.0, this.s);
            default -> new Garden.Rect(0.0, 0.0, 0.0, 0.0);
         };
      }
   }

   int hit(double var1, double var3) {
      for (int var5 = 9; var5 <= 13; var5++) {
         if ((var5 != 13 || this.game) && (var5 != 9 || this.canStop) && this.bounds(var5).hit(var1, var3)) {
            return var5;
         }
      }

      double var13 = (var1 - this.x) / this.s;
      double var7 = (var3 - this.y) / this.s;
      double var9 = Math.hypot(var13, var7);
      if (var9 >= 148.0 && var9 <= 363.0) {
         int var11 = Math.floorMod((int)Math.floor(Math.atan2(var13, -var7) / (Math.PI / 4) + 0.5), 8);
         int var12 = slot[var11];
         if (var9 <= 346.0 && Math.abs(var13 * yy[var12] - var7 * xx[var12]) <= var9 * Math.sin(Math.PI / 8) - 1.5
            || Math.hypot(var13 - xx[var12] * 343.0, var7 - yy[var12] * 343.0) <= 21.0) {
            return var12;
         }
      }

      return !(var9 < 369.0)
            && (!(Math.abs(var13) < 145.0) || !(Math.abs(var7 - 406.0) < 30.0))
            && (!(Math.abs(var13) < 270.0) || !(Math.abs(var7 + 402.0) < 36.0))
         ? -1
         : -2;
   }

   static void art(Garden var0, int var1, int var2, int var3, int var4, double var5, double var7, double var9, int var11) {
      var0.out.quad(5, var1 * 2, var2 * 2, var3 * 2, var4 * 2, var5 - var3 * var9 / 2.0, var7 - var4 * var9 / 2.0, var3 * var9, 0.0, 0.0, var4 * var9, var11);
   }

   static void rim(Garden var0, double var1, double var3, double var5, int var7, int var8) {
      double var9 = -yy[var7];
      double var11 = xx[var7];
      var0.out
         .quad(
            5,
            (var8 == 0 ? 396 : 688) * 2,
            0,
            560,
            472,
            var1 - 140.0 * var9 * var5 + 365.0 * var11 * var5,
            var3 - 140.0 * var11 * var5 - 365.0 * var9 * var5,
            280.0 * var9 * var5,
            280.0 * var11 * var5,
            -236.0 * var11 * var5,
            236.0 * var9 * var5,
            -1
         );
   }

   static void model(Garden var0, int var1, double var2, double var4, double var6, double var8, double var10, boolean var12) {
      MenuMoves var13 = new MenuMoves(var1 < 0 ? 0 : var1, var1 < 0 ? 0.0 : var10, var12, var1 >= 0);
      double var14 = Math.min(var6 / (Math.max(12.42, var13.base) - var13.top), var8 / (Math.max(-var13.left, var13.right) * 2.0 + 0.1));
      var14 = Math.min(var14, var6 / (var1 != 20 && var1 != 22 && var1 != 13 && var1 != 15 ? 32.8 : 39.0));
      var13.draw(var0, var2, var4, var14, null);
   }

   void draw(Garden var1, int[] var2, int var3, int var4, int var5, boolean var6, Dial.Actors var7, double var8) {
      double var10 = Garden.ease(var8 / 0.19);
      double var12 = this.s * (0.958 + 0.042 * var10);
      double var14 = 0.5 + 0.5 * Math.sin(var1.theta * 6.0);
      var1.fill(0.0, 0.0, var1.w, var1.h, Garden.alpha(200745, 0.32 + 0.18 * var10));
      var1.out.quad(5, 0, 1860, 640, 168, 0.0, 0.0, var1.w, 0.0, 0.0, var1.h, -1);
      art(var1, 0, 0, 388, 388, this.x, this.y, var12 * 2.0, -1);

      for (int var16 = 0; var16 < 8; var16++) {
         boolean var17 = var4 == var16;
         double var18 = var17 ? 6.0 : 0.0;
         rim(var1, this.x + xx[var16] * var18 * var12, this.y + yy[var16] * var18 * var12, var12, var16, var17 ? 1 : 0);
      }

      art(var1, 0, 392, 300, 300, this.x, this.y, var12, -1);

      for (int var39 = 0; var39 < 8; var39++) {
         boolean var41 = var4 == var39;
         int var43 = var2[var3 * 8 + var39];
         double var19 = xx[var39];
         double var21 = yy[var39];
         double var23 = (var39 == 1 ? 245 : (var39 == 6 ? 239 : (var39 != 5 && var39 != 7 ? 247 : 237))) + (var41 ? 5 : 0);
         double var25 = this.x + var19 * (var23 - (var39 != 5 && var39 != 7 ? 0 : 7)) * var12;
         double var27 = this.y + var21 * var23 * var12;
         double var29 = var27 + 38.0 * var12;
         double var31 = this.game ? 0.0 : var39 * 0.236 + 0.42;
         if (var43 >= 0) {
            double var33 = (var41 ? 109 : 102) * var12;
            double var35 = 117.0 * var12;
            double var37 = (var1.t + var31) % Moves.wheelTime(var43);
            art(var1, 0, 832, 136, 24, var25, var29, 0.84 * var12, var41 ? -1 : -1426063361);
            if (var7 != null) {
               var7.avatar(var1, var43, var25, var29, var33, var35, var37, false);
            } else {
               model(var1, var43, var25, var29, var33, var35, var37, var6);
            }
         } else {
            art(var1, this.game ? 118 : 0, 706, 112, 112, var25, var27 - 14.0 * var12, var12 * 0.86, -1);
         }

         if (var43 < 0 && this.game) {
            art(var1, 244, 776, 155, 32, var25, var27 + 59.0 * var12, 0.9 * var12, -1);
         } else {
            double var48 = var39 != 0 && var39 != 2 ? 0.91 : 0.85;
            Moves.label(Frost.move[Moves.labelIndex(var43 < 0 ? 23 : var43)], var1, var25, var27 + 59.0 * var12, var12 * var48, var41 ? -1 : -2035713, var43);
         }

         double var49 = var41 ? 348.0 : 343.0;
         art(var1, 310 + 48 * var39, var41 ? 526 : 476, 44, 44, this.x + var19 * var49 * var12, this.y + var21 * var49 * var12, var12, -1);
      }

      int var40 = var4 >= 0 && var4 < 8 ? var2[var3 * 8 + var4] : var5;
      boolean var42 = var4 >= 0 && var4 < 8;
      double var44 = var40 < 0 ? 0.0 : (var1.t + (var42 && !this.game ? var4 * 0.236 + 0.42 : 0.0)) % Moves.wheelTime(var40);
      if (var42 && var40 < 0) {
         art(var1, this.game ? 118 : 0, 706, 112, 112, this.x, this.y - 22.0 * var12, 1.16 * var12, -1);
      } else if (var7 != null) {
         var7.avatar(var1, var40, this.x, this.y + 56.0 * var12, var12 * 164.0, var12 * 183.0, var44, true);
      } else {
         model(var1, var40, this.x, this.y + 56.0 * var12, var12 * 164.0, var12 * 183.0, var44, var6);
      }

      if (var40 >= 0 || var42 && !this.game) {
         Moves.label(Frost.move[Moves.labelIndex(var40 < 0 ? 23 : var40)], var1, this.x, this.y + 89.0 * var12, 1.13 * var12, -5245185, var40);
      } else {
         art(var1, var42 ? 244 : 410, 776, var42 ? 155 : 212, 32, this.x, this.y + 89.0 * var12, var12, -1);
      }

      if (var42) {
         double var20 = xx[var4];
         double var22 = yy[var4];
         var1.glint(this.x + var20 * 148.0 * var12, this.y + var22 * 148.0 * var12, (16.0 + 8.0 * var14) * var12, 0.95);
      }

      art(var1, 306, 394, 576, 76, this.x, this.y - 403.0 * this.s, this.s, -1);
      art(var1, 310 + var3 * 164, 577, 160, 52, this.x, this.y + 406.0 * this.s, this.s, -1);

      for (int var45 = 9; var45 <= 13; var45++) {
         if ((var45 != 13 || this.game) && (var45 != 9 || this.canStop)) {
            Garden.Rect var46 = this.bounds(var45);
            double var47 = var46.x() + var46.w() / 2.0;
            double var24 = var46.y() + var46.h() / 2.0;
            int var26 = var4 == var45 ? 1 : 0;
            if (var45 == 10 || var45 == 11) {
               art(var1, 310 + (var45 - 10) * 60, 641 + var26 * 60, 56, 56, var47, var24, this.s, -1);
            } else if (var45 == 12) {
               art(var1, 750, 641 + var26 * 60, 54, 54, var47, var24, this.s, -1);
            } else if (var45 == 9) {
               art(var1, 431, 641 + var26 * 60, 132, 48, var47, var24, this.s, -1);
            } else {
               art(var1, 572, 641 + var26 * 60, 144, 48, var47, var24, this.s, -1);
            }
         }
      }
   }

   static {
      for (int var0 = 0; var0 < 8; var0++) {
         xx[var0] = Math.sin(direction[var0] * (Math.PI / 4));
         yy[var0] = -Math.cos(direction[var0] * (Math.PI / 4));
      }
   }

   interface Actors {
      void avatar(Garden var1, int var2, double var3, double var5, double var7, double var9, double var11, boolean var13);
   }
}
