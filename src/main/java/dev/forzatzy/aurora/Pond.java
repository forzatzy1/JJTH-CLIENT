package dev.forzatzy.aurora;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D.Double;
import java.awt.image.BufferedImage;
import net.minecraft.class_10799;
import net.minecraft.class_310;
import net.minecraft.class_332;

final class Pond {
   static final int W = 351;
   static final int H = 407;
   static final BufferedImage water = new BufferedImage(351, 386, 2);
   static final BufferedImage scene = scene();
   static final Dragon.Skin lights = new Dragon.Skin("garden_lights");
   static final long epoch = System.nanoTime();
   static final double TAU = Math.PI * 2;
   static final Path2D petal = petal();

   static BufferedImage scene() {
      BufferedImage var0 = Lotus.asset("angkor");
      BufferedImage var1 = new BufferedImage(702, 814, 3);
      Graphics2D var2 = var1.createGraphics();
      var2.scale(2.0, 2.0);
      var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      if (var0 != null) {
         var2.drawImage(var0, 0, 0, 351, 407, 369, 0, 1310, 941, null);
      } else {
         Closet.fade(var2, 0, 0, 351, 407, 0, 2449528, 861248);
      }

      var2.setColor(new Color(638591035, true));
      var2.fillRect(0, 0, 351, 407);
      Lotus.glow(var2, 169, 176, 156.0F, -1928782540);
      var2.setPaint(
         new LinearGradientPaint(
            0.0F,
            0.0F,
            0.0F,
            407.0F,
            new float[]{0.0F, 0.12F, 0.52F, 0.7F, 0.78F, 0.91F, 1.0F},
            new Color[]{
               new Color(2097616685, true),
               new Color(51125299, true),
               new Color(67639339, true),
               new Color(587732778, true),
               new Color(1611011888, true),
               new Color(-754641877, true),
               new Color(-133753817, true)
            }
         )
      );
      var2.fillRect(0, 0, 351, 407);
      var2.dispose();
      return var1;
   }

   static void stage(Graphics2D var0, int var1, int var2) {
      Graphics2D var3 = (Graphics2D)var0.create();
      var3.translate(var1, var2);
      var3.clip(new Double(0.0, 0.0, 351.0, 407.0, 27.0, 27.0));
      var3.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      var3.drawImage(scene, 0, 0, 351, 407, null);
      Lotus.outline(var3, 0, 0, 351, 407, 14, 1632220351, 1.0F);
      var3.dispose();
   }

   static Path2D petal() {
      java.awt.geom.Path2D.Double var0 = new java.awt.geom.Path2D.Double();
      var0.moveTo(0.0, -5.0);
      var0.curveTo(-4.0, -3.0, -4.0, 3.0, 0.0, 5.0);
      var0.curveTo(4.0, 3.0, 4.0, -3.0, 0.0, -5.0);
      return var0;
   }

   static int color(double var0, int var2) {
      return Math.clamp(Math.round(255.0 * var0), 0, 255) << 24 | var2;
   }

   static double frac(double var0) {
      return var0 - Math.floor(var0);
   }

   static void ripple(Graphics2D var0, double var1, double var3, double var5) {
      double var7 = Math.sin(Math.PI * var5);
      var0.setStroke(new BasicStroke(0.82F));

      for (int var9 = 0; var9 < 2; var9++) {
         double var10 = 1.0 + 23.0 * var5 - var9 * 6;
         if (var10 > 0.0) {
            var0.setColor(new Color(color(0.79 * var7 * Math.min(1.0, var10 / 5.0), var9 == 0 ? 16771780 : 16777210), true));
            var0.draw(new java.awt.geom.Ellipse2D.Double(var1 - var10, var3 - 0.188 * var10, 2.0 * var10, 0.376 * var10));
         }
      }
   }

   static BufferedImage animate(double var0, int var2) {
      double var3 = frac(var0 / 12.0);
      double var5 = var3 * (Math.PI * 2);
      Graphics2D var7 = water.createGraphics();
      var7.setComposite(AlphaComposite.Clear);
      var7.fillRect(0, 0, 351, water.getHeight());
      var7.setComposite(AlphaComposite.SrcOver);
      var7.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var7.clip(new Double(1.0, 1.0, 349.0, 404.0, 26.0, 26.0));

      for (int var8 = 0; var8 < 39; var8++) {
         double var9 = var5 * (2 + var8 % 3) + var8 * 13.7;
         double var11 = 22 + var8 * 127 % 304 + 6.0 * Math.sin(var5 * (1 + var8 % 2) + var8 * 6.85);
         double var13 = 221 + var8 * 47 % 75 + 0.7 * Math.cos(var9);
         if (!(var11 < 130.0) || !(var13 > 237.0)) {
            double var15 = Math.pow(0.5 + 0.5 * Math.cos(var9), 3.0);
            double var17 = 2.0 + var8 % 11 * var15;
            var7.setColor(new Color(color(0.85 * var15, 16773049), true));
            var7.fill(new java.awt.geom.Ellipse2D.Double(var11 - var17, var13, 2.0 * var17, 1.4));
            if (var8 % 4 == 0) {
               Lotus.glint(var7, var11, var13, 5.0 * var15, color(var15, 16777200));
            }
         }
      }

      ripple(var7, 276.0, 258.0, frac(3.0 * var3));
      ripple(var7, 70.0, 228.0, frac(2.0 * var3 + 0.77));
      ripple(var7, 228.0, 285.0, frac(3.0 * var3 + 0.43));

      for (int var24 = 0; var24 < 23; var24++) {
         double var27 = 0.5 + 0.5 * Math.sin(var5 * (2 + var24 % 4) + var24 * 3.84);
         double var30 = 22 + var24 * 73 % 302 + 13.0 * Math.sin(var5 + 0.72 * var24);
         double var33 = 52 + var24 * 101 % 232 + 15.0 * Math.cos(var5 * (1 + var24 % 2) + 0.87 * var24);
         int var36 = var24 % 5 == 0 ? -1074397216 : -10393;
         Lotus.glow(var7, (int)var30, (int)var33, 5.0F + (float)var27 * 7.0F, color(0.34 * var27, var36 & 16777215));
         var7.setColor(new Color(color(0.2 + 0.77 * var27, 16774060), true));
         var7.fill(new java.awt.geom.Ellipse2D.Double(var30 - 1.3, var33 - 1.3, 2.6, 2.6));
         if (var24 % 4 == 0) {
            Lotus.glint(var7, var30, var33, 5.0 * var27, color(var27, 16775899));
         }
      }

      for (int var25 = 0; var25 < 9; var25++) {
         double var28 = frac(var3 * (var25 % 2 + 1) + var25 * 0.61803);
         double var31 = (var25 & 1) == 0 ? 1.0 : -1.0;
         double var34 = (Math.PI * 2) * var28;
         double var37 = var31 > 0.0 ? 34 + var25 * 37 % 83 : 229 + var25 * 43 % 81;
         var37 += 19.0 * Math.sin(var34 * 2.0 + var25 * 0.82) + 12.0 * Math.sin(var34 * 4.0) + var28 * 12.0;
         double var40 = 16.0 + var28 * (232 + var25 % 4 * 14) + 4.0 * Math.sin(var34 * 3.0);
         double var19 = 0.64 + var25 * 23 % 63 * 0.011;
         double var21 = Math.min(1.0, Math.min(var28 * 8.0, (1.0 - var28) * 8.0));
         AffineTransform var23 = var7.getTransform();
         var7.translate(var37, var40);
         var7.rotate(var34 * 1.9 + 1.25 * Math.sin(var34 * 3.0) + var25);
         var7.scale(var19 * (0.3 + 0.7 * Math.abs(Math.cos(var34 * 3.0 + var25))), var19);
         var7.setPaint(new GradientPaint(0.0F, -5.0F, new Color(color(var21, 16774630), true), 1.0F, 4.0F, new Color(color(var21, 16406153), true)));
         var7.fill(petal);
         var7.setTransform(var23);
      }

      Circle.paint(var7, var0, var2);

      for (int var26 = 0; var26 < 4; var26++) {
         double var29 = var5 * (1 + var26 % 2) + (Math.PI * 2) * var26 / 4.0 + 0.48;
         double var32 = 91.0;
         double var35 = Math.clamp((long)Math.round((576 - (var2 + 190)) / 0.41F), 74, 106) * 0.28;
         double var39 = 175.0 + var32 * Math.cos(var29);
         double var41 = var2 + var35 * Math.sin(var29);
         double var42 = 0.6 + 0.4 * Math.cos(3.0 * var5 + var26);
         Lotus.glow(var7, (int)var39, (int)var41, 11.0F, color(0.46 * var42, 5171711));
         Lotus.glint(var7, var39, var41, 3.0 + 6.0 * var42, color(var42, 15663103));
      }

      var7.dispose();
      return water;
   }

   static void draw(class_332 var0, int var1, int var2, int var3, int var4) {
      if (class_310.method_1551().field_1755 instanceof Wardrobe var5 && Extras.allow(var5.tab) <= 2 && !Shop.isShield(var5) && !Aurora.locker.reduce) {
         long var14 = (System.nanoTime() - epoch) / 40000000L;
         int var8 = Azure.feet() - 190;
         int var9 = (int)(var14 * 512L + var8);
         if (lights.last != var9 || lights.tex == null) {
            lights.push(var9, animate(var14 % 300L * 0.04, var8));
         }

         int var10 = var1 + Math.round(824 * var3 / 1220.0F);
         int var11 = var2 + Math.round(190 * var4 / 804.0F);
         int var12 = var1 + Math.round(1175 * var3 / 1220.0F);
         int var13 = var2 + Math.round((190 + water.getHeight()) * var4 / 804.0F);
         var0.method_25302(
            class_10799.field_56883, lights.key, var10, var11, 0.0F, 0.0F, var12 - var10, var13 - var11, 351, water.getHeight(), 351, water.getHeight()
         );
      }
   }
}
