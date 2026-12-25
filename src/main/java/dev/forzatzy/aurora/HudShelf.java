package dev.forzatzy.aurora;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D.Float;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

final class HudShelf {
   static final int X = 188;
   static final int Y = 179;
   static final int W = 232;
   static final int H = 137;
   static final int GAP = 16;
   static final int DY = 154;
   static final int VIEW = 445;
   static final int END = 624;
   static final int AQUA = 10346477;
   static final String[] filters = new String[]{"All", "Enabled", "Favorites"};
   static long stars;
   static int row;
   static int filter;
   static int rows;
   static BufferedImage sheet;

   static Path path() {
      return Hud.path().resolveSibling("hud-favorites.txt");
   }

   static void open() {
      ItemPage.exit();
      filter = 0;
      row = 0;
      stars = 0L;
      Widgets.open();

      try {
         if (Files.exists(path())) {
            stars = Long.parseLong(Files.readString(path()).trim());
         }
      } catch (Exception var1) {
         Widgets.message = "Could not load favorites.";
      }
   }

   static void favorite(int var0) {
      stars ^= 1L << var0;

      try {
         Files.createDirectories(path().getParent());
         Files.writeString(path(), Long.toString(stars));
      } catch (Exception var2) {
         Widgets.message = "Could not save favorites.";
      }
   }

   static boolean favoriteOf(int var0) {
      return (stars & 1L << var0) != 0L;
   }

   static void select(int var0) {
      ItemPage.exit();
      row = 0;
      filter = var0;
      Widgets.message = "";
   }

   static void scroll(int var0) {
      ItemInspector.scroll(var0);
   }

   static void draw(Panel var0) {
      ItemInspector.draw(var0);
   }

   static void icon(Graphics2D var0, int var1, int var2, int var3, int var4, int var5) {
      if (sheet == null) {
         try (InputStream var6 = HudShelf.class.getResourceAsStream("/assets/jjth/gear/widgets.png")) {
            sheet = ImageIO.read(var6);
         } catch (Exception var11) {
            Widgets.message = "Preview icons unavailable.";
            return;
         }
      }

      int var12 = var1 % 4 * 300;
      int var7 = var1 / 4 * 118;
      var0.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      var0.drawImage(sheet, var2 - var4 / 2, var3 - var5 / 2, var2 - var4 / 2 + var4, var3 - var5 / 2 + var5, var12, var7, var12 + 300, var7 + 118, null);
   }

   static void card(Panel var0, int var1, int var2, int var3) {
      boolean var4 = Widgets.active[var1];
      boolean var5 = Widgets.slots[var1] != null;
      boolean var6 = favoriteOf(var1);
      boolean var7 = var0.zone(var2, var3, 232, 137, () -> Widgets.toggle(var1));
      int var8 = var7 ? 12908031 : (var4 ? 10018798 : 4543594);
      Graphics2D var9 = (Graphics2D)var0.g.create();

      try {
         var9.setColor(new Color(529185));
         var9.fillRoundRect(var2, var3 + 3, 232, 137, 28, 28);
         var9.clip(new Float(var2, var3, 232.0F, 137.0F, 28.0F, 28.0F));
         var9.setPaint(new GradientPaint(var2, var3, new Color(var7 ? 5793661 : 4279906), var2 + 46.4F, var3 + 137, new Color(var7 ? 4345959 : 3161425)));
         var9.fillRect(var2, var3, 232, 137);
         var9.setColor(new Color(var4 ? 10346477 : (var7 ? 6056832 : 4872302)));
         var9.fillRect(var2, var3 + 99, 232, 40);
         if (!var5) {
            var9.setComposite(AlphaComposite.SrcOver.derive(0.47F));
         }

         icon(var9, var1, var2 + 116, var3 + 50, 224, 88);
         if (var5) {
            float var10 = var2 + 232 - 16;
            float var11 = var3 + 15;
            var9.setPaint(
               new RadialGradientPaint(
                  var10,
                  var11,
                  10.0F,
                  new float[]{0.0F, 0.3F, 1.0F},
                  new Color[]{new Color(176, 255, 225, 230), new Color(161, 255, 221, 80), new Color(150, 255, 230, 0)}
               )
            );
            var9.fillOval((int)var10 - 10, (int)var11 - 10, 20, 20);
            var9.setColor(new Color(12910576));
            var9.fillOval((int)var10 - 2, (int)var11 - 2, 4, 4);
         }
      } finally {
         var9.dispose();
      }

      Closet.edge(var0.g, var2, var3, 232, 137, 14, var8);
      var0.center(Widgets.names[var1] + " HUD", var2 + 116, var3 + 118, 15, var4 ? 1058359 : (var5 ? 15988735 : 12174548), var4, 222);
      boolean var15 = var0.zone(var2, var3, 32, 30, () -> favorite(var1));
      if (var6 || var7) {
         star(var0, var2 + 16, var3 + 15, var6, var15);
      }

      if (var4) {
         boolean var16 = var0.zone(var2 + 32, var3, 35, 30, () -> LiveHud.edit(var1));
         if (var7) {
            int var12 = var16 ? 10346477 : 15989503;
            var0.line(
               var12, 1.5F, var2 + 42, var3 + 20, var2 + 43, var3 + 16, var2 + 52, var3 + 7, var2 + 55, var3 + 10, var2 + 46, var3 + 19, var2 + 42, var3 + 20
            );
            var0.line(var12, 1.5F, var2 + 50, var3 + 10, var2 + 52, var3 + 12);
         }
      }
   }

   static void star(Panel var0, int var1, int var2, boolean var3, boolean var4) {
      java.awt.geom.Path2D.Float var5 = new java.awt.geom.Path2D.Float();

      for (int var6 = 0; var6 < 10; var6++) {
         double var7 = var6 * Math.PI / 5.0;
         double var9 = var6 % 2 == 0 ? 8.0 : 4.0;
         double var11 = var1 + Math.sin(var7) * var9;
         double var13 = var2 - Math.cos(var7) * var9;
         if (var6 == 0) {
            var5.moveTo(var11, var13);
         } else {
            var5.lineTo(var11, var13);
         }
      }

      var5.closePath();
      var0.stroke(1.4F, !var3 && !var4 ? 15989503 : 16766322);
      if (var3) {
         var0.g.fill(var5);
      } else {
         var0.g.draw(var5);
      }
   }
}
