package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

final class Pulse {
   static final Pulse[] bank = new Pulse[11];
   final byte[] bytes;
   static final int W = 64;
   static final int H = 118;
   static final int STEP = 22656;
   final BufferedImage light = new BufferedImage(64, 118, 1);
   final BufferedImage map = new BufferedImage(320, 512, 1);
   int last = -1;
   int width;

   Pulse(int var1) {
      try {
         try (InputStream var2 = Pulse.class.getResourceAsStream("/assets/jjth/gear/light" + var1 + ".fx")) {
            this.bytes = var2.readAllBytes();
         }
      } catch (IOException var7) {
         throw new UncheckedIOException(var7);
      }
   }

   static void play(int var0, int var1, BufferedImage var2, int[] var3) {
      if (bank[var0] == null) {
         bank[var0] = new Pulse(var0);
      }

      bank[var0].blend(var1, var2, var3);
   }

   void blend(int var1, BufferedImage var2, int[] var3) {
      int var4 = var2.getWidth();
      int var5 = var2.getHeight();
      if (this.last != var1 || this.width != var4) {
         int var6 = var1 * 2 / 5 * 22656;
         int var7 = (var6 + 22656) % this.bytes.length;
         int var8 = var1 * 2 % 5;
         int[] var9 = Dragon.data(this.light);

         for (int var10 = 0; var10 < var9.length; var10++) {
            int var11 = 0;

            for (int var12 = 0; var12 < 3; var12++) {
               var11 = var11 << 8 | Dragon.clamp(128 + this.bytes[var6++] * (5 - var8) + this.bytes[var7++] * var8);
            }

            var9[var10] = var11;
         }

         Graphics2D var20 = this.map.createGraphics();
         var20.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
         var20.drawImage(this.light, 0, 0, var4, var5, null);
         var20.dispose();
         this.last = var1;
         this.width = var4;
      }

      int[] var16 = Dragon.data(this.map);
      int[] var17 = Dragon.data(var2);
      int var18 = 0;

      for (int var19 = 0; var18 < var5; var18++) {
         for (int var21 = 0; var21 < var4; var19++) {
            int var22 = var3[var19];
            int var23 = var16[var18 * 320 + var21];
            if ((var23 & 16777215) == 8421504) {
               var17[var19] = var22;
            } else {
               int var13 = (var23 >> 16 & 0xFF) - 128;
               int var14 = (var23 >> 8 & 0xFF) - 128;
               int var15 = (var23 & 0xFF) - 128;
               var17[var19] = 0xFF000000
                  | Dragon.clamp((var22 >> 16 & 0xFF) + var13 + (var13 > 0 ? var13 / 2 : 0)) << 16
                  | Dragon.clamp((var22 >> 8 & 0xFF) + var14 + (var14 > 0 ? var14 / 2 : 0)) << 8
                  | Dragon.clamp((var22 & 0xFF) + var15 + (var15 > 0 ? var15 / 2 : 0));
            }

            var21++;
         }
      }
   }
}
