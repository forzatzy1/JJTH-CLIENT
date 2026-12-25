package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import javax.imageio.ImageIO;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;

final class Orbit {
   static Orbit.Letter letter;
   static final int[] hues = new int[]{14700799, 16757073, 16767611, 16747447, 16733306, 16737436};
   static final BufferedImage[] ink = new BufferedImage[6];
   static final Dragon.Skin[] texture = new Dragon.Skin[6];

   static BufferedImage read(String var0) {
      try {
         BufferedImage var5;
         try (InputStream var1 = Model.asset(var0 + ".png")) {
            BufferedImage var2 = ImageIO.read(var1);
            BufferedImage var3 = new BufferedImage(var2.getWidth(), var2.getHeight(), 2);
            Graphics2D var4 = var3.createGraphics();
            var4.drawImage(var2, 0, 0, null);
            var4.dispose();
            var5 = var3;
         }

         return var5;
      } catch (IOException var8) {
         throw new UncheckedIOException(var8);
      }
   }

   static void note(class_4587 var0, class_11659 var1, double var2) {
      if (letter == null) {
         letter = new Orbit.Letter();
      }

      int var4 = (int)(var2 * 20.0 % 64.0);
      class_2960 var5 = letter.texture.push(var4, letter.frame(var4));
      var1.method_73483(var0, class_12249.method_76002(var5), (var0x, var1x) -> {
         Orbit.Pens var2x = new Orbit.Pens(var0x, var1x);
         var2x.emit(0, 0.0F, -0.842F, 0.0F, 0.72F, 0.36F, 0.0F, 255);
      });
   }

   static BufferedImage atlas(int var0) {
      if (ink[var0] != null) {
         return ink[var0];
      } else {
         BufferedImage var1 = new BufferedImage(256, 128, 2);

         for (int var2 = 0; var2 < 128; var2++) {
            for (int var3 = 0; var3 < 128; var3++) {
               double var4 = (var3 - 63.5) / 64.0;
               double var6 = (var2 - 63.5) / 64.0;
               double var8 = var4 * var4 + var6 * var6;
               double var10 = Math.exp(-4.55 * var8);
               var1.setRGB(var3, var2, (int)(var10 * 136.0) << 24 | hues[var0]);
               double var12 = Math.max(0.0, 1.0 - Math.pow(Math.abs(var4), 0.45) - Math.pow(Math.abs(var6), 0.45));
               double var14 = Math.min(1.0, var12 * 5.0 + var10 * 0.7);
               var1.setRGB(var3 + 128, var2, (int)(var14 * 255.0) << 24 | (var12 > 0.04 ? 16775903 : hues[var0]));
            }
         }

         Graphics2D var16 = var1.createGraphics();
         var16.drawImage(Catalog.thumb(var0 + 19), 8, 8, null);
         var16.dispose();
         return ink[var0] = var1;
      }
   }

   static void spiral(class_4587 var0, class_11659 var1, int var2, double var3) {
      int var5 = var2 - 19;
      if (texture[var5] == null) {
         texture[var5] = new Dragon.Skin("dream_" + var5);
      }

      class_2960 var6 = texture[var5].push(0, atlas(var5));
      var1.method_73483(var0, class_12249.method_76002(var6), (var3x, var4) -> path(new Orbit.Pens(var3x, var4), var5, var3));
   }

   static void path(Orbit.Plot var0, int var1, double var2) {
      double var4 = var2 % 6.0 / 6.0;

      for (int var6 = 0; var6 < 5; var6++) {
         double var7 = (var6 + var4 * 5.0 + 0.45) % 5.0;

         for (int var9 = 8; var9 >= 0; var9--) {
            double var10 = var7 - 0.054 * var9;
            if (!(var10 < 0.0)) {
               double var12 = 0.6 - var10 * 2.32 + Math.sin((Math.PI * 2) * var4) * 0.16;
               double var14 = 0.744 + 0.048 * Math.sin(var10 * 2.3 + (Math.PI * 2) * var4);
               float var16 = (float)(var14 * Math.sin(var12));
               float var17 = (float)(1.486 - 0.407 * var10);
               float var18 = (float)(var14 * Math.cos(var12));
               double var19 = Math.clamp(Math.min(var10 / 0.34, (5.0 - var10) / 0.32), 0.0, 1.0);
               float var21 = (float)(0.21 * Math.sin((Math.PI * 4) * var4 + var10 * 1.79));
               if (var9 == 0) {
                  float var22 = (var1 != 1 && var1 != 2 ? 0.147F : 0.185F) * (float)(0.9 + 0.1 * Math.cos(var12 * 2.0)) * (float)(0.7 + 0.3 * var19);
                  var0.emit(1, var16, var17, var18, var22, var22, var21, (int)(255.0 * var19));
               } else {
                  float var24 = (float)(0.017 + 0.038 * Math.pow(0.5 + 0.5 * Math.sin(var10 * 15.0 + (Math.PI * 4) * var4), 3.0)) * (1.0F - var9 * 0.064F);
                  float var23 = (float)(0.022 * Math.sin(var10 * 21.0 + Math.PI * var4 * 2.0) * var9 * 0.49);
                  var0.emit(2, var16 + var23, var17 + var23, var18, var24, var24, var21, (int)(230.0 * var19 * (1.0 - 0.094 * var9)));
               }
            }
         }
      }
   }

   static class Letter {
      final Dragon.Skin texture = new Dragon.Skin("love_note");
      final int[][] runs = new int[64][];
      final BufferedImage image = new BufferedImage(448, 224, 2);
      int previous = -1;

      Letter() {
         try {
            try (DataInputStream var1 = new DataInputStream(Model.asset("love.seq"))) {
               for (int var2 = 0; var2 < 64; var2++) {
                  int[] var3 = new int[16384];
                  int var4 = 0;
                  int var5 = 0;

                  while (var5 < 100352) {
                     int var6 = var1.readUnsignedShort();
                     int var7 = var1.readInt();
                     if (var6 == 0 || var6 + var5 > 100352) {
                        throw new IOException();
                     }

                     var3[var4++] = var6;
                     var3[var4++] = Integer.rotateRight(var7, 8);
                     var5 += var6;
                  }

                  this.runs[var2] = Arrays.copyOf(var3, var4);
               }
            }
         } catch (IOException var10) {
            throw new UncheckedIOException(var10);
         }
      }

      BufferedImage frame(int var1) {
         if (this.previous != var1) {
            int[] var2 = this.runs[var1];
            int[] var3 = ((DataBufferInt)this.image.getRaster().getDataBuffer()).getData();
            int var4 = 0;

            for (int var5 = 0; var4 < var2.length; var4 += 2) {
               Arrays.fill(var3, var5, var5 + var2[var4], var2[var4 + 1]);
               var5 += var2[var4];
            }

            this.previous = var1;
         }

         return this.image;
      }
   }

   static final class Pens implements Orbit.Plot {
      final class_4665 entry;
      final class_4588 buf;
      final Effects.Sprites axes;

      Pens(class_4665 var1, class_4588 var2) {
         this.entry = var1;
         this.buf = var2;
         this.axes = new Effects.Sprites(var1, var2);
      }

      @Override
      public void emit(int var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
         if (var8 >= 4) {
            float var9 = (float)Math.cos(var7);
            float var10 = (float)Math.sin(var7);
            float var11 = this.axes.dy < 0.0F ? -1.0F : 1.0F;

            for (int var12 = 0; var12 < 4; var12++) {
               float var13 = var12 != 1 && var12 != 2 ? 0.0F : 1.0F;
               float var14 = var12 > 1 ? 1.0F : 0.0F;
               float var15 = var5 * (2.0F * var13 - 1.0F);
               float var16 = var6 * (2.0F * var14 - 1.0F);
               float var17 = var15 * var9 - var16 * var10;
               float var18 = (var15 * var10 + var16 * var9) * var11;
               float var19 = var1 == 0 ? var13 : (var1 - 1) * 0.5F + var13 * 0.5F;
               Effects.vertex(
                  this.buf,
                  this.entry,
                  var2 + var17 * this.axes.rx + var18 * this.axes.dx,
                  var3 + var17 * this.axes.ry + var18 * this.axes.dy,
                  var4 + var17 * this.axes.rz + var18 * this.axes.dz,
                  var19,
                  var14,
                  var8
               );
            }
         }
      }
   }

   interface Plot {
      void emit(int var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8);
   }
}
