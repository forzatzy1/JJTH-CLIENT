package dev.forzatzy.aurora;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D.Double;
import java.util.function.IntConsumer;

final class Closet {
   static final int INK = 15989247;
   static final int SOFT = 11913953;
   static final int SKY = 8709631;
   static final int DARK = 532791;
   static final int LINE = 2638690;
   static final String[] pages = Sets.add(new String[]{"Cosmetics", "Animation", "Emotes", "Display", "Performance", "Controls", "Wallet", "Particles"}, "PvP");
   static final String[] about = Sets.add(
      new String[]{
         "Choose a cape or shield.",
         "Adjust how your cape moves and catches the light.",
         "Preview a move or customize your emote wheel.",
         "Choose which cosmetics you share and see.",
         "Adjust graphics and the in-game display.",
         "Set your shortcuts and Discord activity.",
         "Manage your looks and redeem coins.",
         "Equip a pet and choose your particle effects."
      },
      "Select an item to adjust its size in your world."
   );

   static void color(Panel var0, int var1) {
      int var2 = switch (var1) {
         case 1052441 -> 595239;
         case 1117980 -> 396829;
         case 1776168 -> 1320767;
         case 2368049, 3157056 -> 2112604;
         case 2434098, 2631221, 2960189, 3157568 -> 2638690;
         case 2762046 -> 2310239;
         case 3814989 -> 3363184;
         case 3881288 -> 4682643;
         case 4405087 -> 5540538;
         case 4468583 -> 1591146;
         case 5521524 -> 7588587;
         case 7431052 -> 7847644;
         case 8420759 -> 9678538;
         case 9722367 -> 3190506;
         case 11052479 -> 11913953;
         case 12953599, 14074623 -> 8709631;
         case 15987199 -> 15989247;
         default -> var1;
      };
      var0.g.setColor(new Color(var2));
   }

   static int fontSize(int var0) {
      return var0 >= 12 && var0 <= 15 ? var0 + 1 : var0;
   }

   static void fade(Graphics2D var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var0.setPaint(new GradientPaint(var1, var2, new Color(var6), var1, var2 + var4, new Color(var7)));
      var0.fillRoundRect(var1, var2, var3, var4, 2 * var5, 2 * var5);
   }

   static void edge(Graphics2D var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.setColor(new Color(var6));
      var0.setStroke(new BasicStroke(1.1F));
      var0.draw(new Double(var1 + 0.55, var2 + 0.55, var3 - 1.1, var4 - 1.1, var5 * 2, var5 * 2));
   }

   static void card(Panel var0, int var1, int var2, int var3, int var4) {
      Lotus.card(var0, var1, var2, var3, var4);
   }

   static void choice(Panel var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6) {
      Lotus.choice(var0, var1, var2, var3, var4, var5, var6);
   }

   static void button(Panel var0, int var1, int var2, int var3, int var4, String var5, boolean var6, Runnable var7) {
      Lotus.button(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   static void segment(Panel var0, int var1, int var2, int var3, String[] var4, int var5, IntConsumer var6) {
      Lotus.segment(var0, var1, var2, var3, var4, var5, var6);
   }

   static void switcher(Panel var0, int var1, int var2, boolean var3, Runnable var4) {
      boolean var5 = var0.zone(var1, var2 - 6, 58, 42, var4);
      fade(var0.g, var1, var2, 58, 30, 15, var3 ? (var5 ? 9301503 : 5035519) : 4218491, var3 ? 1605075 : 2967138);
      edge(var0.g, var1, var2, 58, 30, 15, var3 ? 8579071 : (var5 ? 9882097 : 5468299));
      int var6 = var1 + (var3 ? 43 : 15);
      var0.dot(var6, var2 + 16, 11, 2511226);
      var0.dot(var6, var2 + 15, 11, 16121087);
      if (var3) {
         var0.line(1204891, 2.0F, var6 - 5, var2 + 15, var6 - 1, var2 + 19, var6 + 5, var2 + 12);
      }
   }

   static void arrow(Wardrobe var0, int var1, int var2, int var3, Runnable var4) {
      Panel var5 = var0.p;
      boolean var6 = var5.zone(var1, var2, 34, 34, var4);
      var5.box(var1, var2, 34, 34, 11, var6 ? 3169663 : 1585229);
      edge(var5.g, var1, var2, 34, 34, 11, var6 ? 8709631 : 3430264);
      var5.line(var6 ? 8709631 : 15989247, 2.3F, var1 + 17 - var3 * 2, var2 + 12, var1 + 17 + var3 * 3, var2 + 17, var1 + 17 - var3 * 2, var2 + 22);
   }

   static void gradient(Panel var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var3 == 351 && var4 == 407) {
         stage(var0.g, var1, var2);
      } else {
         boolean var7 = var5 == 3746131;
         boolean var8 = var5 == 3156031;
         if (var3 >= 137 && var3 <= 139 && var4 >= 221 && var4 <= 223) {
            fade(var0.g, var1, var2, var3, var4, 17, var7 ? 2380663 : (var8 ? 2377576 : 1651021), var7 ? 1067116 : (var8 ? 1324629 : 991287));
         } else {
            fade(var0.g, var1, var2, var3, var4, 17, var5, var6);
         }
      }
   }

   static void stage(Graphics2D var0, int var1, int var2) {
      Pond.stage(var0, var1, var2);
   }

   static void frame(Wardrobe var0) {
      Panel var1 = var0.p;
      Graphics2D var2 = var1.g;
      var2.setClip(new Double(2.0, 2.0, 1216.0, 800.0, 68.0, 68.0));
      fade(var2, 2, 2, 1216, 800, 34, 859185, 594981);
      var2.setColor(new Color(926267));
      var2.fillRect(2, 2, 156, 800);
      var1.box(157, 2, 1, 800, 0, 2638690);
      var1.box(188, 104, 1000, 1, 0, 2638690);
      var2.setClip(null);
      Lotus.brand(var0);

      for (int var3 = 0; var3 < 9; var3++) {
         int var4 = var3;
         int var5 = 110 + 69 * var3;
         boolean var6 = var0.tab == var3;
         boolean var7 = var1.zone(14, var5, 130, 67, () -> var0.go(var4));
         int var8 = var6 ? 8709631 : (var7 ? 15989247 : 11913953);
         if (var6) {
            fade(var2, 12, var5 + 1, 133, 65, 15, 1723249, 1587286);
            edge(var2, 12, var5 + 1, 133, 65, 15, 3635617);
            var1.box(12, var5 + 19, 4, 33, 2, 8709631);
         } else if (var7) {
            var1.box(12, var5 + 1, 133, 65, 15, 1717329);
         }

         if (var3 == 6) {
            edge(var2, 68, var5 + 16, 23, 16, 4, var8);
            var1.line(var8, 1.7F, 70, var5 + 16, 84, var5 + 12, 85, var5 + 16);
            var1.box(82, var5 + 21, 10, 6, 2, var8);
            var1.dot(85, var5 + 24, 1, 532791);
         } else {
            Pvp.nav(var1, var3, 79, var5 + 24, var8);
         }

         var1.center(pages[var3], 79, var5 + 48, 14, var8, true, 122);
      }

      var1.center("V1.0.0", 79, 763, 14, 9154254, true, 120);
      var1.text(pages[var0.tab], 189, 43, 32, 15989247, true);
      var1.label(about[var0.tab], 190, 69, 15, 11913953, false, 0, 570);
      boolean var9 = var1.zone(1153, 22, 41, 41, var0::method_25419);
      var1.box(1153, 22, 41, 41, 13, var9 ? 6894921 : 1650764);
      var1.line(var9 ? 16759756 : 11913953, 2.0F, 1167, 36, 1179, 48);
      var1.line(var9 ? 16759756 : 11913953, 2.0F, 1179, 36, 1167, 48);
      if (var0.tab == 0) {
         Shop.types(var1, 785, 26, 346, Wardrobe.FILTERS, var0.group, var1x -> {
            var0.group = var1x;
            var0.page = 0;
            var0.note = "";
            if (var1x == 2) {
               Wardrobe.art[63] = null;
            }

            Shop.switched(var0, var1x);
         });
      } else if (var0.tab == 4) {
         var1.button(971, 25, 155, 35, "Undo changes", false, var0::undoGame);
      } else {
         Pvp.profiles(var1, 878, 26, 250, new String[]{"Look 1", "Look 2", "Look 3"}, Aurora.locker.slot, var1x -> var0.cycle(var1x - Aurora.locker.slot), var0);
      }

      Extras.particles(var0);
   }
}
