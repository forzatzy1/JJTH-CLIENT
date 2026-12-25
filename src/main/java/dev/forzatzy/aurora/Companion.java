package dev.forzatzy.aurora;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

final class Companion {
   static final String[] names = new String[]{"Sunny Chick", "Echo Guardian", "Biscuit Puppy", "Ripple Wisp", "Sakura Fairy", "Onyx Dragon"};
   static final Companion[] pets = new Companion[16];
   final int id;
   final Companion.Node[] nodes;
   final float[] origin = new float[12];

   static Companion get(int var0) {
      if (pets[var0] == null) {
         pets[var0] = new Companion(var0);
      }

      return pets[var0];
   }

   Companion(int var1) {
      this.id = var1;

      try {
         try (DataInputStream var2 = new DataInputStream(
               new BufferedInputStream(Objects.requireNonNull(Companion.class.getResourceAsStream("/assets/jjth/companions/pet" + var1 + ".dat")))
            )) {
            if (var2.readInt() != 1246774577) {
               throw new IOException("Bad companion data");
            }

            this.nodes = new Companion.Node[var2.readUnsignedByte()];

            for (int var3 = 0; var3 < this.nodes.length; var3++) {
               this.nodes[var3] = new Companion.Node(var2);
            }

            if (var2.read() != -1) {
               throw new IOException("Bad companion length");
            }
         }
      } catch (IOException var7) {
         throw new UncheckedIOException(var7);
      }
   }

   void draw(Companion.Surface var1, PetFollow.Frame var2) {
      float var3 = var2.time();
      float var4 = var2.scale();
      float var5 = var2.turn();
      float var6 = var2.bank();
      float var7 = (float)Math.cos(var5);
      float var8 = (float)Math.sin(var5);
      float var9 = (float)Math.cos(var6);
      float var10 = (float)Math.sin(var6);
      float[] var11 = this.origin;
      var11[0] = var4 * var7 * var9;
      var11[1] = -var4 * var7 * var10;
      var11[2] = var8 * var4;
      var11[3] = var2.x();
      var11[4] = -var4 * var10;
      var11[5] = -var4 * var9;
      var11[6] = 0.0F;
      var11[7] = 1.501F - var2.lift();
      var11[8] = var4 * var8 * var9;
      var11[9] = -var4 * var8 * var10;
      var11[10] = -var4 * var7;
      var11[11] = var2.back();
      float var12 = var3 % 6.0F * 30.0F;
      int var13 = Math.clamp((long)((int)var12), 0, 179);

      for (Companion.Node var17 : this.nodes) {
         var17.sample(var13, var12 - var13, var2.walk(), var2.step(), this.id, var17.parent < 0 ? this.origin : this.nodes[var17.parent].mat);
         var17.paint(var1);
      }

      Spirit.render(this, var1, var2);
   }

   static final class Node {
      final int parent;
      final int gait;
      final String name;
      final float[] keys = new float[1810];
      final float[] mat = new float[12];
      final float[] local = new float[12];
      final float[] pose = new float[10];
      final float[] points;
      final float[] world;
      final float[] normals;
      final int[] face;
      final int[] swatch;

      Node(DataInputStream var1) throws IOException {
         this.parent = var1.readByte();
         this.name = var1.readUTF();
         int var2 = this.name.endsWith(".L") ? 1 : -1;
         this.gait = !this.name.startsWith("Foot") && !this.name.startsWith("FrontPaw") ? (this.name.startsWith("BackPaw") ? -var2 : 0) : var2;
         this.channels(var1, 0, 3);
         this.channels(var1, 3, 4);
         this.channels(var1, 7, 3);
         int var3 = var1.readUnsignedShort();
         int var4 = var1.readUnsignedShort();
         this.points = new float[3 * var3];
         this.world = new float[3 * var3];
         this.face = new int[4 * var4];
         this.swatch = new int[var4];
         this.normals = new float[3 * var4];

         for (int var5 = 0; var5 < this.points.length; var5++) {
            this.points[var5] = var1.readShort() / 8192.0F;
         }

         for (int var19 = 0; var19 < this.face.length; var19++) {
            this.face[var19] = 3 * var1.readUnsignedShort();
         }

         for (int var20 = 0; var20 < var4; var20++) {
            this.swatch[var20] = var1.readInt();
            int var6 = this.face[var20 * 4];
            int var7 = this.face[var20 * 4 + 1];
            int var8 = this.face[var20 * 4 + 2];
            float var9 = this.points[var7] - this.points[var6];
            float var10 = this.points[var7 + 1] - this.points[var6 + 1];
            float var11 = this.points[var7 + 2] - this.points[var6 + 2];
            float var12 = this.points[var8] - this.points[var6];
            float var13 = this.points[var8 + 1] - this.points[var6 + 1];
            float var14 = this.points[var8 + 2] - this.points[var6 + 2];
            float var15 = var10 * var14 - var11 * var13;
            float var16 = var11 * var12 - var9 * var14;
            float var17 = var9 * var13 - var10 * var12;
            float var18 = 1.0F / (float)Math.sqrt(var15 * var15 + var16 * var16 + var17 * var17);
            this.normals[3 * var20] = var15 * var18;
            this.normals[3 * var20 + 1] = var16 * var18;
            this.normals[3 * var20 + 2] = var17 * var18;
         }
      }

      void channels(DataInputStream var1, int var2, int var3) throws IOException {
         int var4 = var1.readUnsignedByte();
         if (var4 != 181 && var4 != 1) {
            throw new IOException("Invalid pet track");
         } else {
            for (int var5 = var2; var5 < var2 + var3; var5++) {
               short var6 = 0;

               for (int var7 = 0; var7 < 181; var7++) {
                  if (var7 < var4) {
                     var6 += var1.readShort();
                  }

                  this.keys[var7 * 10 + var5] = var6 / 8192.0F;
               }
            }
         }
      }

      void sample(int var1, float var2, float var3, float var4, int var5, float[] var6) {
         int var7 = var1 * 10;

         for (int var8 = 0; var8 < 10; var8++) {
            this.pose[var8] = this.keys[var7 + var8] + (this.keys[var7 + 10 + var8] - this.keys[var7 + var8]) * var2;
         }

         if (this.gait != 0 && var3 > 0.0F) {
            float var22 = Math.max(0.0F, this.gait * (float)Math.sin(var4));
            float var9 = this.gait * (float)Math.cos(var4);
            this.pose[1] = this.pose[1] + var3 * (0.045F * var22 + 0.008F);
            this.pose[2] = this.pose[2] + var3 * var9 * (var5 == 0 ? 0.052F : 0.043F);
            float var10 = var3 * var9 * (var5 == 0 ? 0.084F : 0.172F);
            if (var5 == 2 && this.name.equals("FrontPaw.L")) {
               this.pose[3] = this.pose[3] * (1.0F - var3 * 0.94F);
               this.pose[6] = this.pose[6] + (1.0F - this.pose[6]) * var3;
            }

            float var11 = (float)Math.sin(var10);
            float var12 = (float)Math.cos(var10);
            float var13 = this.pose[3];
            float var14 = this.pose[4];
            float var15 = this.pose[5];
            float var16 = this.pose[6];
            this.pose[3] = var13 * var12 + var11 * var16;
            this.pose[4] = var14 * var12 - var11 * var15;
            this.pose[5] = var15 * var12 + var11 * var14;
            this.pose[6] = var16 * var12 - var11 * var13;
         } else if (this.name.equals("Body") && var3 > 0.0F) {
            this.pose[1] = this.pose[1] + var3 * 0.019F * Math.abs((float)Math.sin(var4));
            this.pose[5] = this.pose[5] + var3 * (float)Math.cos(var4) * 0.027F;
         } else if (var5 == 1 && this.name.startsWith("Arm.")) {
            this.pose[3] = this.pose[3] + (this.name.endsWith(".L") ? -0.19F : 0.19F) * var3 * (float)Math.cos(var4);
         } else if (var5 == 0 && this.name.equals("Bounce")) {
            this.pose[1] = Math.max(0.089F, this.pose[1]) + 0.035F * var3 * Math.abs((float)Math.sin(var4));
         }

         float var23 = this.pose[3];
         float var24 = this.pose[4];
         float var25 = this.pose[5];
         float var26 = this.pose[6];
         float var27 = this.pose[7];
         float var28 = this.pose[8];
         float var29 = this.pose[9];
         float var30 = 2.0F / (var23 * var23 + var24 * var24 + var25 * var25 + var26 * var26);
         float[] var31 = this.local;
         var31[0] = (1.0F - var30 * (var24 * var24 + var25 * var25)) * var27;
         var31[1] = var30 * (var23 * var24 - var25 * var26) * var28;
         var31[2] = var30 * (var23 * var25 + var24 * var26) * var29;
         var31[3] = this.pose[0];
         var31[4] = var30 * (var23 * var24 + var25 * var26) * var27;
         var31[5] = (1.0F - var30 * (var23 * var23 + var25 * var25)) * var28;
         var31[6] = var30 * (var24 * var25 - var23 * var26) * var29;
         var31[7] = this.pose[1];
         var31[8] = var30 * (var23 * var25 - var24 * var26) * var27;
         var31[9] = var30 * (var24 * var25 + var23 * var26) * var28;
         var31[10] = (1.0F - var30 * (var23 * var23 + var24 * var24)) * var29;
         var31[11] = this.pose[2];

         for (int var17 = 0; var17 < 12; var17 += 4) {
            float var18 = var6[var17];
            float var19 = var6[var17 + 1];
            float var20 = var6[var17 + 2];

            for (int var21 = 0; var21 < 4; var21++) {
               this.mat[var17 + var21] = var18 * var31[var21] + var19 * var31[4 + var21] + var20 * var31[8 + var21] + (var21 == 3 ? var6[var17 + 3] : 0.0F);
            }
         }
      }

      static int ch(int var0, float var1, float var2) {
         return Math.min(255, Math.max(0, (int)((var0 & 0xFF) * var1 + var2 + 0.5F)));
      }

      void paint(Companion.Surface var1) {
         float[] var2 = this.mat;
         float[] var3 = this.points;
         float[] var4 = this.world;
         if (!(Math.abs(var2[0]) + Math.abs(var2[4]) + Math.abs(var2[8]) < 0.014F)
            && !(Math.abs(var2[1]) + Math.abs(var2[5]) + Math.abs(var2[9]) < 0.014F)
            && !(Math.abs(var2[2]) + Math.abs(var2[6]) + Math.abs(var2[10]) < 0.014F)) {
            for (int var5 = 0; var5 < var3.length; var5 += 3) {
               float var6 = var3[var5];
               float var7 = var3[var5 + 1];
               float var8 = var3[var5 + 2];
               var4[var5] = var2[0] * var6 + var2[1] * var7 + var2[2] * var8 + var2[3];
               var4[var5 + 1] = var2[4] * var6 + var2[5] * var7 + var2[6] * var8 + var2[7];
               var4[var5 + 2] = var2[8] * var6 + var2[9] * var7 + var2[10] * var8 + var2[11];
            }

            float var23 = this.name.equals("Heartbeat") ? Math.max(0.0F, Math.min(1.0F, (this.pose[7] - 1.0F) * 4.15F)) : 0.0F;
            float var24 = 1.0F / (var2[0] * var2[0] + var2[4] * var2[4] + var2[8] * var2[8]);
            float var25 = 1.0F / (var2[1] * var2[1] + var2[5] * var2[5] + var2[9] * var2[9]);
            float var26 = 1.0F / (var2[2] * var2[2] + var2[6] * var2[6] + var2[10] * var2[10]);

            for (int var9 = 0; var9 < this.swatch.length; var9++) {
               float var10 = this.normals[var9 * 3] * var24;
               float var11 = this.normals[var9 * 3 + 1] * var25;
               float var12 = this.normals[var9 * 3 + 2] * var26;
               float var13 = var2[0] * var10 + var2[1] * var11 + var2[2] * var12;
               float var14 = var2[4] * var10 + var2[5] * var11 + var2[6] * var12;
               float var15 = var2[8] * var10 + var2[9] * var11 + var2[10] * var12;
               float var16 = 1.0F / (float)Math.sqrt(var13 * var13 + var14 * var14 + var15 * var15);
               var13 *= var16;
               var14 *= var16;
               var15 *= var16;
               int var17 = this.swatch[var9];
               float var18 = (var17 & 0xFF) / 255.0F;
               float var19 = 0.765F
                  + 0.31F * Math.max(0.0F, -var13 * 0.45F - var14 * 0.76F - var15 * 0.47F)
                  + 0.113F * Math.max(0.0F, var13 * 0.77F - var15 * 0.51F);
               var19 += (1.18F - var19) * var18;
               float var20 = var18 * 13.0F + var18 * var23 * 94.0F;
               int var21 = ch(var17 >>> 24, var19, var20) << 16 | ch(var17 >>> 16, var19, var20 + 0.9F) << 8 | ch(var17 >>> 8, var19, var20 + 2.0F);
               int var22 = var9 * 4;
               var1.quad(var4, this.face[var22], this.face[var22 + 1], this.face[var22 + 2], this.face[var22 + 3], var21, var13, var14, var15);
            }
         }
      }
   }

   interface Surface {
      void quad(float[] var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8, float var9);
   }
}
