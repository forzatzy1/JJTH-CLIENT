package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4f;

final class Radiant {
   static final Radiant[] data = new Radiant[3];
   static final BufferedImage[] icons = new BufferedImage[8];
   final int w;
   final int[][] palette = new int[2][256];
   final byte[][][] frames = new byte[2][96][];
   final BufferedImage[] buf = new BufferedImage[2];
   final Dragon.Skin[] tex = new Dragon.Skin[2];
   final int[] prev = new int[]{-1, -1};
   final byte[] tmp;
   final Inflater inflater = new Inflater();

   static Radiant get(int var0) {
      return data[var0] != null ? data[var0] : (data[var0] = new Radiant(var0));
   }

   Radiant(int var1) {
      try {
         try (DataInputStream var2 = new DataInputStream(
               new BufferedInputStream(Objects.requireNonNull(Radiant.class.getResourceAsStream("/assets/jjth/v2/" + var1 + ".seq")))
            )) {
            this.w = var2.readInt();
            if (this.w < 64 || this.w > 320) {
               throw new IOException();
            }

            this.tmp = new byte[this.w * this.w];

            for (int var3 = 0; var3 < 2; var3++) {
               this.buf[var3] = new BufferedImage(this.w, this.w, 2);

               for (int var4 = 0; var4 < 256; var4++) {
                  this.palette[var3][var4] = var2.readInt();
               }

               for (int var9 = 0; var9 < 96; var9++) {
                  int var5 = var2.readInt();
                  if (var5 < 1 || var5 > this.w * this.w + 128) {
                     throw new IOException();
                  }

                  var2.readFully(this.frames[var3][var9] = new byte[var5]);
               }
            }

            if (var2.read() != -1) {
               throw new IOException("trailing frames");
            }
         }
      } catch (IOException var8) {
         throw new UncheckedIOException(var8);
      }
   }

   BufferedImage frame(int var1, int var2) {
      if (this.prev[var1] != var2) {
         this.inflater.reset();
         this.inflater.setInput(this.frames[var1][var2]);

         try {
            if (this.inflater.inflate(this.tmp) != this.tmp.length || !this.inflater.finished()) {
               throw new IllegalStateException("effect data");
            }
         } catch (DataFormatException var6) {
            throw new IllegalStateException(var6);
         }

         int[] var3 = ((DataBufferInt)this.buf[var1].getRaster().getDataBuffer()).getData();
         int[] var4 = this.palette[var1];

         for (int var5 = 0; var5 < this.tmp.length; var5++) {
            var3[var5] = var4[this.tmp[var5] & 255];
         }

         this.prev[var1] = var2;
      }

      return this.buf[var1];
   }

   static BufferedImage icon(int var0) {
      int var1 = var0 - 31;
      if (icons[var1] == null) {
         if (var1 < 5) {
            icons[var1] = Orbit.read("icon" + (7 + var1));
         } else {
            Radiant var2 = get(var1 - 5);
            int var3 = new int[]{17, 27, 48}[var1 - 5];
            BufferedImage var4 = new BufferedImage(var2.w, var2.w, 2);
            Graphics2D var5 = var4.createGraphics();

            for (int var6 = 0; var6 < 2; var6++) {
               var5.drawImage(var2.frame(var6, var3), 0, 0, null);
            }

            var5.dispose();
            icons[var1] = var4;
         }
      }

      return icons[var1];
   }

   static void draw(class_4587 var0, class_11659 var1, int var2, double var3) {
      int var5 = Styles.item(var2 & 252) - 36;
      if (var5 >= 0) {
         int var6 = Math.floorMod((long)Math.floor(var3 * 16.0), 96);
         Radiant var7 = get(var5);

         for (int var8 = 0; var8 < 2; var8++) {
            if (var7.tex[var8] == null) {
               var7.tex[var8] = new Dragon.Skin("atmos_" + var5 + "_" + var8);
            }

            class_2960 var9 = var7.tex[var8].push(var6, var7.frame(var8, var6));
            float var10 = var8 == 0 ? -0.49F : 0.49F;
            var1.method_73483(var0, class_12249.method_76002(var9), (var1x, var2x) -> plane(var1x, var2x, var10));
         }
      }
   }

   static void plane(class_4665 var0, class_4588 var1, float var2) {
      Effects.Sprites var3 = new Effects.Sprites(var0, var1);
      Matrix4f var4 = var0.method_23761();
      float var5 = var4.m02();
      float var6 = var4.m12();
      float var7 = var4.m22();
      float var8 = var2 / (float)Math.sqrt(Math.max(1.0E-6F, var5 * var5 + var6 * var6 + var7 * var7));

      for (int var9 = 0; var9 < 4; var9++) {
         float var10 = var9 != 1 && var9 != 2 ? 0.0F : 1.0F;
         float var11 = var9 >= 2 ? 1.0F : 0.0F;
         float var12 = (var10 - 0.5F) * 4.266667F;
         float var13 = (var11 - 0.5F) * 4.266667F;
         Effects.vertex(
            var1,
            var0,
            var12 * var3.rx + var13 * var3.dx + var5 * var8,
            0.43433F + var12 * var3.ry + var13 * var3.dy + var6 * var8,
            var12 * var3.rz + var13 * var3.dz + var7 * var8,
            var10,
            var11,
            255
         );
      }
   }
}
