package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;

final class Catalog {
   static final String[] extra = new String[]{
      "Amethyst", "Ember Riff", "Love Note", "Midnight Melody", "Enchanted Book", "Moon Clouds", "Cherry Blossom", "Rose Starlight", "Candy Hearts"
   };
   static final int[] tone = new int[]{7621560, 9589420, 13338442, 14895489, 12139873, 13973118};
   static final BufferedImage[] images = new BufferedImage[25];

   static String[] extend(String[] var0) {
      for (String var4 : extra) {
         var0 = Sets.add(var0, var4);
      }

      return var0;
   }

   static int side(int var0) {
      return Styles.side(var0);
   }

   static BufferedImage thumb(int var0) {
      if (var0 >= 31) {
         return Radiant.icon(var0);
      } else if (var0 >= 25) {
         return PetSides.icon(var0);
      } else if (var0 < 11) {
         return var0 == 10 ? Hearts.icon : (var0 == 8 ? Sprites.halo : (var0 == 9 ? Sprites.pet : (var0 == 1 ? Sprites.wings : Effects.thumb(var0))));
      } else {
         if (images[var0] == null) {
            images[var0] = Orbit.read(var0 == 18 ? "love" : (var0 >= 19 ? "sp" + (var0 - 19) : "icon" + (var0 - 11)));
         }

         return images[var0];
      }
   }

   static void cards(Wardrobe var0, Panel var1, int var2, int var3, int var4, int[] var5) {
      for (int var6 = 0; var6 < var5.length; var6++) {
         int var7 = var5[var6];
         boolean var8 = var7 == var3;
         if (var4 == 3) {
            int var9 = 188 + var6 * 204;
            boolean var10 = var1.zone(var9, 172, 192, 327, () -> Shop.pick(var0, var7));
            Closet.choice(var1, var9, 172, 192, 327, var10, var8);
            Lotus.artWell(var1, var9 + 10, 183, 172, 172, var7 == 18 ? 12138346 : (var7 == 8 ? 11170360 : 11088459));
            int var11 = var7 == 18 ? 86 : 152;
            var1.thumbnail(thumb(var7), var9 + 10, 269 - var11 / 2, 172, var11, false);
            var1.center(Effects.NAMES[var7], var9 + 96, 385, 18, 15989503, true, 178);
            var1.center(var7 == 18 ? "A note above you" : (var7 == 8 ? "Orbiting stars" : "Five pulsing hearts"), var9 + 96, 413, 14, 11914209, false, 173);
            Shop.price(var1, var9 + 19, 456, var7, var2);
         } else {
            boolean var16 = var5.length > 6;
            int var17 = 188 + 307 * (var6 % 2);
            int var18 = 172 + var6 / 2 * (var16 ? 84 : 112);
            int var12 = var16 ? 76 : 102;
            boolean var13 = var1.zone(var17, var18, 293, var12, () -> Shop.pick(var0, var7));
            Closet.choice(var1, var17, var18, 293, var12, var13, var8);
            int var14 = var4 == 5 ? Back.colors[var7 - 11] : (var4 == 2 ? (var7 == 0 ? 12400218 : tone[var7 - 19]) : 1848146);
            Lotus.artWell(var1, var17 + 7, var18 + 7, var12 - 14, var12 - 14, var14);
            var1.thumbnail(thumb(var7), var17 + 7, var18 + 7, var12 - 14, var12 - 14, false);
            var1.label(Effects.NAMES[var7], var17 + var12 + 1, var18 + var12 / 2 - 11, 17, 15989503, true, 0, 283 - var12);
            Shop.price(var1, var17 + var12 + 1, var18 + var12 / 2 + 16, var7, var2);
         }
      }

      if (var5.length == 7) {
         if (var4 == 4) {
            PetSides.control(var1, var3);
            return;
         }

         var1.box(495, 424, 293, 76, 13, 794679);
         int var15 = var2 & Sets.groupMask(var3);
         var1.text("Equipped", 515, 447, 14, 8709631, true);
         var1.label(var15 == 0 ? "None" : Effects.NAMES[Integer.numberOfTrailingZeros(var15)], 515, 476, 17, 15989503, true, 0, 248);
      }
   }
}
