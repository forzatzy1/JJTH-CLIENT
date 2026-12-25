package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import javax.imageio.ImageIO;
import net.minecraft.class_10055;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4f;

public final class Effects {
   static final String[] NAMES = Styles.names(
      PetSides.names(
         Catalog.extend(
            Sets.add(
               Sets.add(
                  Sets.add(
                     Sets.add(
                        Sets.add(
                           Sets.add(
                              Sets.add(
                                 Sets.add(
                                    new String[]{
                                       "Heart Spiral",
                                       "Solar Wings",
                                       "Turquoise Runes",
                                       "Golden Ribbons",
                                       "Jade Wind",
                                       "Lightnings",
                                       "Violet Star",
                                       "Lightning Bolt"
                                    },
                                    "Star Halo"
                                 ),
                                 "Amethyst Wisp"
                              ),
                              "Floating Hearts"
                           ),
                           "Azure Bloom"
                        ),
                        "Crimson Bloom"
                     ),
                     "Eclipse Scythe"
                  ),
                  "Galaxy Scythe"
               ),
               "Jade Bow"
            )
         )
      )
   );
   static final Effects[] fx = new Effects[8];
   static final int[] PALETTE = new int[65536];
   static final int[] BOLT = new int[65536];
   static final class_2960 HEART = class_2960.method_60655("jjth", "textures/heart.png");
   static Effects secondBolt;
   final class_2960 key;
   final CompletableFuture<Effects.Pack> data;
   class_1043 texture;
   class_1011 image;
   final Inflater z = new Inflater();
   byte[] raw;
   int previous = -1;
   final int which;
   final int delay;
   static BufferedImage[] thumbs;
   static final double[] TRAIL;
   static final float[] RADIUS;

   static int byteValue(double var0) {
      return Math.clamp(Math.round(var0 * 255.0), 0, 255);
   }

   static int color(int var0, int var1, int var2, int var3, int var4, int var5) {
      if (var0 != 7) {
         return PALETTE[var1];
      } else {
         int var6 = BOLT[var1];
         if (var6 == 0) {
            return 0;
         } else {
            int var7 = Math.min(Math.min(var3, var5 - 1 - var3), Math.min(var2, var4 - 1 - var2));
            if (var7 >= 14) {
               return var6;
            } else {
               int var8 = (var6 >>> 24) * var7 / 14;
               return var8 == 0 ? 0 : var8 << 24 | var6 & 16777215;
            }
         }
      }
   }

   Effects(int var1) {
      this.which = var1;
      this.delay = 0;
      this.key = class_2960.method_60655("jjth", "effect_" + var1);
      this.data = CompletableFuture.supplyAsync(() -> new Effects.Pack(var1));
   }

   Effects(Effects var1) {
      this.which = 7;
      this.delay = 523;
      this.key = class_2960.method_60655("jjth", "effect_7_right");
      this.data = var1.data;
   }

   static class_2960 animate(int var0) {
      if (var0 >= 0 && var0 < 8) {
         Effects var1 = fx[var0];
         if (var1 == null) {
            var1 = fx[var0] = new Effects(var0);
         }

         return var1.frame();
      } else {
         return null;
      }
   }

   class_2960 frame() {
      if (this.data.isDone() && !this.data.isCompletedExceptionally()) {
         Effects.Pack var1 = this.data.getNow(null);
         int var2 = Math.floorMod((Aurora.locker.reduce ? 0L : System.nanoTime() / 1000000L) + this.delay, var1.times[var1.n - 1]);
         int var3 = Arrays.binarySearch(var1.times, var2);
         var3 = var3 < 0 ? -var3 - 1 : var3 + 1;
         if (var3 == this.previous) {
            return this.key;
         } else {
            if (this.image == null) {
               this.raw = new byte[var1.w * var1.h * 2];
               this.image = new class_1011(var1.w, var1.h, true);
            }

            try {
               var1.unpack(var3, this.raw, this.z);
            } catch (DataFormatException var8) {
               return null;
            }

            int var4 = 0;

            for (int var5 = 0; var4 < var1.h; var4++) {
               for (int var6 = 0; var6 < var1.w; var6++) {
                  int var7 = (this.raw[var5++] & 255) << 8 | this.raw[var5++] & 255;
                  this.image.method_61941(var6, var4, color(this.which, var7, var6, var4, var1.w, var1.h));
               }
            }

            if (this.texture == null) {
               this.texture = new class_1043(() -> "JJTH particles", this.image);
               class_310.method_1551().method_1531().method_4616(this.key, this.texture);
            } else {
               this.texture.method_4524();
            }

            this.previous = var3;
            return this.key;
         }
      } else {
         return null;
      }
   }

   static void vertex(class_4588 var0, class_4665 var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      var0.method_56824(var1, var2, var3, var4)
         .method_1336(255, 255, 255, var7)
         .method_22913(var5, var6)
         .method_22922(655360)
         .method_60803(15728880)
         .method_60831(var1, 0.0F, 0.0F, 1.0F);
   }

   static BufferedImage thumb(int var0) {
      if (thumbs[var0] != null) {
         return thumbs[var0];
      } else {
         if (var0 == 0) {
            try {
               BufferedImage var23;
               try (InputStream var18 = Effects.class.getResourceAsStream("/assets/jjth/textures/heart.png")) {
                  BufferedImage var19 = ImageIO.read(var18);
                  BufferedImage var20 = new BufferedImage(144, 144, 2);
                  Graphics2D var21 = var20.createGraphics();

                  for (int[] var28 : new int[][]{{52, 16, 84}, {18, 76, 41}, {55, 110, 21}}) {
                     var21.drawImage(var19, var28[0], var28[1], var28[0] + var28[2], var28[1] + var28[2], 173, 174, 243, 245, null);
                  }

                  var21.drawImage(var19, 15, 28, 37, 50, 493, 388, 515, 410, null);
                  var21.drawImage(var19, 100, 98, 114, 112, 493, 388, 515, 410, null);
                  var21.dispose();
                  var23 = thumbs[var0] = var20;
               }

               return var23;
            } catch (IOException var17) {
            }
         }

         try {
            BufferedImage var24;
            try (DataInputStream var1 = new DataInputStream(new BufferedInputStream(Effects.class.getResourceAsStream("/assets/jjth/anim/" + var0 + ".jfx")))) {
               int var2 = var1.readInt();
               int var3 = var1.readInt();
               var1.readInt();
               var1.readInt();
               byte[] var4 = var1.readNBytes(var1.readInt());
               BufferedImage var5 = new BufferedImage(var2, var3, 2);

               try (DataInputStream var6 = new DataInputStream(new InflaterInputStream(new ByteArrayInputStream(var4)))) {
                  int[] var7 = new int[var2 * var3];

                  for (int var8 = 0; var8 < var7.length; var8++) {
                     var7[var8] = color(var0, var6.readUnsignedShort(), var8 % var2, var8 / var2, var2, var3);
                  }

                  var5.setRGB(0, 0, var2, var3, var7, 0, var2);
                  if (var0 == 7) {
                     BufferedImage var27 = new BufferedImage(var3, var3, 2);
                     Graphics2D var9 = var27.createGraphics();
                     var9.drawImage(var5, -var2 / 6, 0, var2, var3, null);
                     var9.drawImage(var5, var3 + var2 / 6, 0, -var2, var3, null);
                     var9.dispose();
                     var5 = var27;
                  }
               }

               var24 = thumbs[var0] = var5;
            }

            return var24;
         } catch (IOException var15) {
            return null;
         }
      }
   }

   static int previewEffect() {
      if (class_310.method_1551().field_1755 instanceof Wardrobe var1) {
         if (var1.plain) {
            return -1;
         }

         if (var1.tab == 7) {
            return Extras.selected;
         }
      }

      return Purse.equipped();
   }

   static float fit(float var0) {
      return Layers.fit(var0);
   }

   static void panel(class_4587 var0, class_11659 var1, class_2960 var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
      if (var2 != null) {
         var1.method_73483(var0, class_12249.method_76002(var2), (var6x, var7x) -> {
            int var8x = var8 ? 1 : 0;
            vertex(var7x, var6x, var3 - var4, var5, var7, var8x, 0.0F, 255);
            vertex(var7x, var6x, var3 + var4, var5, var7, 1 - var8x, 0.0F, 255);
            vertex(var7x, var6x, var3 + var4, var6, var7, 1 - var8x, 1.0F, 255);
            vertex(var7x, var6x, var3 - var4, var6, var7, var8x, 1.0F, 255);
         });
      }
   }

   static void spiral(class_4665 var0, class_4588 var1, double var2) {
      Effects.Sprites var4 = new Effects.Sprites(var0, var1);
      double var5 = var2 - Math.floor(var2);

      for (int var7 = 0; var7 < 5; var7++) {
         for (int var8 = 3; var8 >= 0; var8--) {
            double var9 = (var7 + var5 + 5.0 - TRAIL[var8]) % 5.0;
            double var11 = 0.57 - 2.35 * var9;
            float var13 = 0.72F * (float)Math.sin(var11);
            float var14 = -0.72F * (float)Math.cos(var11);
            float var15 = (float)(1.49 - 0.407 * var9);
            double var16 = Math.min(1.0, Math.min(var9 / 0.32, (5.0 - var9) / 0.42));
            float var18 = RADIUS[var8] * (float)(0.55 + 0.45 * var16);
            if (var8 == 3) {
               var18 *= 0.76F + 0.24F * (float)Math.sin(var9 * 17.0);
            }

            var4.draw(var13, var15, var14, var18, byteValue(var16 * (1.0 - var8 * 0.09)), var8 == 3);
         }
      }
   }

   static void render(class_4587 var0, class_11659 var1, class_10055 var2) {
      if (!var2.field_53333 && !var2.field_53542 && !Dance.small(var2)) {
         class_310 var3 = class_310.method_1551();
         if (var3.field_1724 != null) {
            boolean var4 = Gallery.preview(var2);
            int var5 = var4 ? Layers.which() : Layers.which(var2);
            if (var5 >= 0 && var5 < fx.length) {
               if (var5 == 0) {
                  double var6 = Aurora.locker.reduce ? 0.03 : System.nanoTime() * 1.0E-9;
                  var1.method_73483(var0, class_12249.method_76002(HEART), (var2x, var3x) -> spiral(var2x, var3x, var6));
               } else if (var5 == 7) {
                  class_2960 var8 = animate(7);
                  if (secondBolt == null) {
                     secondBolt = new Effects(fx[7]);
                  }

                  panel(var0, var1, var8, -0.79F, 0.53F, -0.57F, 1.51F, 0.0F, false);
                  panel(var0, var1, secondBolt.frame(), 0.79F, 0.53F, -0.57F, 1.51F, 0.0F, true);
               } else {
                  panel(var0, var1, animate(var5), 0.0F, 1.14F, -0.66F, 1.62F, 0.44F, false);
               }
            }
         }
      }
   }

   static {
      for (int var0 = 0; var0 < 65536; var0++) {
         double var1 = (var0 & 15) / 15.0;
         double var3 = (var0 >>> 12) / 15.0;
         double var5 = (var0 >> 8 & 15) / 15.0;
         double var7 = (var0 >> 4 & 15) / 15.0;
         if (var1 != 0.0) {
            int var9 = byteValue(Math.pow(var1, 0.72) * 1.07);
            PALETTE[var0] = var9 << 24
               | byteValue(Math.pow(var3, 0.81) * 1.06) << 16
               | byteValue(Math.pow(var5, 0.81) * 1.06) << 8
               | byteValue(Math.pow(var7, 0.81) * 1.06);
            double var10 = Math.max(0.0, (var1 * var5 - 0.145) / 0.54);
            if (var10 > 0.0) {
               int var12 = byteValue(Math.pow(var3, 0.68) * 1.13);
               int var13 = byteValue(0.34 + var5 * 0.87);
               BOLT[var0] = byteValue(Math.pow(var10, 0.79)) << 24 | var12 << 16 | var13 << 8 | 0xFF;
            }
         }
      }

      thumbs = new BufferedImage[8];
      TRAIL = new double[]{0.0, 0.097, 0.173, 0.25};
      RADIUS = new float[]{0.126F, 0.063F, 0.036F, 0.038F};
   }

   static final class Pack {
      int w;
      int h;
      int n;
      int[] times;
      byte[][] frames;

      Pack(int var1) {
         try {
            try (DataInputStream var2 = new DataInputStream(new BufferedInputStream(Effects.class.getResourceAsStream("/assets/jjth/anim/" + var1 + ".jfx")))) {
               this.w = var2.readInt();
               this.h = var2.readInt();
               this.n = var2.readInt();
               this.times = new int[this.n];
               this.frames = new byte[this.n][];

               for (int var3 = 0; var3 < this.n; var3++) {
                  this.times[var3] = var2.readInt();
                  this.frames[var3] = var2.readNBytes(var2.readInt());
               }
            }
         } catch (IOException var7) {
            throw new UncheckedIOException(var7);
         }
      }

      void unpack(int var1, byte[] var2, Inflater var3) throws DataFormatException {
         var3.reset();
         var3.setInput(this.frames[var1]);
         if (var3.inflate(var2) != var2.length) {
            throw new DataFormatException();
         }
      }
   }

   static final class Sprites {
      final class_4665 m;
      final class_4588 v;
      final float rx;
      final float ry;
      final float rz;
      final float dx;
      final float dy;
      final float dz;

      Sprites(class_4665 var1, class_4588 var2) {
         this.m = var1;
         this.v = var2;
         Matrix4f var3 = var1.method_23761();
         float var4 = 1.0F / (float)Math.max(1.0E-6, Math.sqrt(var3.m00() * var3.m00() + var3.m10() * var3.m10() + var3.m20() * var3.m20()));
         float var5 = (var3.m11() < 0.0F ? -1.0F : 1.0F)
            / (float)Math.max(1.0E-6, Math.sqrt(var3.m01() * var3.m01() + var3.m11() * var3.m11() + var3.m21() * var3.m21()));
         this.rx = var4 * var3.m00();
         this.ry = var4 * var3.m10();
         this.rz = var4 * var3.m20();
         this.dx = var5 * var3.m01();
         this.dy = var5 * var3.m11();
         this.dz = var5 * var3.m21();
      }

      void draw(float var1, float var2, float var3, float var4, int var5, boolean var6) {
         if (var5 >= 5 && !(var4 < 0.002F)) {
            float var7 = var6 ? 0.68472224F : 0.2407639F;
            float var8 = var6 ? 0.7152778F : 0.3375F;
            float var9 = var6 ? 0.44907406F : 0.2013889F;
            float var10 = var6 ? 0.47453704F : 0.2835648F;
            float var11 = this.rx * var4;
            float var12 = this.ry * var4;
            float var13 = this.rz * var4;
            float var14 = this.dx * var4;
            float var15 = this.dy * var4;
            float var16 = this.dz * var4;
            Effects.vertex(this.v, this.m, var1 - var11 - var14, var2 - var12 - var15, var3 - var13 - var16, var7, var9, var5);
            Effects.vertex(this.v, this.m, var1 + var11 - var14, var2 + var12 - var15, var3 + var13 - var16, var8, var9, var5);
            Effects.vertex(this.v, this.m, var1 + var11 + var14, var2 + var12 + var15, var3 + var13 + var16, var8, var10, var5);
            Effects.vertex(this.v, this.m, var1 - var11 + var14, var2 - var12 + var15, var3 - var13 + var16, var7, var10, var5);
         }
      }
   }
}
