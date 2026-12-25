package dev.forzatzy.aurora;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

final class Sprites {
   static final BufferedImage halo = halo();
   static final BufferedImage pet = pet(false);
   static final BufferedImage flutter = pet(true);
   static final BufferedImage wings = wings();
   static final Dragon.Skin h = new Dragon.Skin("star_halo");
   static final Dragon.Skin p = new Dragon.Skin("wisp");
   static final Dragon.Skin q = new Dragon.Skin("flutter");
   static final Dragon.Skin w = new Dragon.Skin("solar");

   static BufferedImage tile(int var0) {
      return new BufferedImage(var0, var0, 2);
   }

   static void star(Graphics2D var0, int var1, int var2, int var3, Color var4) {
      var0.setColor(var4);
      var0.fillPolygon(
         new int[]{var1, var1 + 2, var1 + var3, var1 + 2, var1, var1 - 2, var1 - var3, var1 - 2},
         new int[]{var2 - var3 - 2, var2 - 2, var2, var2 + 2, var2 + var3 + 2, var2 + 2, var2, var2 - 2},
         8
      );
      var0.setColor(Color.WHITE);
      var0.fillRect(var1 - 1, var2 - 1, 3, 3);
   }

   static BufferedImage halo() {
      BufferedImage var0 = tile(96);
      Graphics2D var1 = var0.createGraphics();
      var1.setStroke(new BasicStroke(7.0F));
      var1.setColor(new Color(104, 57, 255, 75));
      var1.drawOval(7, 35, 81, 23);
      var1.setStroke(new BasicStroke(3.0F));
      var1.setColor(new Color(9730815));
      var1.drawOval(7, 35, 81, 23);
      var1.setStroke(new BasicStroke(1.0F));
      var1.setColor(new Color(11397631));
      var1.drawOval(7, 34, 81, 23);

      for (int var2 = 0; var2 < 12; var2++) {
         star(
            var1,
            (int)(47.0 + 41.0 * Math.cos(var2 * Math.PI / 6.0)),
            (int)(46.0 + 12.0 * Math.sin(var2 * Math.PI / 6.0)),
            var2 == 3 ? 9 : (var2 % 3 == 0 ? 6 : 3),
            new Color(var2 % 3 == 0 ? 16766053 : 9435135)
         );
      }

      star(var1, 32, 25, 4, new Color(9435135));
      star(var1, 68, 18, 5, new Color(16769428));
      var1.dispose();
      return var0;
   }

   static BufferedImage pet(boolean var0) {
      BufferedImage var1 = tile(32);
      int[] var2 = new int[]{0, -14346425, -11255361, -7244801, -6365185, -327681, -31269, -11451255};
      String[] var3 = new String[]{
         "....11........11....",
         "...1541......1451...",
         "...15441111114451...",
         "...15444555544451...",
         "...15455555555441...",
         "..1544555555554441..",
         "..1444555555554441..",
         "..1441155555511441..",
         "..1441155555511441..",
         "..1366555335556631..",
         "..1334444554444331..",
         "...13334444433331...",
         "....122336633221....",
         "....132735537231....",
         "...14513366331451...",
         "...13123333332131...",
         "....112233332211....",
         "......122222321.....",
         ".......11112331.....",
         "...........1231.....",
         "............11......"
      };

      for (int var4 = 0; var4 < var3.length; var4++) {
         for (int var5 = 0; var5 < var3[var4].length(); var5++) {
            var1.setRGB(6 + var5, 6 + var4, var2[var3[var4].charAt(var5) == '.' ? 0 : var3[var4].charAt(var5) - '0']);
         }
      }

      String[] var11 = new String[]{"11.......", "15411....", "1445411..", ".1434451.", ".15434551", "..1433341", "...114441", "....1111."};

      for (int var12 = 0; var12 < var11.length; var12++) {
         for (int var6 = 0; var6 < var11[var12].length(); var6++) {
            if (var11[var12].charAt(var6) != '.') {
               for (int var10 : new int[]{var6, 31 - var6}) {
                  var1.setRGB(var10, var0 ? 21 - var12 : var12 + 11, var2[var11[var12].charAt(var6) - '0']);
               }
            }
         }
      }

      Graphics2D var13 = var1.createGraphics();
      var13.setColor(new Color(16768353));
      var13.fillRect(14, 5, 4, 2);
      var13.fillRect(15, 4, 2, 4);
      var13.setColor(Color.white);
      var13.fillRect(15, 5, 1, 1);
      var13.dispose();
      return var1;
   }

   static BufferedImage wings() {
      BufferedImage var0 = tile(128);
      Graphics2D var1 = var0.createGraphics();

      for (int var2 = 0; var2 < 2; var2++) {
         for (int var3 = 6; var3 >= 0; var3--) {
            int var4 = 2 + 5 * var3;
            int var5 = 20 + var3 * 11;
            int[] var6 = new int[]{60, 46, var4, var4 + 3, var4 + 14, 46, 58};
            int[] var7 = new int[]{62 + var3 * 2, 49 + var3 * 4, var5, var5 + 10, var5 + 22, 69 + 3 * var3, 74};
            var1.setPaint(new GradientPaint(var4, var5, new Color(16776414), 48.0F, 65 + var3 * 4, new Color(16755481)));
            var1.fillPolygon(var6, var7, 7);
            var1.setColor(new Color(13855523));
            var1.drawPolygon(var6, var7, 7);
            var1.setColor(new Color(16771468));
            var1.drawLine(var4 + 4, var5 + 7, 45, 62 + var3 * 3);
         }

         for (int var8 = 0; var8 < 4; var8++) {
            var1.setColor(new Color(16764487));
            var1.fillOval(36 + var8 * 4, 47 + var8 * 4, 13, 13);
            var1.setColor(new Color(16775634));
            var1.drawArc(36 + var8 * 4, 47 + var8 * 4, 13, 13, 15, 170);
         }

         star(var1, 48, 60, 7, Color.white);
         star(var1, 26, 32, 5, new Color(16767601));
         star(var1, 21, 83, 4, new Color(16767601));
         var1.translate(128, 0);
         var1.scale(-1.0, 1.0);
      }

      var1.dispose();
      return var0;
   }
}
