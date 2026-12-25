package dev.forzatzy.aurora;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D.Float;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

final class HudView {
   static final int MUTED = 8887993;
   static final int LINE = 3163745;
   static final int INK = 793134;
   static BufferedImage panorama;

   static BufferedImage panorama() {
      if (panorama == null) {
         panorama = new BufferedImage(656, 369, 1);
         Graphics2D var0 = panorama.createGraphics();

         try (InputStream var1 = HudView.class.getResourceAsStream("/assets/jjth/textures/garden/river.png")) {
            BufferedImage var2 = ImageIO.read(var1);
            var0.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var0.drawImage(var2, 0, 0, 656, 369, null);
            var0.setColor(new Color(7, 22, 45, 92));
            var0.fillRect(0, 0, 656, 369);
         } catch (Exception var6) {
            var0.setColor(new Color(2442336));
            var0.fillRect(0, 0, 656, 369);
         }

         var0.dispose();
      }

      return panorama;
   }

   static void page(Panel var0) {
      Hud.load();
      var0.text("JJTH HUD", 188, 141, 23, 15989503, true);
      var0.text("Snap", 382, 142, 16, 11914209, true);
      var0.switcher(437, 127, Hud.snap, () -> {
         Hud.snap = !Hud.snap;
         Hud.save();
      });
      action(var0, 518, 123, 91, "Undo", !Pvp.undo.isEmpty(), () -> Pvp.history(false));
      action(var0, 618, 123, 91, "Redo", !Pvp.redo.isEmpty(), () -> Pvp.history(true));
      var0.button(718, 123, 126, 37, "Reset layout", false, () -> Pvp.edit(() -> Hud.layouts[Hud.profile] = Hud.defaults()));
      preview(var0);
      var0.text("Elements", 188, 575, 18, 15989503, true);
      var0.segment(302, 558, 278, new String[]{"Game", "Player"}, Pvp.sel < 10 ? 0 : 1, var0x -> Pvp.only(var0x == 0 ? 0 : 10));
      boolean var1 = false;

      for (Hud.Part var5 : Hud.parts()) {
         var1 |= var5.visible;
      }

      var0.button(742, 560, 102, 31, var1 ? "Hide all" : "Show all", false, Pvp::toggleAll);

      for (int var9 = Pvp.sel < 10 ? 0 : 10; var9 < (Pvp.sel < 10 ? 10 : 15); var9++) {
         int var10 = var9;
         int var11 = 188 + var9 % 5 * 133;
         int var12 = 598 + var9 % 10 / 5 * 53;
         boolean var6 = Pvp.selected(var10);
         boolean var7 = Hud.part(var9).visible;
         boolean var8 = var0.zone(var11, var12, 124, 45, () -> Pvp.only(var10));
         Closet.choice(var0, var11, var12, 124, 45, var8, var6);
         var0.dot(var11 + 13, var12 + 22, 4, var7 ? 7728580 : 5665162);
         var0.center(Hud.names[var9], var11 + 70, var12 + 22, 14, var6 ? 8709631 : (var7 ? 15989503 : 8887993), true, 101);
      }

      inspector(var0);
   }

   static void action(Panel var0, int var1, int var2, int var3, String var4, boolean var5, Runnable var6) {
      if (var5) {
         var0.button(var1, var2, var3, 37, var4, false, var6);
      } else {
         var0.box(var1, var2, var3, 37, 10, 1319994);
         var0.center(var4, var1 + var3 / 2, var2 + 18, 15, 7046303, true, var3 - 8);
      }
   }

   static void inspector(Panel var0) {
      Hud.Part var1 = Hud.part(Pvp.sel);
      var0.card(863, 123, 325, 573);
      int var2 = Integer.bitCount(Pvp.group);
      var0.text("SELECTED", 885, 153, 13, 8709631, true);
      var0.label(var2 > 1 ? var2 + " elements" : Hud.names[Pvp.sel], 885, 189, 22, 15989503, true, 0, 276);
      var0.box(885, 213, 281, 1, 0, 3163745);
      var0.text("Visible", 885, 245, 17, 15989503, true);
      var0.switcher(1110, 230, var1.visible, () -> Pvp.toggle(false));
      var0.text("Lock position", 885, 297, 17, 15989503, true);
      var0.switcher(1110, 282, var1.locked, () -> Pvp.toggle(true));
      var0.box(885, 330, 281, 1, 0, 3163745);
      if (Pvp.sel != 7) {
         var0.text("Scale", 885, 359, 16, 11914209, true);
         var0.endText(var1.scale + "%", 1166, 359, 17, 15989503);
         action(var0, 885, 383, 84, "−", !var1.locked && var1.scale > 50, () -> Pvp.scale(-5));
         action(var0, 983, 383, 84, "100%", !var1.locked, () -> Pvp.edit(() -> Pvp.each(false, var0x -> Hud.part(var0x).scale = 100)));
         action(var0, 1081, 383, 84, "+", !var1.locked && var1.scale < 200, () -> Pvp.scale(5));
         var0.text("Align", 885, 452, 16, 11914209, true);

         for (int var3 = 0; var3 < 3; var3++) {
            int var4 = var3 - 1;
            action(var0, 885 + var3 * 98, 471, 84, new String[]{"Left", "Center", "Right"}[var3], !var1.locked, () -> Pvp.align(var4));
         }
      } else {
         var0.text("Screen edges", 885, 363, 17, 15989503, true);
         var0.text("Show or hide the dark shading", 885, 398, 15, 11914209, false);
         var0.text("around the edge of your screen.", 885, 420, 15, 11914209, false);
      }

      var0.box(885, 533, 281, 1, 0, 3163745);
      action(var0, 885, 554, 280, var2 > 1 ? "Reset selection" : "Reset element", !var1.locked, Pvp::reset);
      var0.button(885, 602, 280, 38, "HUD elements", true, () -> {
         Pvp.release();
         Pvp.gallery = true;
         var0.dirty = true;
      });
      String var5 = Hud.warning.isBlank() ? "Saved automatically" : Hud.warning;
      var0.center(var5, 1025, 671, 14, Hud.warning.isBlank() ? 7728580 : 16766322, false, 289);
   }

   static void glass(Panel var0, int var1, int var2, int var3, int var4, int var5) {
      var0.g.setColor(new Color(4, 12, 26, 194));
      var0.g.fillRoundRect(var1, var2, var3, var4, var5, var5);
   }

   static void preview(Panel var0) {
      Shape var1 = var0.g.getClip();
      var0.g.clip(new Float(188.0F, 177.0F, 656.0F, 369.0F, 25.0F, 25.0F));
      var0.zone(188, 177, 656, 369, () -> Pvp.start(var0, -1, false));
      var0.g.drawImage(panorama(), 188, 177, null);
      if (Hud.part(7).visible) {
         var0.g
            .setPaint(
               new RadialGradientPaint(
                  516.0F, 361.5F, 378.0F, new float[]{0.0F, 0.55F, 1.0F}, new Color[]{new Color(0, true), new Color(0, true), new Color(0, 6, 18, 160)}
               )
            );
         var0.g.fillRect(188, 177, 656, 369);
      }

      if (Pvp.mode == 1 && Hud.snap) {
         var0.g.setColor(new Color(205, 250, 255, 140));
         var0.g.setStroke(new BasicStroke(1.0F));
         var0.g.drawLine(516, 177, 516, 546);
         var0.g.drawLine(188, 361, 844, 361);
      }

      short var2 = 408;
      short var3 = 515;
      glass(var0, var2, var3, 216, 26, 4);

      for (int var4 = 0; var4 < 9; var4++) {
         Closet.edge(var0.g, var2 + var4 * 24 + 1, var3 + 1, 23, 24, 2, var4 == 1 ? 15989503 : 8493485);
      }

      for (int var7 : new int[]{1, 2, 5, 7}) {
         int var8 = new int[]{0, 7861501, 11265173, 0, 0, 16763760, 0, 12886527}[var7];
         var0.box(var2 + 7 + var7 * 24, var3 + 7, 11, 12, 3, var8);
         var0.box(var2 + 7 + var7 * 24, var3 + 15, 11, 4, 2, (var8 & 16711422) >> 1);
      }

      var0.box(var2, var3 - 6, 216, 4, 1, 992811);
      var0.box(var2, var3 - 6, 147, 4, 1, 9299554);

      for (int var10 = 0; var10 < 15; var10++) {
         if (!Pvp.selected(var10)) {
            element(var0, var10);
         }
      }

      for (int var11 = 0; var11 < 15; var11++) {
         if (Pvp.selected(var11)) {
            element(var0, var11);
         }
      }

      if (Pvp.mode == 3) {
         int var12 = 188 + Math.min(Pvp.startX, Pvp.rx);
         int var13 = 177 + Math.min(Pvp.startY, Pvp.ry);
         int var14 = Math.abs(Pvp.rx - Pvp.startX);
         int var15 = Math.abs(Pvp.ry - Pvp.startY);
         var0.g.setColor(new Color(112, 224, 255, 51));
         var0.g.fillRect(var12, var13, var14, var15);
         Closet.edge(var0.g, var12, var13, var14, var15, 2, 8709631);
      }

      var0.g.setClip(var1);
      Closet.edge(var0.g, 188, 177, 656, 369, 13, 4483208);
   }

   static void element(Panel var0, int var1) {
      if (var1 != 7 && Hud.part(var1).visible && (var1 != 5 || Pvp.selected(var1))) {
         int var2 = 188 + Hud.pos(var1, true);
         int var3 = 177 + Hud.pos(var1, false);
         int var4 = Hud.half(var1, true);
         int var5 = Hud.half(var1, false);
         boolean var6 = var0.zone(var2 - var4 - 2, var3 - var5 - 2, 2 * var4 + 4, 2 * var5 + 4, () -> Pvp.start(var0, var1, false));
         AffineTransform var7 = var0.g.getTransform();
         var0.g.translate(var2, var3);
         var0.g.scale(Hud.part(var1).scale * 0.01, Hud.part(var1).scale * 0.01);
         switch (var1) {
            case 0:
               var0.line(793134, 4.0F, -9, 0, 9, 0);
               var0.line(793134, 4.0F, 0, -9, 0, 9);
               var0.line(15989503, 2.0F, -9, 0, 9, 0);
               var0.line(15989503, 2.0F, 0, -9, 0, 9);
               break;
            case 1:
               var0.box(-11, -2, 22, 5, 1, 793134);
               var0.box(-10, -1, 14, 3, 1, 7728580);
               break;
            case 2:
               for (int var13 = 0; var13 < 3; var13++) {
                  int var9 = -50 + 34 * var13;
                  glass(var0, var9, -16, 31, 31, 6);
                  if (var13 == 0) {
                     var0.thumbnail(Hearts.icon, var9 + 5, -11, 22, 22, true);
                  }

                  if (var13 == 1) {
                     for (byte var10 = -1; var10 <= 1; var10 += 2) {
                        var0.line(7728580, 2.0F, var9 + 7, var10 * 4 + 3, var9 + 15, var10 * 4 - 4, var9 + 23, var10 * 4 + 3);
                     }
                  }

                  if (var13 == 2) {
                     var0.line(16766322, 3.0F, var9 + 19, -10, var9 + 11, 0, var9 + 19, 0, var9 + 12, 9);
                  }
               }
               break;
            case 3:
               glass(var0, -65, -54, 130, 108, 8);
               var0.center("JJTH PvP", 0, -37, 15, 8709631, true, 126);
               var0.box(-56, -22, 112, 1, 0, 5335168);

               for (int var12 = 0; var12 < 3; var12++) {
                  var0.text(new String[]{"Kills", "Assists", "Streak"}[var12], -53, -6 + 22 * var12, 13, 15989503, false);
                  var0.endText(new String[]{"12", "4", "3"}[var12], 53, -6 + 22 * var12, 13, var12 == 2 ? 16766322 : 7728580);
               }
               break;
            case 4:
            case 6:
               int var11 = var1 == 4 ? 134 : 120;
               glass(var0, -var11 / 2, -8, var11, 16, 4);
               var0.center(var1 == 4 ? "Round starts in 3" : "Diamond Sword", 0, 0, 12, var1 == 4 ? 16766322 : 8709631, true, var11 - 4);
               break;
            case 5:
               glass(var0, -95, -26, 190, 52, 8);
               var0.center("Victory!", 0, -7, 23, 16766322, true, 182);
               var0.center("Round 1", 0, 14, 13, 15989503, true, 180);
            case 7:
            default:
               break;
            case 8:
               glass(var0, -95, -10, 190, 21, 5);
               var0.center("12:46    48 ms    180 fps", 0, 0, 13, 15989503, true, 182);
               break;
            case 9:
               glass(var0, -53, -10, 106, 20, 4);
               var0.center("6  |  2 CPS", 0, 0, 13, 15989503, true, 102);
               break;
            case 10:
               Readout.example(var0);
               break;
            case 11:
            case 12:
            case 13:
            case 14:
               int var8 = Hud.widths[var1] * 2 / 3;
               glass(var0, -var8, -10, var8 * 2, 20, 4);
               var0.center(Readout.samples[var1 - 10], 0, 0, 13, 15989503, true, var8 * 2 - 4);
         }

         var0.g.setTransform(var7);
         if (var6 || Pvp.selected(var1)) {
            int var14 = Hud.part(var1).locked ? 16766322 : (Pvp.selected(var1) ? 8709631 : 15989503);
            Closet.edge(var0.g, var2 - var4 - 3, var3 - var5 - 3, 2 * var4 + 6, 2 * var5 + 6, 5, var14);
            if (Pvp.selected(var1) && !Hud.part(var1).locked) {
               int var15 = Math.min(var2 + var4 + 2, 838);
               int var16 = Math.min(var3 + var5 + 2, 540);
               var0.zone(var15 - 7, var16 - 7, 15, 15, () -> Pvp.start(var0, var1, true));
               var0.box(var15 - 5, var16 - 5, 10, 10, 3, 793134);
               var0.box(var15 - 4, var16 - 4, 8, 8, 2, 8709631);
            }
         }
      }
   }
}
