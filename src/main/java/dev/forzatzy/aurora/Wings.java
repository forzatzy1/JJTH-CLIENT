package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_630;

public final class Wings {
   static final int UNIT = 8;
   static final int W = 80;
   static final int H = 160;
   static final class_2960[] builtin = new class_2960[63];
   static final Map<UUID, class_2960> custom = new HashMap<>();

   public static void align(class_10034 var0, class_630 var1, class_630 var2, class_630 var3) {
      if (var0 instanceof class_10055 var4 && Aurora.mine(var4) && !Gallery.small(var4)) {
         var2.field_37940 = var3.field_37940 = 0.15F;
         Dance.Motion var5 = Dance.sample(var4);
         if (var5 == null) {
            var1.field_3655 = 0.75F;
         } else {
            var5.back().wingPivot(0.75F).apply(var1);
         }
      }
   }

   static void release(UUID var0) {
      class_2960 var1 = custom.remove(var0);
      if (var1 != null) {
         class_310.method_1551().method_1531().method_4615(var1);
      }
   }

   static BufferedImage pixels(byte[] var0) {
      if (var0 != null && var0.length == 30720) {
         BufferedImage var1 = new BufferedImage(80, 128, 2);
         int var2 = 0;

         for (int var3 = 0; var2 < 128; var2++) {
            for (int var4 = 0; var4 < 80; var4++) {
               int var5 = 0xFF000000 | (var0[var3++] & 255) << 16 | (var0[var3++] & 255) << 8 | var0[var3++] & 255;
               var1.setRGB(var4, var2, var5);
            }
         }

         return var1;
      } else {
         return null;
      }
   }

   static int shade(int var0, double var1) {
      int var3 = (int)Math.min(255.0, (var0 >> 16 & 0xFF) * var1);
      int var4 = (int)Math.min(255.0, (var0 >> 8 & 0xFF) * var1);
      int var5 = (int)Math.min(255.0, (var0 & 0xFF) * var1);
      return var0 & 0xFF000000 | var3 << 16 | var4 << 8 | var5;
   }

   static int surface(BufferedImage var0, int var1, int var2) {
      int var3 = var1 * var0.getWidth() / 80;
      int var4 = var2 * var0.getHeight() / 160;
      int var5 = var0.getRGB(var3, var4);
      int var6 = var1 / 8;
      int var7 = var2 / 8;
      if ((var7 != 19 || var6 >= 1 && var6 <= 8) && (var7 != 18 || var6 != 9)) {
         int var8 = 1 + Math.min(var6, 9 - var6) / 2;
         if (var7 < var8) {
            return shade(-14277323, 0.92 + var6 * 0.021);
         } else if (var7 == var8) {
            return (var6 + var7) % 2 == 0 ? -2779084 : -10396;
         } else if (var6 == 0 || var6 == 9 || var7 == 19) {
            return shade(var5, 0.72);
         } else {
            return var6 != 1 && var6 != 8 ? var5 : shade(var5, 0.88);
         }
      } else {
         return 0;
      }
   }

   static BufferedImage sheet(BufferedImage var0) {
      BufferedImage var1 = new BufferedImage(512, 256, 2);

      for (int var2 = 0; var2 < 160; var2++) {
         for (int var3 = 0; var3 < 80; var3++) {
            int var4 = surface(var0, var3, var2);
            var1.setRGB(192 + var3, 16 + var2, var4);
            var1.setRGB(288 + (79 - var3), 16 + var2, var4);
         }
      }

      for (int var5 = 0; var5 < 160; var5++) {
         for (int var7 = 0; var7 < 16; var7++) {
            var1.setRGB(176 + var7, 16 + var5, shade(surface(var0, 0, var5), 0.76));
            var1.setRGB(272 + var7, 16 + var5, shade(surface(var0, 79, var5), 0.76));
         }
      }

      for (int var6 = 0; var6 < 16; var6++) {
         for (int var8 = 0; var8 < 80; var8++) {
            var1.setRGB(192 + var8, var6, surface(var0, var8, 0));
            var1.setRGB(272 + var8, var6, shade(surface(var0, var8, 159), 0.8));
         }
      }

      return var1;
   }

   static class_2960 register(BufferedImage var0, String var1) {
      if (var0 == null) {
         return null;
      } else {
         BufferedImage var2 = sheet(var0);
         class_1011 var3 = new class_1011(var2.getWidth(), var2.getHeight(), true);

         for (int var4 = 0; var4 < var2.getHeight(); var4++) {
            for (int var5 = 0; var5 < var2.getWidth(); var5++) {
               var3.method_61941(var5, var4, var2.getRGB(var5, var4));
            }
         }

         class_2960 var6 = class_2960.method_60655("jjth", "wings/" + var1);
         class_310.method_1551().method_1531().method_4616(var6, new class_1043(() -> "JJTH elytra", var3));
         return var6;
      }
   }

   public static class_2960 get(class_10055 var0) {
      if (Aurora.mine(var0) && !Gallery.small(var0)) {
         int var1 = Gallery.look(var0)[0];
         if (var1 < 0 || var1 > 63) {
            return null;
         } else if (var1 != 63) {
            if (builtin[var1] == null) {
               builtin[var1] = register(ClothArt.thumbnail(var1), "cape_" + var1);
            }

            return builtin[var1];
         } else {
            Link.Peer var2 = Gallery.preview(var0) ? null : Link.peer(var0);
            UUID var3 = var2 == null ? ClothArt.LOCAL : Link.who(var0);
            if (var3 == null) {
               return null;
            } else if (custom.containsKey(var3)) {
               return custom.get(var3);
            } else {
               byte[] var4 = var2 == null ? ClothArt.own() : var2.outfit().rgb();
               class_2960 var5 = register(pixels(var4), "custom_" + var3);
               if (var5 != null) {
                  custom.put(var3, var5);
               }

               return var5;
            }
         }
      } else {
         return null;
      }
   }
}
