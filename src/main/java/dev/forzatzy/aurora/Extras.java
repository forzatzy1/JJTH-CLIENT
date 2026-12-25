package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Arrays;
import javax.imageio.ImageIO;
import net.minecraft.class_11908;
import net.minecraft.class_310;
import net.minecraft.class_332;

final class Extras {
   static final int WHITE = 15987199;
   static final int GRAY = 11052479;
   static final int FADE = 8420759;
   static final int PURPLE = 9722367;
   static final int LILAC = 12953599;
   static final int CARD = 1776168;
   static final int EDGE = 2960189;
   static final int HOVER = 3157056;
   static final int ACTIVE = 4468583;
   static final int GOLD = 16765800;
   static boolean wheel;
   static int group;
   static int ring;
   static int editing = -1;
   static int selected;
   static int bind;
   static BufferedImage logo;
   static final int[] DX = new int[]{0, 1, 2, 0, 2, 0, 1, 2};
   static final int[] DY = new int[]{0, 0, 0, 1, 1, 2, 2, 2};

   static void reset() {
      wheel = false;
      bind = 0;
      ring = 0;
      group = 0;
      editing = -1;
      selected = Math.max(0, Purse.active);
   }

   static String[] plus(String[] var0, String var1) {
      String[] var2 = Arrays.copyOf(var0, var0.length + 1);
      var2[var0.length] = var1;
      return var2;
   }

   static int allow(int var0) {
      return var0 == 7 ? 1 : var0;
   }

   static void crystal(Panel var0, int var1, int var2, int var3) {
      for (int var4 = 0; var4 < 6; var4++) {
         double var5 = var4 * Math.PI / 3.0;
         int var7 = (int)Math.round(Math.sin(var5) * var3);
         int var8 = (int)Math.round(Math.cos(var5) * var3);
         var0.line(12052735, 1.5F, var1, var2, var1 + var7, var2 + var8);

         for (int var12 : new int[]{-1, 1}) {
            int var13 = (int)Math.round(0.78 * var7 + 0.32 * var12 * var8);
            int var14 = (int)Math.round(0.78 * var8 - 0.32 * var12 * var7);
            var0.line(12052735, 1.4F, var1 + var7 / 2, var2 + var8 / 2, var1 + var13, var2 + var14);
         }
      }

      var0.dot(var1, var2, 2, 16777215);
   }

   static void brand(Wardrobe var0) {
      if (logo == null) {
         try (InputStream var1 = Extras.class.getResourceAsStream("/assets/jjth/textures/icon256.png")) {
            logo = ImageIO.read(var1);
         } catch (Exception var6) {
         }
      }

      crystal(var0.p, 30, 32, 10);
      crystal(var0.p, 123, 43, 8);
      var0.p.dot(39, 54, 2, 12776959);
      var0.p.dot(112, 20, 2, 10018815);
      var0.p.thumbnail(logo, 47, 7, 65, 65, false);
      var0.p.center("JJTH Client", 79, 85, 18, 15987199, true, 129);
   }

   static void nav(Panel var0, int var1, int var2, int var3, int var4) {
      if (var1 != 7) {
         var0.icon(var1, var2, var3, var4);
      } else {
         var0.line(
            var4,
            1.8F,
            var2 - 8,
            var3,
            var2 - 2,
            var3 - 2,
            var2,
            var3 - 10,
            var2 + 2,
            var3 - 2,
            var2 + 8,
            var3,
            var2 + 2,
            var3 + 2,
            var2,
            var3 + 10,
            var2 - 2,
            var3 + 2,
            var2 - 8,
            var3
         );
         var0.dot(var2 + 9, var3 - 8, 2, var4);
         var0.dot(var2 - 9, var3 + 7, 2, var4);
      }
   }

   static void coin(Panel var0, int var1, int var2, int var3) {
      var0.dot(var1, var2, var3, 10444824);
      var0.dot(var1, var2 - 1, var3 - 1, 16764749);
      var0.dot(var1, var2 - 1, var3 - 4, 15045653);
      var0.dot(var1, var2, var3 - 5, 16759849);
      var0.center("J", var1, var2, var3 + 2, 6895878, true, var3 + 1);
      var0.dot(var1 - 5, var2 - var3 + 4, 2, 16773035);
   }

   static void footer(Wardrobe var0) {
      Panel var1 = var0.p;
      boolean var2 = var1.zone(805, 736, 225, 46, () -> var0.go(6));
      Closet.fade(var1.g, 805, 736, 225, 46, 13, var2 ? 5850664 : 3484965, var2 ? 4142109 : 2499364);
      Closet.edge(var1.g, 805, 736, 225, 46, 13, var2 ? 16765800 : 6574135);
      coin(var1, 833, 759, 16);
      var1.center(Purse.price() + " coins", 924, 758, 17, 16765800, true, 141);
      var1.line(16765800, 1.9F, 1004, 754, 1009, 759, 1004, 764);
   }

   static void rewards(Wardrobe var0) {
      Panel var1 = var0.p;
      var1.text("JJTH COINS", 191, 418, 15, 11052479, true);
      var1.card(188, 445, 1000, 247);
      coin(var1, 236, 491, 21);
      var1.text(Purse.price() + " coins", 271, 491, 26, 15987199, true);
      var1.endText(Purse.server ? "Server wallet" : "Local wallet", 1158, 491, 15, 12953599);
      var1.text(
         Purse.server
            ? "Redeem once on this server. Only enter codes on a server you trust."
            : "Team codes give 999,999 coins once per account. Purchases save on this device.",
         215,
         534,
         16,
         11052479,
         false
      );
      var1.zone(215, 569, 411, 54, () -> {
         var0.edit = true;
         var0.p.dirty = true;
      });
      var1.box(215, 569, 411, 54, 15, var0.edit ? 9722367 : 2960189);
      var1.box(217, 571, 407, 50, 13, 1052441);
      String var2 = var0.code.isEmpty() && !var0.edit ? "Enter a JJTH code" : var0.code + (var0.edit ? "|" : "");
      var1.label(var2, 232, 596, 18, var0.edit ? 15987199 : 11052479, false, 0, 377);
      var1.button(646, 573, 137, 46, Purse.busy ? "Waiting…" : "Redeem", true, () -> redeem(var0));
      var1.button(795, 573, 108, 46, "Sync", false, () -> Purse.send("sync"));
      var1.button(921, 573, 235, 46, "Browse particles", false, () -> var0.go(7));
      var1.label(Purse.message, 215, 656, 16, Purse.message.startsWith("+") ? 16765800 : 12953599, true, 0, 915);
   }

   static void redeem(Wardrobe var0) {
      if (!Purse.busy) {
         String var1 = Bank.normalize(var0.code);
         if (Rewards.team(var1)||Bank.accepts(var1)) {
            Purse.send("redeem " + var1);
            var0.edit = false;
            var0.code = "";
         } else {
            var0.edit = true;
            Purse.message = "Invalid or retired JJTH code.";
         }

         var0.p.dirty = true;
      }
   }

   static String caption(String var0, Wardrobe var1) {
      return Shop.caption(var0, var1);
   }

   static void previewActions(Wardrobe var0) {
      if (var0.tab == 7) {
         Panel var1 = var0.p;
         var1.box(828, 646, 338, 46, 6, 1122874);
         var1.button(834, 651, 151, 34, var0.plain ? "Show effect" : "Skin only", var0.plain, () -> {
            var0.plain = !var0.plain;
            var1.dirty = true;
         });
         var1.button(1001, 651, 160, 34, "Reset view", false, () -> {
            var0.angle = 0.0F;
            var0.plain = false;
            var1.dirty = true;
         });
      }
   }

   static void particles(Wardrobe var0) {
      Shop.particles(var0);
   }

   static void pick(Wardrobe var0, int var1) {
      if (var1 >= 0 && var1 < 43) {
         if (editing >= 0) {
            Prefs.slots[editing] = var1;
            Prefs.save();
            editing = -1;
            wheel = true;
         }

         var0.play(var1);
      }
   }

   static void select(Wardrobe var0, int var1) {
      int var2 = wheel ? Prefs.slots[ring * 8 + var1] : group * 8 + var1;
      if (wheel) {
         if (var2 < 0) {
            edit(var0, var1);
            return;
         }

         var0.play(var2);
         var0.method_25419();
      } else {
         pick(var0, var2);
      }
   }

   static void edit(Wardrobe var0, int var1) {
      editing = ring * 8 + var1;
      wheel = false;
      group = 0;
      var0.p.dirty = true;
   }

   static void turn(Wardrobe var0, int var1) {
      if (wheel) {
         ring = Math.floorMod(ring + var1, 3);
      } else {
         group = Math.floorMod(group + var1, 6);
      }

      var0.p.dirty = true;
   }

   static void emotes(Wardrobe var0) {
      Panel var1 = var0.p;
      int var2 = wheel ? ring : group;
      String var3 = wheel ? "EMOTE WHEEL" : (editing >= 0 ? "CHOOSE FOR SLOT " + (editing % 8 + 1) : "43 EMOTES");
      var1.text(var3, 190, 139, wheel ? 19 : 15, wheel ? 15987199 : 11052479, true);
      var0.arrow(397, 122, -1, () -> turn(var0, -1));
      var0.arrow(510, 122, 1, () -> turn(var0, 1));
      var1.center(Moves.page(var2 + 1), 471, 139, 15, 12953599, true, 72);
      var1.button(603, 120, 185, 38, wheel ? "All emotes" : (editing >= 0 ? "Cancel" : "Emote wheel"), false, () -> {
         wheel = !wheel;
         editing = -1;
         var1.dirty = true;
      });
      if (wheel) {
         for (int var11 = 0; var11 < 8; var11++) {
            int var12 = var11;
            int var13 = 188 + DX[var11] * 203;
            int var14 = 170 + DY[var11] * 161;
            int var15 = Prefs.slots[ring * 8 + var11];
            boolean var16 = var1.zone(var13, var14, 192, 148, () -> select(var0, var12));
            Closet.choice(var1, var13, var14, 192, 148, var16, var0.emote >= 0 && var15 == var0.emote);
            var1.box(var13 + 9, var14 + 9, 25, 25, 8, 728116);
            var1.center(var12 + 1 + "", var13 + 21, var14 + 21, 13, 12953599, true, 21);
            if (var15 < 0) {
               var1.center("+", var13 + 96, var14 + 62, 32, 12953599, true, 160);
            }

            var1.center(var15 < 0 ? "Assign emote" : Locker.DANCES[var15], var13 + 96, var14 + 128, 15, 15987199, true, 174);
            if (var15 >= 0) {
               boolean var17 = var1.zone(var13 + 151, var14 + 6, 35, 31, () -> edit(var0, var12));
               var1.box(var13 + 154, var14 + 9, 29, 25, 8, var17 ? 2376818 : 728116);
               var1.center("•••", var13 + 168, var14 + 21, 14, var17 ? 16765800 : 12953599, true, 27);
            }
         }

         var1.center("Wheel " + (ring + 1), 487, 384, 19, 15987199, true, 184);
         var1.button(429, 412, 116, 38, "Stop", false, () -> {
            EmoteCamera.leave();
            var0.emote = -1;
            var1.dirty = true;
         });
         var1.center("Click to play. Use ••• to change or remove an emote.", 488, 677, 15, 11052479, false, 575);
         ItemPage.soundButton(var1);
      } else {
         for (int var4 = 0; var4 < 8; var4++) {
            int var5 = group * 8 + var4;
            if (var5 >= 43) {
               break;
            }

            int var6 = 188 + var4 % 2 * 307;
            int var7 = 169 + var4 / 2 * 121;
            boolean var8 = var1.zone(var6, var7, 293, 108, () -> pick(var0, var5));
            boolean var9 = var0.emote == var5;
            Closet.choice(var1, var6, var7, 293, 108, var8, var9);
            var1.box(var6 + 10, var7 + 10, 76, 88, 11, 596526);
            if (Aurora.locker.reduce) {
               var1.dot(var6 + 46, var7 + 54, 25, var9 ? 9722367 : 3814989);
               var1.line(15987199, 2.3F, var6 + 42, var7 + 46, var6 + 54, var7 + 54, var6 + 42, var7 + 62, var6 + 42, var7 + 46);
            } else {
               var1.ring(var6 + 48, var7 + 86, 23, 4, 4419992, 1.3F);
            }

            var1.label(Locker.DANCES[var5], var6 + 102, var7 + 42, 19, 15987199, true, 0, 181);
            var1.text(editing >= 0 ? "Assign to slot" : (var9 ? "Playing" : "Preview"), var6 + 102, var7 + 71, 14, var9 ? 12953599 : 11052479, false);
            if (var9) {
               for (int var10 = 0; var10 < 3; var10++) {
                  var1.box(var6 + 255 + 6 * var10, var7 + 66 - (var10 == 1 ? 3 : 0), 3, var10 == 1 ? 16 : 10, 1, 12953599);
               }
            } else {
               var1.line(var8 ? 15987199 : 12953599, 2.1F, var6 + 263, var7 + 65, var6 + 272, var7 + 71, var6 + 263, var7 + 77, var6 + 263, var7 + 65);
            }
         }

         if (editing < 0) {
            var1.center("", 488, 677, 15, 11052479, false, 575);
         } else {
            var1.button(376, 659, 224, 39, "Remove from wheel", false, () -> {
               Prefs.slots[editing] = -1;
               editing = -1;
               wheel = true;
               Prefs.save();
               var1.dirty = true;
            });
         }

         ItemPage.soundButton(var1);
      }
   }

   static void players(Wardrobe var0, class_332 var1) {
      if (var0.tab == 2 && (wheel || !Aurora.locker.reduce)) {
         for (int var2 = 0; var2 < 8; var2++) {
            int var3 = wheel ? Prefs.slots[ring * 8 + var2] : group * 8 + var2;
            if (var3 >= 0 && var3 < 43) {
               if (wheel) {
                  var0.p.player(var1, 188 + DX[var2] * 203 + 28, 170 + DY[var2] * 161 + 4, 136, 112, 0.0F, true);
               } else {
                  var0.p.player(var1, 188 + var2 % 2 * 307 + 11, 169 + var2 / 2 * 121 + 14, 74, 77, 0.0F, true);
               }

               if (Gallery.main != null) {
                  int[] var4 = Locker.initial(-1);
                  var4[3] = var3;
                  Dance.previews.put(Gallery.main, var4);
               }
            }
         }
      }
   }

   static String keyName(int var0) {
      if ((var0 < 65 || var0 > 90) && (var0 < 48 || var0 > 57)) {
         return switch (var0) {
            case 340 -> "Left Shift";
            case 341 -> "Left Ctrl";
            default -> "Key " + var0;
            case 344 -> "Right Shift";
            case 345 -> "Right Ctrl";
         };
      } else {
         return Character.toString(var0);
      }
   }

   static void binds(Wardrobe var0) {
      Panel var1 = var0.p;
      var1.box(535, 173, 634, 53, 12, 1776168);
      var1.button(552, 179, 281, 40, bind == 1 ? "Press a key…" : "GUI   /   " + keyName(Prefs.key), false, () -> {
         bind = 1;
         var1.dirty = true;
      });
      var1.button(847, 179, 311, 40, bind == 2 ? "Press a key…" : "Emote wheel   /   " + keyName(Prefs.quick), false, () -> {
         bind = 2;
         var1.dirty = true;
      });
   }

   static boolean key(Wardrobe var0, class_11908 var1) {
      int var2 = var1.comp_4795();
      if (CapeEditor.active(var0) != null && var2 == 256) {
         CapeEditor.cancel(var0);
         return true;
      } else if (var0.edit) {
         return var0.baseKey(var1);
      } else if (bind > 0 && var0.tab == 5) {
         if (var2 == 256) {
            bind = 0;
         } else if (var2 >= 32 && var2 <= 348 && var2 != 257 && var2 != 258 && var2 != (bind == 1 ? Prefs.quick : Prefs.key)) {
            if (bind == 1) {
               Prefs.key = var2;
            } else {
               Prefs.quick = var2;
            }

            Prefs.save();
            bind = 0;
         }

         var0.p.dirty = true;
         return true;
      } else if (var2 == Prefs.quick) {
         class_310.method_1551().method_1507(new QuickWheel());
         return true;
      } else {
         if (var0.tab == 2) {
            if (var2 == 266 || var2 == 267) {
               turn(var0, var2 == 267 ? 1 : -1);
               return true;
            }

            if (var2 >= 49 && var2 <= 56) {
               select(var0, var2 - 49);
               return true;
            }
         }

         return var0.baseKey(var1);
      }
   }

   static boolean scroll(Wardrobe var0, double var1, double var3, double var5, double var7) {
      if (CapeEditor.scroll(var0, var1, var3, var7)) {
         return true;
      } else if (var0.tab == 2 && var7 != 0.0) {
         turn(var0, var7 > 0.0 ? -1 : 1);
         return true;
      } else {
         return var0.baseScroll(var1, var3, var5, var7);
      }
   }

   static void change(Wardrobe var0) {
      bind = 0;
      editing = -1;
      if (var0.tab == 7) {
         var0.angle = 0.0F;
         selected = Math.max(0, Purse.active);
      }

      Shop.change(var0);
   }
}
