package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import net.minecraft.class_10055;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_9334;

public final class Dragon {
   static final Dragon[] items = new Dragon[42];
   final int index;
   final boolean isShield;
   final BufferedImage still;
   final BufferedImage stage;
   private final Dragon.Skin face;
   private final Dragon.Skin wing;
   final byte[] original;
   int copied = -1;

   static Dragon art(int var0, boolean var1) {
      int var2 = var0 - 64;
      int var3 = 2 * var2 + (var1 ? 1 : 0);
      if (items[var3] == null) {
         items[var3] = new Dragon(var2, var1);
      }

      return items[var3];
   }

   static int[] data(BufferedImage var0) {
      return ((DataBufferInt)var0.getRaster().getDataBuffer()).getData();
   }

   Dragon(int var1, boolean var2) {
      this.index = var1;
      this.isShield = var2;
      String var3 = (var2 ? "shield" : "cape") + (var1 == 0 ? "" : var1);
      this.face = new Dragon.Skin(var3);
      this.wing = new Dragon.Skin(var3 + "_flight");
      String var4 = "/assets/jjth/gear/" + (var2 ? "shield" : "cape") + var1;

      try {
         try (InputStream var5 = Dragon.class.getResourceAsStream(var4 + ".jpg")) {
            BufferedImage var6 = ImageIO.read(var5);
            this.still = new BufferedImage(var6.getWidth(), var6.getHeight(), 2);
            Graphics2D var7 = this.still.createGraphics();
            var7.drawImage(var6, 0, 0, null);
            var7.dispose();
            this.stage = new BufferedImage(this.still.getWidth(), this.still.getHeight(), 2);
            if (var1 == 0) {
               try (InputStream var8 = Dragon.class.getResourceAsStream(var4 + ".fx")) {
                  this.original = var8.readAllBytes();
               }
            } else {
               this.original = null;
            }
         }
      } catch (IOException var15) {
         throw new UncheckedIOException(var15);
      }
   }

   int tick() {
      return Aurora.locker.reduce ? -1 : Math.floorMod(System.nanoTime() / 40000000L, 80);
   }

   BufferedImage frame(int var1) {
      if (var1 >= 0 && !Aurora.locker.reduce) {
         if (this.copied != var1) {
            int[] var2 = data(this.still);
            int[] var3 = data(this.stage);
            if (this.index > 10) {
               Celestial.play(this.index, this.isShield, var1, this.stage, var2);
            } else if (this.original == null) {
               Pulse.play(this.index, var1, this.stage, var2);
            } else {
               int var4 = this.still.getWidth();
               int var5 = this.still.getHeight();
               int var6 = this.isShield ? 2 : 4;
               int var7 = var1 * 64 / 80 * (var4 / var6) * (var5 / var6) * 3;

               for (int var8 = 0; var8 < var5; var8 += var6) {
                  for (int var9 = 0; var9 < var4; var9 += var6) {
                     int var10 = 5 * this.original[var7++];
                     int var11 = 5 * this.original[var7++];
                     int var12 = 5 * this.original[var7++];

                     for (int var13 = var8; var13 < var8 + var6; var13++) {
                        int var14 = var13 * var4 + var9;

                        for (int var15 = var14 + var6; var14 < var15; var14++) {
                           int var16 = var2[var14];
                           var3[var14] = 0xFF000000
                              | clamp((var16 >> 16 & 0xFF) + var10) << 16
                              | clamp((var16 >> 8 & 0xFF) + var11) << 8
                              | clamp((var16 & 0xFF) + var12);
                        }
                     }
                  }
               }
            }

            Radiance.paint(this.stage, this.index, var1 / 80.0);
            this.copied = var1;
         }

         return this.stage;
      } else {
         return this.still;
      }
   }

   static int clamp(int var0) {
      return var0 < 0 ? 0 : Math.min(var0, 255);
   }

   class_2960 texture(boolean var1) {
      int var2 = this.tick();
      Dragon.Skin var3 = var1 ? this.wing : this.face;
      if (var2 == var3.last) {
         return var3.key;
      } else {
         BufferedImage var4 = this.frame(var2);
         return var3.push(var2, var1 ? Wings.sheet(var4) : var4);
      }
   }

   static class_2960 cloth(class_10055 var0, int var1) {
      return var1 >= 64 && var1 <= 84 ? art(var1, false).texture(false) : ClothArt.get(var0, var1);
   }

   public static class_2960 flight(class_10055 var0) {
      if (Aurora.mine(var0) && !Gallery.small(var0)) {
         int var1 = Gallery.look(var0)[0];
         if (var1 >= 64 && var1 <= 84) {
            return art(var1, false).texture(true);
         }
      }

      return Wings.get(var0);
   }

   static BufferedImage thumb(int var0) {
      return var0 >= 64 && var0 <= 84 ? art(var0, false).still : ClothArt.thumbnail(var0);
   }

   static class_1799 chest(class_10055 var0, int[] var1) {
      class_1799 var2 = var0.field_53418;
      return var1 == Aurora.locker.look() && var2 != null && var2.method_57826(class_9334.field_54197) ? var2 : class_1799.field_8037;
   }

   static class Skin {
      final class_2960 key;
      int last = -2;
      class_1011 img;
      class_1043 tex;

      Skin(String var1) {
         this.key = class_2960.method_60655("jjth", "dynamic/amethyst_" + var1);
      }

      class_2960 push(int var1, BufferedImage var2) {
         return this.push(var1, var2, var2.getWidth(), var2.getHeight());
      }

      class_2960 push(int var1, BufferedImage var2, int var3, int var4) {
         if (this.last == var1 && this.tex != null) {
            return this.key;
         } else {
            int var5 = var2.getWidth();
            int var6 = var2.getHeight();
            if (this.img == null) {
               this.img = new class_1011(var5, var6, true);
            }

            int[] var7 = ((DataBufferInt)var2.getRaster().getDataBuffer()).getData();

            for (int var8 = 0; var8 < var4; var8++) {
               for (int var9 = 0; var9 < var3; var9++) {
                  this.img.method_61941(var9, var8, var7[var8 * var5 + var9]);
               }
            }

            if (this.tex == null) {
               this.tex = new class_1043(() -> "JJTH Apparel", this.img);
               class_310.method_1551().method_1531().method_4616(this.key, this.tex);
            } else {
               this.tex.method_4524();
            }

            this.last = var1;
            return this.key;
         }
      }
   }
}
