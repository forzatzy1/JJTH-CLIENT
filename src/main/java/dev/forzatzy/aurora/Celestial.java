package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

final class Celestial {
   static final Map<Integer, Celestial> bank = new LinkedHashMap<Integer, Celestial>(8, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<Integer, Celestial> var1) {
         return this.size() > 4;
      }
   };
   final byte[] light;
   final int samples;
   final int quant;
   final BufferedImage low;
   final BufferedImage high;

   Celestial(int var1, boolean var2) {
      this.low = new BufferedImage(var2 ? 64 : 80, var2 ? 117 : 128, 1);
      this.high = new BufferedImage(var2 ? 192 : 320, var2 ? 352 : 512, 1);
      this.samples = var2 ? 32 : 64;
      this.quant = var2 ? 5 : 6;
      String var3 = (var2 ? "shield" : "cape") + var1;

      try {
         try (InputStream var4 = Celestial.class.getResourceAsStream("/assets/jjth/gear/" + var3 + ".light")) {
            this.light = var4.readAllBytes();
         }
      } catch (IOException var9) {
         throw new UncheckedIOException(var9);
      }
   }

   static void play(int var0, boolean var1, int var2, BufferedImage var3, int[] var4) {
      Celestial var5 = bank.computeIfAbsent(2 * var0 + (var1 ? 1 : 0), var2x -> new Celestial(var0, var1));
      var5.play(var2, var3, var4);
   }

   static int add(int var0, int var1) {
      int var2 = var1 - 128;
      return Dragon.clamp(var0 + var2 + (var2 > 0 ? var2 / 3 : 0));
   }

   void play(int var1, BufferedImage var2, int[] var3) {
      int[] var4 = Dragon.data(this.low);
      int var5 = var4.length * 3;
      int var6 = var1 * this.samples / 80;
      int var7 = var1 * this.samples % 80;
      int var8 = var6 * var5;
      int var9 = (var8 + var5) % this.light.length;

      for (int var10 = 0; var10 < var4.length; var10++) {
         int var11 = 0;

         for (int var12 = 0; var12 < 3; var12++) {
            int var13 = (this.light[var8++] * (80 - var7) + this.light[var9++] * var7) * this.quant / 80;
            var11 = var11 << 8 | Dragon.clamp(128 + var13);
         }

         var4[var10] = var11;
      }

      Graphics2D var16 = this.high.createGraphics();
      var16.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      var16.drawImage(this.low, 0, 0, this.high.getWidth(), this.high.getHeight(), null);
      var16.dispose();
      int[] var17 = Dragon.data(this.high);
      int[] var18 = Dragon.data(var2);

      for (int var19 = 0; var19 < var18.length; var19++) {
         int var14 = var17[var19];
         int var15 = var3[var19];
         var18[var19] = (var14 & 16777215) == 8421504
            ? var15
            : 0xFF000000 | add(var15 >> 16 & 0xFF, var14 >> 16 & 0xFF) << 16 | add(var15 >> 8 & 0xFF, var14 >> 8 & 0xFF) << 8 | add(var15 & 0xFF, var14 & 0xFF);
      }
   }
}
