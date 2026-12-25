package dev.forzatzy.aurora;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D.Double;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.IntConsumer;
import javax.imageio.ImageIO;

final class Lotus {
   static final BufferedImage logo = logo();

   static BufferedImage asset(String var0) {
      try {
         BufferedImage var2;
         try (InputStream var1 = Lotus.class.getResourceAsStream("/assets/jjth/textures/garden/" + var0 + ".png")) {
            if (var1 == null) {
               return null;
            }

            var2 = ImageIO.read(var1);
         }

         return var2;
      } catch (IOException var6) {
         return null;
      }
   }

   static BufferedImage logo() {
      BufferedImage var0 = asset("logo");
      if (var0 == null) {
         return null;
      } else {
         while (var0.getWidth() > 270) {
            int var1 = (var0.getWidth() + 1) / 2;
            BufferedImage var2 = new BufferedImage(var1, var1, 3);
            Graphics2D var3 = var2.createGraphics();
            var3.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var3.drawImage(var0, 0, 0, var1, var1, null);
            var3.dispose();
            var0 = var2;
         }

         return var0;
      }
   }

   static void glow(Graphics2D var0, int var1, int var2, float var3, int var4) {
      var0.setPaint(new RadialGradientPaint(var1, var2, var3, new float[]{0.0F, 1.0F}, new Color[]{new Color(var4, true), new Color(var4 & 16777215, true)}));
      int var5 = (int)Math.ceil(var3);
      var0.fillRect(var1 - var5, var2 - var5, 2 * var5, 2 * var5);
   }

   static void shape(Graphics2D var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.setColor(new Color(var6, true));
      var0.fillRoundRect(var1, var2, var3, var4, 2 * var5, 2 * var5);
   }

   static void outline(Graphics2D var0, int var1, int var2, int var3, int var4, int var5, int var6, float var7) {
      var0.setColor(new Color(var6, true));
      var0.setStroke(new BasicStroke(var7));
      var0.draw(new Double(var1 + 0.5, var2 + 0.5, var3 - 1, var4 - 1, var5 * 2, var5 * 2));
   }

   static void glint(Graphics2D var0, double var1, double var3, double var5, int var7) {
      java.awt.geom.Path2D.Double var8 = new java.awt.geom.Path2D.Double();
      var8.moveTo(var1, var3 - var5);
      var8.quadTo(var1 + var5 * 0.08, var3 - var5 * 0.08, var1 + var5 * 0.78, var3);
      var8.quadTo(var1 + var5 * 0.08, var3 + var5 * 0.08, var1, var3 + var5);
      var8.quadTo(var1 - var5 * 0.08, var3 + var5 * 0.08, var1 - var5 * 0.78, var3);
      var8.quadTo(var1 - var5 * 0.08, var3 - var5 * 0.08, var1, var3 - var5);
      var0.setColor(new Color(var7, true));
      var0.fill(var8);
   }

   static void brand(Wardrobe var0) {
      Graphics2D var1 = (Graphics2D)var0.p.g.create();
      var1.clip(new Double(2.0, 2.0, 1216.0, 800.0, 66.0, 66.0));
      var1.setPaint(new GradientPaint(0.0F, 0.0F, new Color(1058112), 0.0F, 795.0F, new Color(529445)));
      var1.fillRect(0, 0, 157, 804);
      glow(var1, 79, 35, 105.0F, 1128178427);
      glow(var1, 78, 64, 54.0F, 592764927);
      if (logo != null) {
         var1.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
         var1.drawImage(logo, 26, 1, 106, 106, null);
         glint(var1, 29.0, 45.0, 6.0, -6886401);
         glint(var1, 38.0, 30.0, 3.0, -1179649);
         glint(var1, 127.0, 34.0, 5.0, -6886401);
         glint(var1, 119.0, 25.0, 3.0, -3080193);
      } else {
         Extras.brand(var0);
      }

      var1.clipRect(158, 0, 1062, 804);
      var1.setPaint(new GradientPaint(160.0F, 0.0F, new Color(860216), 635.0F, 265.0F, new Color(661806)));
      var1.fillRect(158, 0, 1062, 104);
      var1.setPaint(new GradientPaint(158.0F, 0.0F, new Color(1192014), 540.0F, 0.0F, new Color(661806)));
      var1.fillRect(158, 0, 410, 104);
      var1.setPaint(new GradientPaint(186.0F, 0.0F, new Color(-8197892, true), 480.0F, 0.0F, new Color(10083839, true)));
      var1.fillRect(188, 104, 293, 1);
      shape(var1, 188, 102, 50, 3, 2, -9052676);
      shape(var1, 158, 721, 1060, 81, 0, 1963265823);
      var1.dispose();
   }

   static void card(Panel var0, int var1, int var2, int var3, int var4) {
      Graphics2D var5 = (Graphics2D)var0.g.create();
      shape(var5, var1, var2 + 3, var3, var4, 18, 922749722);
      Closet.fade(var5, var1, var2, var3, var4, 18, 1453642, 991545);
      outline(var5, var1, var2, var3, var4, 18, -13743770, 1.0F);
      if (var1 == 811 && var3 == 377) {
         var5.clip(new Double(var1 + 1, var2 + 1, var3 - 2, var4 - 2, 36.0, 36.0));
         glow(var5, var1 + 65, var2 - 50, 180.0F, 541511157);
      }

      var5.dispose();
   }

   static void choice(Panel var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6) {
      Graphics2D var7 = (Graphics2D)var0.g.create();
      int var8 = var4 > 110 ? 16 : 13;
      shape(var7, var1, var2 + 3, var3, var4, var8, 822085656);
      Closet.fade(var7, var1, var2, var3, var4, var8, var6 ? 1721183 : (var5 ? 1914965 : 1518919), var6 ? 1061452 : (var5 ? 1387848 : 1057338));
      outline(var7, var1, var2, var3, var4, var8, var6 ? -9050881 : (var5 ? -10119494 : -13940891), var6 ? 1.65F : 1.0F);
      if (var6) {
         outline(var7, var1 + 2, var2 + 2, var3 - 4, var4 - 4, var8 - 2, 539355647, 2.0F);
      }

      var7.dispose();
   }

   static void segment(Panel var0, int var1, int var2, int var3, String[] var4, int var5, IntConsumer var6) {
      Graphics2D var7 = (Graphics2D)var0.g.create();
      shape(var7, var1, var2, var3, 34, 12, -16313561);
      outline(var7, var1, var2, var3, 34, 12, -13941146, 1.0F);

      for (int var8 = 0; var8 < var4.length; var8++) {
         int var9 = var8;
         int var10 = var1 + 3 + var8 * (var3 - 6) / var4.length;
         int var11 = var1 + 3 + (var8 + 1) * (var3 - 6) / var4.length;
         boolean var12 = var8 == var5;
         boolean var13 = var0.zone(var10, var2, var11 - var10, 34, () -> var6.accept(var9));
         if (var12) {
            Closet.fade(var7, var10, var2 + 3, var11 - var10, 28, 9, var13 ? 13104895 : 10285055, 6869759);
            outline(var7, var10, var2 + 3, var11 - var10, 28, 9, 1777205247, 1.0F);
         } else if (var13) {
            shape(var7, var10, var2 + 3, var11 - var10, 28, 9, -14993066);
         }

         var0.center(var4[var8], (var10 + var11) / 2, var2 + 17, 14, var12 ? 464940 : (var13 ? 15989503 : 11914209), true, var11 - var10 - 9);
      }

      var7.dispose();
   }

   static void button(Panel var0, int var1, int var2, int var3, int var4, String var5, boolean var6, Runnable var7) {
      boolean var8 = var0.zone(var1, var2, var3, var4, var7);
      boolean var9 = var5.equals("Unequip") || var5.equals("Remove cape") || var5.startsWith("Remove from") || var5.equals("Stop emote");
      int var10;
      int var11;
      int var12;
      int var13;
      if (var9) {
         var10 = var8 ? 6304590 : 3876669;
         var11 = var8 ? 4597052 : 2957364;
         var12 = var8 ? 16745125 : 7750235;
         var13 = 16755908;
      } else if (var6) {
         var10 = var8 ? 13827071 : 10219263;
         var11 = var8 ? 8841215 : 6016252;
         var12 = var8 ? 16777215 : 10547711;
         var13 = 268848;
      } else {
         var10 = var8 ? 2708595 : 1849945;
         var11 = var8 ? 2114402 : 1322055;
         var12 = var8 ? 7587816 : 3626355;
         var13 = 15989503;
      }

      int var14 = Math.min(12, var4 / 3);
      Graphics2D var15 = (Graphics2D)var0.g.create();
      shape(var15, var1, var2 + 2, var3, var4, var14, 1023413023);
      Closet.fade(var15, var1, var2, var3, var4, var14, var10, var11);
      outline(var15, var1, var2, var3, var4, var14, 0xFF000000 | var12, 1.0F);
      if (var5.equals("Done") && var3 > 105) {
         var0.line(var13, 2.4F, var1 + 34, var2 + var4 / 2, var1 + 39, var2 + var4 / 2 + 5, var1 + 48, var2 + var4 / 2 - 5);
         var0.center(var5, var1 + var3 / 2 + 12, var2 + var4 / 2, 16, var13, true, var3 - 45);
      } else {
         var0.center(var5, var1 + var3 / 2, var2 + var4 / 2, 15, var13, true, var3 - 14);
      }

      var15.dispose();
   }

   static void header(Panel var0, String var1, int var2, int var3, int var4, int var5, boolean var6) {
      var0.dot(var2 + 3, var3, 8, 1525591);
      var0.dot(var2 + 3, var3, 4, 7468746);
      var0.text(var1, var2 + 18, var3, 18, var5, var6);
   }

   static void caption(Panel var0, String var1, int var2, int var3, int var4, int var5, boolean var6, int var7) {
      if (var3 == 212) {
         if (var1.isBlank()) {
            return;
         }

         var3 -= 5;
         Graphics2D var8 = (Graphics2D)var0.g.create();
         int var9 = Math.min(315, 42 + var8.getFontMetrics(Panel.bold.deriveFont(14.0F)).stringWidth(var1));
         shape(var8, var2 - var9 / 2, var3 - 11, var9, 23, 10, -922151130);
         outline(var8, var2 - var9 / 2, var3 - 11, var9, 23, 10, 1473048063, 1.0F);
         glint(var8, var2 - var9 / 2 + 12, var3, 4.0, -12165);
         glint(var8, var2 + var9 / 2 - 12, var3, 4.0, -12165);
         var8.dispose();
         var0.center(var1, var2, var3, 14, 15989503, true, var9 - 32);
      } else if (var3 == 577) {
         var3 += 4;
         var0.center(var1, var2 + 10, var3 + 2, 13, 15004159, false, var7);
         var0.line(13428223, 1.3F, var2 - 60, var3 - 3, var2 - 65, var3 + 2, var2 - 60, var3 + 7);
         var0.line(13428223, 1.3F, var2 - 52, var3 - 3, var2 - 47, var3 + 2, var2 - 52, var3 + 7);
      } else {
         var0.center(var1, var2, var3, var4, var5, var6, var7);
      }
   }

   static void artWell(Panel var0, int var1, int var2, int var3, int var4, int var5) {
      Graphics2D var6 = (Graphics2D)var0.g.create();
      var6.clip(new Double(var1, var2, var3, var4, 21.0, 21.0));
      var6.setColor(new Color(595239));
      var6.fillRect(var1, var2, var3, var4);
      glow(var6, var1 + var3 / 2, var2 + var4 / 2, var3 * 0.62F, 1644167168 | var5);

      for (int var7 = 0; var7 < 61; var7++) {
         double var8 = var1 + (var7 * 97 + 17) % var3;
         double var10 = var2 + (var7 * 79 + var7 * var7 * 17 + 20) % var4;
         if (var7 % 10 == 0) {
            glint(var6, var8, var10, 3 + var7 % 3, -1644167169);
         } else {
            var6.setColor(new Color(var7 % 3 == 0 ? -1897268225 : 1169017587, true));
            var6.fill(new java.awt.geom.Ellipse2D.Double(var8, var10, 1.6, 1.6));
         }
      }

      outline(var6, var1, var2, var3, var4, 11, 358393310, 1.0F);
      var6.dispose();
   }
}
