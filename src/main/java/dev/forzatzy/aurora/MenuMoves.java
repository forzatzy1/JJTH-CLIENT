package dev.forzatzy.aurora;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;

final class MenuMoves {
   static final String[] labels = Names.dances(new String[]{"Wave", "Dance", "Dab", "Cheer", "Salute", "Float", "Bow", "Shuffle"});
   private static final float[][][] clips = new float[23][][];
   private static final boolean[] loops = new boolean[23];
   final ArrayList<MenuMoves.Part> parts = new ArrayList<>(6);
   final MenuMoves.Rotation root;
   final MenuMoves.V shift;
   final MenuMoves.Rotation view;
   double top = 0.0;
   double base = 0.0;
   double left = 0.0;
   double right = 0.0;

   private static void read(String var0, int var1, int var2) {
      try {
         try (DataInputStream var3 = new DataInputStream(new BufferedInputStream(MenuMoves.class.getResourceAsStream(var0)))) {
            for (int var4 = var1; var4 < var2; var4++) {
               loops[var4] = var3.readBoolean();
               int var5 = var3.readInt();
               if (var5 < 2 || var5 > 600) {
                  throw new IOException("Unexpected frame count");
               }

               clips[var4] = new float[var5][21];

               for (float[] var9 : clips[var4]) {
                  for (int var10 = 0; var10 < var9.length; var10++) {
                     var9[var10] = var3.readFloat();
                  }
               }
            }
         }
      } catch (IOException var13) {
         throw new UncheckedIOException(var13);
      }
   }

   static double duration(int var0) {
      int var1 = clips[var0].length - 1;
      return (loops[var0] ? (119 + var1) / var1 * var1 : var1) / 20.0;
   }

   static double[] sample(int var0, double var1, boolean var3) {
      float[][] var4 = clips[var0];
      int var5 = var4.length - 1;
      double var6 = var1 * 20.0;
      if (var3 || loops[var0]) {
         var6 %= var5;
      }

      var6 = Math.clamp(var6, 0.0, (double)var5);
      int var8 = Math.min(var5 - 1, (int)var6);
      double[] var9 = new double[21];
      double var10 = var3 ? 1.0 : Garden.ease(var1 / 0.16) * Garden.ease((duration(var0) - var1) / 0.16);

      for (int var12 = 0; var12 < 21; var12++) {
         double var13 = var4[var8][var12] + (var6 - var8) * (var4[var8 + 1][var12] - var4[var8][var12]);
         if (var12 >= 3) {
            var13 = Math.toRadians(Math.IEEEremainder(var13, 360.0));
         }

         var9[var12] = var13 * var10;
      }

      return var9;
   }

   MenuMoves(int var1, double var2, boolean var4, boolean var5) {
      double[] var6 = sample(var1, var2, var5);
      this.shift = new MenuMoves.V(var6[0], -var6[1], var6[2]);
      this.root = new MenuMoves.Rotation(var6, 3);
      this.view = new MenuMoves.Rotation(0.125, -0.145, 0.0);
      MenuMoves.Rotation var7 = new MenuMoves.Rotation(0.0, 0.0, 0.0);
      this.add(new MenuMoves.V(0.0, -12.0, 0.0), var7, 8, 12, 4, 6.0, 16, 16, 16, 32);
      this.add(new MenuMoves.V(0.0, -12.0, 0.0), new MenuMoves.Rotation(var6, 6), 8, 8, 8, -4.0, 0, 0, 32, 0);
      int var8 = var4 ? 3 : 4;
      this.add(new MenuMoves.V(-4.0 - var8 * 0.5, -10.0, 0.0), new MenuMoves.Rotation(var6, 9), var8, 12, 4, 4.0, 40, 16, 40, 32);
      this.add(new MenuMoves.V(4.0 + var8 * 0.5, -10.0, 0.0), new MenuMoves.Rotation(var6, 12), var8, 12, 4, 4.0, 32, 48, 48, 48);
      this.add(new MenuMoves.V(-1.95, 0.0, 0.0), new MenuMoves.Rotation(var6, 15), 4, 12, 4, 6.0, 0, 16, 0, 32);
      this.add(new MenuMoves.V(1.95, 0.0, 0.0), new MenuMoves.Rotation(var6, 18), 4, 12, 4, 6.0, 16, 48, 0, 48);
      this.parts.sort(Comparator.comparingDouble(MenuMoves.Part::z).reversed());
   }

   MenuMoves.V project(MenuMoves.V var1, MenuMoves.Rotation var2, MenuMoves.V var3) {
      return this.view.apply(this.root.apply(var1.add(var2.apply(var3))).add(this.shift));
   }

   void add(MenuMoves.V var1, MenuMoves.Rotation var2, int var3, int var4, int var5, double var6, int var8, int var9, int var10, int var11) {
      double var12 = this.project(var1, var2, new MenuMoves.V(0.0, var6, 0.0)).z;
      MenuMoves.Part var14 = new MenuMoves.Part(var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12);
      this.parts.add(var14);

      for (int var15 = 0; var15 < 8; var15++) {
         MenuMoves.V var16 = this.corner(var14, var15, var4 == 8 ? 0.88 : 0.42);
         this.top = Math.min(this.top, var16.y);
         this.base = Math.max(this.base, var16.y);
         this.left = Math.min(this.left, var16.x);
         this.right = Math.max(this.right, var16.x);
      }
   }

   MenuMoves.V corner(MenuMoves.Part var1, int var2, double var3) {
      return this.project(
         var1.pivot,
         var1.rot,
         new MenuMoves.V(
            ((var2 & 1) - 0.5) * (var1.w + var3), var1.center + ((var2 >> 1 & 1) - 0.5) * (var1.h + var3), ((var2 >> 2) - 0.5) * (var1.depth + var3)
         )
      );
   }

   void box(Runner var1, MenuMoves.Part var2, boolean var3) {
      double var4 = var3 ? (var2.h == 8 ? 0.88 : 0.42) : 0.0;
      Runner.P[] var6 = new Runner.P[8];

      for (int var7 = 0; var7 < 8; var7++) {
         MenuMoves.V var8 = this.corner(var2, var7, var4);
         var6[var7] = new Runner.P(var8.x, var8.y, var8.z);
      }

      int var12 = var3 ? var2.coatU : var2.u;
      int var13 = var3 ? var2.coatV : var2.v;
      int var9 = var2.depth;
      int var10 = var2.w;
      int var11 = var2.h;
      var1.plane(var6, 0, 1, 2, var12 + var9, var13 + var9, var10, var11, -1033);
      var1.plane(var6, 4, 0, 6, var12, var13 + var9, var9, var11, -1909534);
      var1.plane(var6, 1, 5, 3, var12 + var9 + var10, var13 + var9, var9, var11, -4474423);
      var1.plane(var6, 5, 4, 7, var12 + 2 * var9 + var10, var13 + var9, var10, var11, -2698280);
      var1.plane(var6, 4, 5, 0, var12 + var9, var13, var10, var9, -1);
      var1.plane(var6, 2, 3, 6, var12 + var9 + var10, var13, var10, var9, -5460288);
   }

   void draw(Garden var1, double var2, double var4, double var6, String var8) {
      double var9 = Math.max(12.42, this.base);
      double var11 = var4 - var6 * var9;
      double var13 = Math.max(0.0, var9 - this.base);
      var1.rect(0, 798, 96, 32, var2 - 9.0 * var6, var4 - var6 * 1.5, var6 * 18.0, var6 * 3.6, Garden.alpha(2439281, Math.max(0.12, 0.69 - var13 * 0.024)));
      Runner var15 = new Runner(var1, var2, var11, var6);

      for (MenuMoves.Part var17 : this.parts) {
         this.box(var15, var17, false);
         this.box(var15, var17, true);
      }

      if (var8 != null) {
         var1.caption(var8, var2, var11 + var6 * (Math.min(-20.9, this.top) - 2.76), var6 * 0.403);
      }
   }

   static {
      read("/assets/jjth/textures/garden/gestures.bin", 0, 8);
      read("/assets/jjth/motion.bin", 8, 23);
   }

   record Part(MenuMoves.V pivot, MenuMoves.Rotation rot, int w, int h, int depth, double center, int u, int v, int coatU, int coatV, double z) {
   }

   static final class Rotation {
      final double xx;
      final double xy;
      final double xz;
      final double yx;
      final double yy;
      final double yz;
      final double zx;
      final double zy;
      final double zz;

      Rotation(double var1, double var3, double var5) {
         double var7 = Math.cos(var1);
         double var9 = Math.sin(var1);
         double var11 = Math.cos(var3);
         double var13 = Math.sin(var3);
         double var15 = Math.cos(var5);
         double var17 = Math.sin(var5);
         this.xx = var11 * var15;
         this.xy = var13 * var9 * var15 - var7 * var17;
         this.xz = var13 * var7 * var15 + var9 * var17;
         this.yx = var11 * var17;
         this.yy = var13 * var9 * var17 + var7 * var15;
         this.yz = var13 * var7 * var17 - var9 * var15;
         this.zx = -var13;
         this.zy = var11 * var9;
         this.zz = var11 * var7;
      }

      Rotation(double[] var1, int var2) {
         this(var1[var2], var1[var2 + 1], var1[var2 + 2]);
      }

      MenuMoves.V apply(MenuMoves.V var1) {
         return new MenuMoves.V(
            this.xx * var1.x + this.xy * var1.y + this.xz * var1.z,
            this.yx * var1.x + this.yy * var1.y + this.yz * var1.z,
            this.zx * var1.x + this.zy * var1.y + this.zz * var1.z
         );
      }
   }

   record V(double x, double y, double z) {
      MenuMoves.V add(MenuMoves.V var1) {
         return new MenuMoves.V(this.x + var1.x, this.y + var1.y, this.z + var1.z);
      }
   }
}
