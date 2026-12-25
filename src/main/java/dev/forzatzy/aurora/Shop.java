package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import java.util.function.IntConsumer;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

final class Shop {
   static final int WHITE = 15989503;
   static final int SOFT = 11914209;
   static final int BLUE = 8709631;
   static final int MINT = 7728580;
   static final int GOLD = 16766322;
   static final String[] ITEMS = new String[]{"Capes", "Shields"};
   static final String[] GROUP = new String[]{"Particles", "Wing", "Spirals", "Head", "Pets", "Back"};
   static boolean tryOn;
   static int focus = 65;
   static final String[] filters = new String[]{"Animated", "Studio", "Classic", "Custom"};
   static final int[] groups = new int[]{0, 4, 1, 2};
   static int previous;

   static void change(Wardrobe var0) { Market.clear();
      Festival.resetTab();
      Pvp.release();
      tryOn = false;
      if (var0.tab == 8) {
         Pvp.gallery = true;
         HudShelf.open();
      } else {
         if (var0.tab == 7) {
            int var1 = Loadout.mask() & 2147483647;
            tryOn = true;
            Extras.selected = var1 == 0 ? 2 : Styles.first(var1);
            var0.angle = Extras.selected != 1 && Catalog.side(Extras.selected) < 11 ? 0.0F : 180.0F;
         }

         if (var0.tab == 0 && var0.group == 3) {
            var0.angle = 0.0F;
         }
      }
   }

   static void locate(Wardrobe var0) {
      int var1 = Aurora.locker.get(0);
      var0.group = var1 == 63 ? 2 : (var1 >= 13 && var1 < 63 ? 1 : (var1 >= 0 && var1 < 13 ? 4 : 0));
      var0.page = var0.group == 1 ? (var1 - 13) / 8 : (var0.group == 4 ? var1 / 8 : (var0.group == 0 && var1 >= 64 ? idx(var1) / 8 : 0));
      previous = var0.group;
   }

   static int idx(int var0) {
      return var0 == 64 ? 10 : (var0 >= 75 ? var0 - 64 : var0 - 65);
   }

   static int length(Wardrobe var0) {
      return switch (var0.group) {
         case 0, 3 -> 21;
         case 1 -> 50;
         default -> 1;
         case 4 -> 13;
      };
   }

   static int item(Wardrobe var0, int var1) {
      return switch (var0.group) {
         case 0, 3 -> var1 == 10 ? 64 : (var1 > 10 ? var1 + 64 : 65 + var1);
         case 1 -> var1 + 13;
         default -> 63;
         case 4 -> var1;
      };
   }

   static void keyPick(Wardrobe var0, int var1) {
      if (!Festival.skip(var0, var1)) {
         int var2 = var1 - (var0.group == 0 ? 0 : (var0.group == 1 ? 13 : 63));
         if (var2 >= 0 && var2 < length(var0)) {
            int var3 = item(var0, var2);
            if (var0.group == 3) {
               wear(var0, var3);
            } else {
               var0.pick(var3);
            }
         }
      }
   }

   static void types(Panel var0, int var1, int var2, int var3, String[] var4, int var5, IntConsumer var6) {
      Festival.types(var0, var1, var2, var3, var4, var5, var6);
   }

   static void switched(Wardrobe var0, int var1) { Market.clear();
      if (var1 == 3) {
         int var2 = Loadout.shieldId();
         int var3 = Aurora.locker.get(0);
         focus = var2 >= 64 ? var2 : (var3 >= 64 ? var3 : 65);
         var0.page = idx(focus) / 8;
      } else if (var0.tab == 0 && var1 == 0 && Aurora.locker.get(0) >= 64) {
         var0.page = idx(Aurora.locker.get(0)) / 8;
      }

      var0.angle = var1 == 3 ? 0.0F : 180.0F;
      var0.plain = false;
      var0.p.dirty = true;
   }

   static void turn(Wardrobe var0, int var1) { Market.clear();
      if (!Festival.skip(var0, var1)) {
         int var2 = (length(var0) + 7) / 8;
         var0.page = var2 == 0 ? 0 : Math.floorMod(var0.page + var1, var2);
         var0.note = "";
         var0.p.dirty = true;
      }
   }

   static void wear(Wardrobe var0, int var1) {
      if (var1 >= 64) {
         focus = var1;
      }

      var0.p.dirty=true;if(!Market.choose(Market.shield(var1)))return;Loadout.shield(var1);
      var0.plain = false;
      var0.p.dirty = true;
   }

   static String name(int var0) {
      return var0 == 64 ? "ForzaTzy" : Locker.PRINTS[var0];
   }

   static void capes(Wardrobe var0) {
      if (!Festival.capes(var0)) {
         Panel var1 = var0.p;
         boolean var2 = var0.group == 3;
         if (var2) {
            var1.text("Shield skins", 189, 139, 19, 15989503, true);
            var1.endText("Look " + (Aurora.locker.slot + 1), 598, 139, 15, 11914209);
         } else {
            int var3 = var0.group == 0 ? 0 : (var0.group == 4 ? 1 : (var0.group == 1 ? 2 : 3));
            var1.segment(188, 122, 411, filters, var3, var1x -> {
               int var2x = groups[var1x];
               if (var2x != var0.group) {
                  var0.group = var2x;
                  var0.page = 0;
                  var0.note = "";
                  if (var2x == 2) {
                     Wardrobe.art[63] = null;
                  }

                  switched(var0, var2x);
               }
            });
            if (var0.group == 2) {
               var0.custom();
               return;
            }
         }

         int var14 = (length(var0) + 7) / 8;
         var0.arrow(653, 122, -1, () -> turn(var0, -1));
         var0.arrow(755, 122, 1, () -> turn(var0, 1));
         var1.center(var0.page + 1 + " / " + var14, 721, 139, 15, 15989503, true, 60);
         int var4 = var2 ? Loadout.shieldId() : Aurora.locker.get(0);

         for (int var5 = 0; var5 < 8 && 8 * var0.page + var5 < length(var0); var5++) {
            int var6 = item(var0, 8 * var0.page + var5);
            int var7 = 188 + 153 * (var5 % 4);
            int var8 = 169 + 238 * (var5 / 4);
            boolean var9 = var4 == var6;
            boolean var10 = var1.zone(var7, var8, 141, 225, () -> {
               if (var2) {
                  wear(var0, var6);
               } else {
                  var0.pick(var6);
               }
            });
            Closet.choice(var1, var7, var8, 141, 225, var10, var9);
            if (var6 >= 64) {
               int var11 = Radiance.HUE[var6 - 64];
               Closet.fade(var1.g, var7 + 9, var8 + 10, 123, 175, 9, 660005, 1055273 + ((var11 & 16579836) >> 2));
               int var12 = var2 ? 89 : 102;
               Dragon var13 = Dragon.art(var6, var2);
               var1.thumbnail(var13.still, var7 + (141 - var12) / 2, var8 + 16, var12, 163, false);
            } else {
               if (Wardrobe.art[var6] == null) {
                  Wardrobe.art[var6] = Dragon.thumb(var6);
               }

               var1.box(var7 + 17, var8 + 13, 107, 168, 8, 528159);
               var1.thumbnail(Wardrobe.art[var6], var7 + 20, var8 + 16, 101, 162, var6 >= 13 && var6 < 63);
            }

            if (var9) {
               var1.dot(var7 + 118, var8 + 21, 12, 8709631);
               var1.line(1057079, 2.6F, var7 + 113, var8 + 21, var7 + 117, var8 + 25, var7 + 123, var8 + 18);
            }

            int sku=var2?Market.shield(var6):Market.cape(var6); if(!Market.has(sku)){var1.box(var7+13,var8+150,115,29,8,0x142336);var1.center(Market.label(sku),var7+70,var8+164,14,0xffd369,true,112);}
            var1.center(name(var6), var7 + 70, var8 + 201, 15, var9 ? 8709631 : 15989503, true, 126);
         }

         var1.center(
            !Market.note.isEmpty()?Market.note:var2
               ? (Loadout.warning.isEmpty() ? "Hold a plain shield in either hand. Banner shields keep their design." : Loadout.warning)
               : (var0.group == 0 ? "Animated capes also style your elytra." : "Scroll or use the arrows to browse"),
            488,
            678,
            15,
            11914209,
            false,
            592
         );
      }
   }

   static boolean isShield(Wardrobe var0) {
      return var0.tab == 0 && var0.group == 3;
   }

   static void preview(Wardrobe var0) {
      if (!Festival.preview(var0)) {
         if (!isShield(var0)) {
            var0.preview();
         } else {
            Panel var1 = var0.p;
            boolean var2 = Loadout.shieldId() == focus;
            var1.card(811, 122, 377, 578);
            var1.text("Item preview", 835, 156, 19, 15989503, true);
            var1.box(1050, 141, 114, 29, 10, var2 ? 1394751 : 2438480);
            var1.center(var2 ? "Equipped" : "Preview", 1107, 155, 14, var2 ? 7728580 : 11914209, true, 105);
            int var3 = Radiance.HUE[focus - 64];
            Closet.fade(var1.g, 826, 186, 347, 407, 12, 1055538, 1053738 + ((var3 & 16316664) >> 3));
            var1.ring(999, 565, 113, 13, var3, 1.4F);
            var1.ring(999, 565, 93, 9, 8558509, 1.0F);
            var1.center(name(focus), 999, 622, 20, 15989503, true, 314);
            var1.button(835, 649, 155, 36, Market.has(Market.cape(focus))?"Match cape":Market.label(Market.cape(focus)), false, () -> {
               var0.pick(focus);if(!Market.has(Market.cape(focus)))return;
               var0.group = 0;
               var0.page = idx(focus) / 8;
               switched(var0, 0);
            });
            var1.button(1001, 649, 163, 36, var2 ? "Reset to vanilla" : Market.has(Market.shield(focus))?"Apply skin":Market.label(Market.shield(focus)), !var2, () -> wear(var0, var2 ? -1 : focus));
         }
      }
   }

   static void show(class_332 var0, int var1, int var2, int var3, int var4, float var5, boolean var6) {
      if (class_310.method_1551().field_1755 instanceof Wardrobe var7 && isShield(var7)) {
         class_2960 var10 = Dragon.art(focus, true).texture(false);
         int var9 = Math.round(var4 * 6.0F / 11.0F);
         var0.method_25302(class_10799.field_56883, var10, var1 + (var3 - var9) / 2, var2 - var4 / 22, 0.0F, 0.0F, var9, var4, 192, 352, 192, 352);
      } else {
         Gallery.show(var0, var1, var2, var3, var4, var5, var6);
      }
   }

   static void pick(Wardrobe var0, int var1) {
      Extras.selected = var1;
      tryOn = true;
      var0.plain = false;
      var0.angle = var1 != 1 && Catalog.side(var1) < 11 ? 0.0F : 180.0F;
      var0.p.dirty = true;
   }

   static BufferedImage thumb(int var0) {
      return Catalog.thumb(var0);
   }

   static String status(int var0, int var1) {
      return (var1 & 1 << var0) != 0 ? "Equipped" : (Purse.has(var0) ? "Owned" : "100 coins");
   }

   static void price(Panel var0, int var1, int var2, int var3, int var4) {
      if (!Purse.has(var3)) {
         Extras.coin(var0, var1 + 11, var2, 11);
         var0.text("100 coins", var1 + 31, var2, 16, 16766322, true);
      } else {
         boolean var5 = (var4 & 1 << var3) != 0;
         var0.dot(var1 + 4, var2, 4, var5 ? 7728580 : 7902380);
         var0.text(status(var3, var4), var1 + 16, var2, 15, var5 ? 7728580 : 11914209, true);
      }
   }

   static String detail(int var0) {
      return switch (var0) {
         case 0 -> "Hearts spiral around you.";
         case 1 -> "Golden wings fan out behind you.";
         case 8 -> "Stars circle above your head.";
         default -> "A little wisp flies by your side.";
      };
   }

   static void particles(Wardrobe var0) {
      if (!Festival.particles(var0)) {
         Shelves.draw(var0);
      }
   }

   static String caption(String var0, Wardrobe var1) {
      if (var1.plain) {
         return "Skin only";
      } else {
         return var1.tab == 7 ? Effects.NAMES[Extras.selected] : var0;
      }
   }

   static void actions(Wardrobe var0) {
      if (!Festival.open(var0)) {
         if (var0.tab == 7) {
            Extras.previewActions(var0);
         }
      }
   }
}
