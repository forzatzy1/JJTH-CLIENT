package dev.forzatzy.aurora;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;

final class Model {
   final Model.Geometry[] geometry = new Model.Geometry[20];
   final Model.Track[] tracks;
   final int[] colors;
   final float[] glow;
   final int item;
   final float offset;

   static InputStream asset(String var0) {
      return new BufferedInputStream(Objects.requireNonNull(Model.class.getResourceAsStream("/assets/jjth/orbit/" + var0), var0));
   }

   Model(int var1) {
      this.item = var1;

      try {
         try (DataInputStream var2 = new DataInputStream(asset(var1 + ".mesh"))) {
            int var3 = var2.readUnsignedByte();
            int var4 = var2.readUnsignedByte();
            int var5 = var2.readUnsignedByte();
            this.colors = new int[var3];
            this.glow = new float[var3];
            this.tracks = new Model.Track[var4];

            for (int var6 = 0; var6 < var3; var6++) {
               int var7 = var2.readInt();
               this.colors[var6] = var7 >>> 8;
               this.glow[var6] = (var7 & 0xFF) / 255.0F;
            }

            for (int var11 = 0; var11 < var5; var11++) {
               int var14 = var2.readUnsignedByte();
               this.geometry[var14] = new Model.Geometry(var2);
               this.finish(this.geometry[var14], var14);
            }

            for (int var12 = 0; var12 < var4; var12++) {
               int var15 = var2.readUnsignedByte();
               this.tracks[var12] = new Model.Track(var2, this.geometry[var15] != null ? this.geometry[var15] : this.geometry[2]);
            }

            if (var2.read() != -1) {
               throw new IOException("extra data");
            }

            float var13 = Float.POSITIVE_INFINITY;

            for (int var16 = 2; var16 < this.geometry[1].pt.length; var16 += 3) {
               var13 = Math.min(var13, 5.0F + this.geometry[1].pt[var16] + this.tracks[0].values[2]);
            }

            this.offset = Math.max(0.0F, 2.31F - var13);
         }
      } catch (IOException var10) {
         throw new UncheckedIOException(var10);
      }
   }

   private static float power8(float var0) {
      var0 *= var0;
      var0 *= var0;
      return var0 * var0;
   }

   private static int pack(float var0, float var1, float var2) {
      return Math.clamp((long)((int)var0), 0, 255) << 16 | Math.clamp((long)((int)var1), 0, 255) << 8 | Math.clamp((long)((int)var2), 0, 255);
   }

   private void finish(Model.Geometry var1, int var2) {
      for (int var3 = 0; var3 < var1.mat.length; var3++) {
         int var4 = 3 * var3;
         int var5 = var1.mat[var3];
         int var6 = this.colors[var5];
         float var7 = var1.normal[var4];
         float var8 = var1.normal[var4 + 1];
         float var9 = var1.normal[var4 + 2];
         float var10 = this.glow[var5];
         if (var9 < 0.0F) {
            var7 = -var7;
            var8 = -var8;
            var9 = -var9;
         }

         float var11 = Math.max(0.0F, -0.408F * var7 + 0.742F * var8 + 0.531F * var9);
         float var12 = Math.max(0.0F, 0.77F * var7 - 0.45F * var8 + 0.45F * var9);
         float var13 = power8(Math.max(0.0F, -0.376F * var7 + 0.497F * var8 + 0.78F * var9));
         float var14 = power8(Math.max(0.0F, 0.802F * var7 + 0.14F * var8 + 0.58F * var9));
         float var15 = 0.58F + 0.56F * var11 + 0.23F * var12;
         var15 += (1.12F - var15) * var10;
         if (var2 != 1 && var2 != 18) {
            var15 = Math.max(1.055F, var15);
         }

         float var16 = (var13 * var13 * 70.0F + var14 * 74.0F) * (1.0F - 0.54F * var10);
         float var17 = var6 >>> 16;
         float var18 = var6 >>> 8 & 0xFF;
         float var19 = var6 & 0xFF;
         float var20 = Math.min(1.0F, (var17 + var18 + var19) / 290.0F);
         var16 *= 0.4F + 0.6F * var20;
         var1.base[var3] = pack(var17 * var15 + var16, var18 * var15 + var16 * 0.945F, var19 * (var15 + 0.065F * (1.0F - var11)) + var16 * 1.06F);
         var1.gleam[var3] = (int)(12.0F + var20 * 38.0F + var10 * 36.0F);
      }
   }

   private static int accent(int var0, float var1) {
      return var1 < 1.0F ? var0 : pack((var0 >>> 16) + var1, (var0 >>> 8 & 0xFF) + var1, (var0 & 0xFF) + var1);
   }

   private static float value(float[] var0, int var1, int var2, float var3) {
      return var0[var1] + var3 * (var0[var2] - var0[var1]);
   }

   void draw(Model.Output var1, Model.Pose var2, double var3) {
      boolean var5 = var3 < 0.0 || !Double.isFinite(var3);
      float var6 = var5 ? 0.0F : (float)(var3 % 6.0 * 10.0);
      int var7 = Math.min(59, (int)var6);
      float var8 = var6 - var7;
      float var9 = var6 * 0.10471976F;
      float var10 = var5 ? -100.0F : (var6 + this.item * 3.1F) % 30.0F * 1.34F - 20.0F;
      float var11 = var2.c;
      float var12 = var2.s;

      for (int var13 = 0; var13 < this.tracks.length; var13++) {
         Model.Track var14 = this.tracks[var13];
         Model.Geometry var15 = var14.part;
         float[] var16 = var14.values;
         float[] var17 = var15.pt;
         float[] var18 = var15.rotated;
         float[] var19 = var15.normal;
         float[] var20 = var15.flash;
         int var21 = var16.length == 5 ? 0 : var7 * 5;
         int var22 = var16.length == 5 ? 0 : var21 + 5;
         float var23 = value(var16, var21, var22, var8);
         float var24 = value(var16, var21 + 1, var22 + 1, var8);
         float var25 = value(var16, var21 + 2, var22 + 2, var8);
         float var26 = value(var16, var21 + 3, var22 + 3, var8);
         float var27 = var16[var21 + 4] + var8 * (float)Math.IEEEremainder(var16[var22 + 4] - var16[var21 + 4], Math.PI * 2);
         boolean var28 = var15 == this.geometry[19];
         if (var28) {
            if (var5) {
               continue;
            }

            float var29 = (float)Math.cos(var9 * 2.0F + var27);
            var26 *= 0.065F + power8(Math.max(0.0F, var29));
            var27 = 0.16F + 0.29F * (float)Math.sin(var9 * 2.0F + var27);
         }

         if (!(var26 < 0.044F)) {
            float var43 = (float)Math.cos(var27);
            float var30 = (float)Math.sin(var27);

            for (int var31 = 0; var31 < var17.length; var31 += 3) {
               float var32 = var23 + var26 * (var43 * var17[var31] - var30 * var17[var31 + 1]);
               float var33 = 6.0F - var24 - var26 * (var30 * var17[var31] + var43 * var17[var31 + 1]);
               float var34 = 5.0F + this.offset + var25 + var26 * var17[var31 + 2] - 2.3F;
               var18[var31] = var32;
               var18[var31 + 1] = var11 * var33 - var12 * var34;
               var18[var31 + 2] = var2.depth + 2.3F + var11 * var34 + var12 * Math.max(0.0F, var33);
               float var35 = 0.64F * var32 + 0.768F * (6.0F - var33) + 0.12F * var34 - var10;
               float var36 = Math.max(0.0F, 1.0F - 0.54F * Math.abs(var35));
               float var37 = Math.max(0.0F, 1.0F - 1.42F * Math.abs(var35 + 2.56F));
               var20[var31] = var36 * var36 + 0.34F * var37 * var37;
            }

            for (int var44 = 0; var44 < var15.mat.length; var44++) {
               int var45 = var44 * 3;
               int var46 = var15.idx[var45];
               int var47 = var15.idx[var45 + 1];
               int var48 = var15.idx[var45 + 2];
               float var49 = var43 * var19[var45] - var30 * var19[var45 + 1];
               float var50 = -var30 * var19[var45] - var43 * var19[var45 + 1];
               float var38 = var19[var45 + 2];
               float var39 = var50 * var11 - var38 * var12;
               float var40 = var50 * var12 + var38 * var11;
               int var41 = var15.base[var44];
               int var42 = var15.gleam[var44];
               var1.gradient(
                  var18[var46],
                  var18[var46 + 1],
                  var18[var46 + 2],
                  var18[var47],
                  var18[var47 + 1],
                  var18[var47 + 2],
                  var18[var48],
                  var18[var48 + 1],
                  var18[var48 + 2],
                  accent(var41, var20[var46] * var42),
                  accent(var41, var20[var47] * var42),
                  accent(var41, var20[var48] * var42),
                  var49,
                  var39,
                  var40
               );
            }
         }
      }
   }

   static final class Geometry {
      final float[] pt;
      final float[] normal;
      final float[] rotated;
      final float[] flash;
      final int[] idx;
      final int[] mat;
      final int[] base;
      final int[] gleam;

      Geometry(DataInputStream var1) throws IOException {
         int var2 = var1.readUnsignedShort();
         int var3 = var1.readUnsignedShort();
         this.pt = new float[var2 * 3];
         this.normal = new float[var3 * 3];
         this.rotated = new float[var2 * 3];
         this.flash = new float[var2 * 3];
         this.idx = new int[var3 * 3];
         this.mat = new int[var3];
         this.base = new int[var3];
         this.gleam = new int[var3];

         for (int var4 = 0; var4 < this.pt.length; var4++) {
            this.pt[var4] = var1.readShort() / 256.0F;
         }

         for (int var19 = 0; var19 < this.idx.length; var19++) {
            this.idx[var19] = 3 * var1.readUnsignedShort();
         }

         for (int var20 = 0; var20 < var3; var20++) {
            this.mat[var20] = var1.readUnsignedByte();
            int var5 = 3 * var20;
            int var6 = this.idx[var5];
            int var7 = this.idx[var5 + 1];
            int var8 = this.idx[var5 + 2];
            float var9 = this.pt[var7] - this.pt[var6];
            float var10 = this.pt[var7 + 1] - this.pt[var6 + 1];
            float var11 = this.pt[var7 + 2] - this.pt[var6 + 2];
            float var12 = this.pt[var8] - this.pt[var6];
            float var13 = this.pt[var8 + 1] - this.pt[var6 + 1];
            float var14 = this.pt[var8 + 2] - this.pt[var6 + 2];
            float var15 = var10 * var14 - var11 * var13;
            float var16 = var11 * var12 - var9 * var14;
            float var17 = var9 * var13 - var10 * var12;
            float var18 = 1.0F / (float)Math.sqrt(Math.max(1.0E-20F, var15 * var15 + var16 * var16 + var17 * var17));
            this.normal[var5] = var15 * var18;
            this.normal[var5 + 1] = var16 * var18;
            this.normal[var5 + 2] = var17 * var18;
         }
      }
   }

   interface Output {
      void triangle(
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
      );

      default void gradient(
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
         this.triangle(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var13, var14, var15);
      }
   }

   record Pose(float depth, float c, float s) {
      static Model.Pose fit(boolean var0, boolean var1, boolean var2, float var3, boolean var4) {
         var2 = false;
         double var5 = var2 ? 0.155 + 0.45 * Math.clamp(var3, 0.0F, 1.0F) + (var4 ? 0.135 : 0.0) : 0.0;
         return new Model.Pose(var1 ? 1.9F : (var2 ? (var0 ? 1.65F : 0.8F) : (var0 ? 0.81F : 0.0F)), (float)Math.cos(var5), (float)Math.sin(var5));
      }
   }

   static final class Track {
      final float[] values;
      final Model.Geometry part;

      Track(DataInputStream var1, Model.Geometry var2) throws IOException {
         this.part = Objects.requireNonNull(var2);
         int var3 = var1.readUnsignedByte();
         if (var3 != 1 && var3 != 61) {
            throw new IOException("Expected constant or 60-frame curve");
         } else {
            this.values = new float[var3 * 5];

            for (int var4 = 0; var4 < this.values.length; var4++) {
               this.values[var4] = var1.readShort() / (var4 % 5 < 3 ? 512.0F : 4096.0F);
            }
         }
      }
   }
}
