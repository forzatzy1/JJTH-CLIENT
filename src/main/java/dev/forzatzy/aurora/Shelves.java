package dev.forzatzy.aurora;

final class Shelves {
   static void compact(Wardrobe var0, Panel var1, int var2, int var3, int var4, int[] var5) {
      int var6 = var4 == 0 ? 102 : 76;
      int var7 = var4 == 0 ? 112 : 84;

      for (int var8 = 0; var8 < var5.length; var8++) {
         int var9 = var5[var8];
         int var10 = 188 + var8 % 3 * 203;
         int var11 = 172 + var8 / 3 * var7;
         boolean var12 = var1.zone(var10, var11, 194, var6, () -> Shop.pick(var0, var9));
         Closet.choice(var1, var10, var11, 194, var6, var12, var3 == var9);
         int var13 = var4 == 0 ? 74 : 60;
         int var14 = var10 + 7;
         int var15 = var11 + (var6 - var13) / 2;
         int var10000;
         if (var9 < 31) {
            var10000 = var4 == 5 ? Back.colors[var9 - 11] : 2251394;
         } else {
            switch (var9) {
               case 31:
                  var10000 = 6568379;
                  break;
               case 32:
                  var10000 = 2721710;
                  break;
               case 33:
                  var10000 = 12928078;
                  break;
               case 34:
                  var10000 = 14647847;
                  break;
               case 35:
               case 38:
                  var10000 = 13977486;
                  break;
               case 36:
               default:
                  var10000 = 1338577;
                  break;
               case 37:
                  var10000 = 5778370;
            }
         }

         int var16 = var10000;
         Lotus.artWell(var1, var14, var15, var13, var13, var16);
         var1.thumbnail(Catalog.thumb(var9), var14, var15, var13, var13, false);
         int var17 = var14 + var13 + 6;
         int var18 = var10 + 188 - var17;
         int var19 = var11 + var6 / 2;
         String var20 = Effects.NAMES[var9];
         int var21 = var20.lastIndexOf(32);
         if (var4 == 0 && var21 > 0 && var20.length() >= 12) {
            var1.label(var20.substring(0, var21), var17, var19 - 25, 16, 15923455, true, 0, var18);
            var1.label(var20.substring(var21 + 1), var17, var19 - 6, 16, 15923455, true, 0, var18);
         } else {
            var1.label(var20, var17, var19 - 12, 16, 15923455, true, 0, var18);
         }

         int var22 = var19 + (var4 == 0 ? 21 : 13);
         if (!Purse.has(var9)) {
            Extras.coin(var1, var17 + 9, var22, 9);
            var1.label("100 coins", var17 + 23, var22, 14, 16765554, true, 0, var18 - 22);
         } else {
            boolean var23 = Styles.active(var2, var9);
            var1.dot(var17 + 4, var22, 4, var23 ? 7728836 : 7902380);
            var1.label(var23 ? "Equipped" : "Owned", var17 + 14, var22, 14, var23 ? 7728836 : 11914209, true, 0, var18 - 14);
         }
      }
   }

   static int picked(int var0, int[] var1) {
      for (int var5 : var1) {
         if (Styles.active(var0, var5)) {
            return var5;
         }
      }

      return -1;
   }

   static void draw(Wardrobe var0) {
      if (var0.tab == 8) {
         Pvp.page(var0);
      } else if (var0.tab == 7) {
         Panel var1 = var0.p;
         int var2 = Loadout.mask();
         int var3 = Extras.selected;
         int var4 = Sets.group(var3);
         int[][] var5 = Styles.all();
         Festival.tabs(var1, 188, 122, 600, Shop.GROUP, var4, var3x -> {
            int var4x = picked(var2, var5[var3x]);
            Shop.pick(var0, var4x < 0 ? var5[var3x][0] : var4x);
         }, var0);
         if (var4 == 0 || var4 == 5) {
            compact(var0, var1, var2, var3, var4, var5[var4]);
         } else if (var4 == 1) {
            boolean var6 = var1.zone(188, 172, 600, 327, () -> Shop.pick(var0, var3));
            Closet.choice(var1, 188, 172, 600, 327, var6, true);
            Lotus.artWell(var1, 206, 190, 248, 291, 6894632);
            var1.thumbnail(Catalog.thumb(var3), 215, 220, 230, 230, false);
            var1.text("WING", 481, 243, 14, 8709631, true);
            var1.text(Effects.NAMES[var3], 480, 285, 26, 15989759, true);
            var1.label(Shop.detail(var3), 481, 332, 15, 11914209, false, 0, 284);
            Shop.price(var1, 482, 421, var3, var2);
         } else {
            Catalog.cards(var0, var1, var2, var3, var4, var5[var4]);
         }

         var1.text("Equipped", 190, 529, 16, 15989759, true);
         var1.endText(Styles.count(var2) + " / 6", 785, 531, 14, 11914209);

         for (int var11 = 0; var11 < 6; var11++) {
            int var7 = picked(var2, var5[var11]);
            int var8 = var7 < 0 ? var5[var11][0] : var7;
            int var9 = 188 + 101 * var11;
            boolean var10 = var1.zone(var9, 550, 94, 44, () -> Shop.pick(var0, var9));
            var1.box(var9, 550, 94, 44, 10, var10 ? 2573665 : (var7 < 0 ? 1254977 : 1193292));
            Lotus.outline(var1.g, var9, 550, 94, 44, 10, var7 >= 0 ? -13205601 : (var10 ? -10319789 : -14402473), 1.0F);
            if (var7 < 0) {
               var1.center("+", var9 + 14, 572, 17, 11914209, true, 23);
            } else {
               var1.thumbnail(Catalog.thumb(var7), var9 + 4, 560, 24, 24, false);
            }

            var1.center(Shop.GROUP[var11], var9 + 59, 572, 13, var7 >= 0 ? 8709631 : 11914209, true, 63);
         }

         var1.button(
            188,
            616,
            293,
            44,
            Purse.busy ? "Waiting…" : (Styles.active(var2, var3) ? "Unequip" : (Purse.has(var3) ? "Equip" : "Buy for 100 coins")),
            true,
            () -> {
               if (!Purse.busy) {
                  Loadout.select(var3);
                  Shop.tryOn = false;
                  var0.plain = false;
                  var1.dirty = true;
               }
            }
         );
         var1.button(495, 616, 293, 44, "Redeem code", false, () -> var0.go(6));
         String var12 = Loadout.warning.isEmpty() ? Purse.message : Loadout.warning;
         if (var12 != null && !var12.isEmpty() && !var12.equals("Wallet synced.")) {
            var1.center(var12, 488, 682, 15, 11914209, false, 590);
         }
      }
   }
}
