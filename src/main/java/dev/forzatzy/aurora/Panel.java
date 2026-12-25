package dev.forzatzy.aurora;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D.Float;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

final class Panel {
   static final int W = 1220;
   static final int H = 804;
   static final int BASE = 1052441;
   static final int CARD = 1776168;
   static final int EDGE = 2960189;
   static final int LINE = 3157568;
   static final int INK = 15987199;
   static final int GRAY = 11052479;
   static final int DIM = 8420759;
   static final int VIOLET = 9722367;
   static final int LILAC = 12953599;
   static final int TRACK = 3814989;
   static final class_2960 UI = class_2960.method_60655("forzatzy_aurora", "menu");
   static final Font regular = font("400Regular");
   static final Font bold = font("700Bold");
   private class_1043 tx;
   private BufferedImage canvas;
   Graphics2D g;
   private int px;
   private int py;
   private int sw;
   private int sh;
   int mx = -1;
   int my = -1;
   boolean dirty = true;
   private final ArrayList<Panel.Zone> zones = new ArrayList<>();
   private Panel.Zone active;
   private Panel.Zone hover;

   static Font font(String var0) {
      try {
         Font var2;
         try (InputStream var1 = ClothArt.asset("fonts/Poppins_" + var0 + ".ttf")) {
            var2 = Font.createFont(0, var1);
         }

         return var2;
      } catch (Exception var6) {
         return new Font("SansSerif", var0.startsWith("7") ? 1 : 0, 16);
      }
   }

   void setup(int var1, int var2, int var3) {
      this.release();
      float var4 = Math.min((var1 - 9.0F) / 1220.0F, (var2 - 9.0F) / 804.0F);
      this.sw = Math.round(1220.0F * var4);
      this.sh = Math.round(804.0F * var4);
      this.px = (var1 - this.sw) / 2;
      this.py = (var2 - this.sh) / 2;
      double var5 = Math.min(1.6, var3 * this.sw / 1220.0);
      this.canvas = new BufferedImage((int)Math.round(1220.0 * var5), (int)Math.round(804.0 * var5), 2);
      this.tx = new class_1043("JJTH Client UI", this.canvas.getWidth(), this.canvas.getHeight(), false);
      class_310.method_1551().method_1531().method_4616(UI, this.tx);
      this.dirty = true;
   }

   void release() {
      if (this.tx != null) {
         class_310.method_1551().method_1531().method_4615(UI);
         this.tx = null;
         this.canvas = null;
      }
   }

   void start() {
      this.zones.clear();
      this.g = this.canvas.createGraphics();
      this.g.setComposite(AlphaComposite.Clear);
      this.g.fillRect(0, 0, this.canvas.getWidth(), this.canvas.getHeight());
      this.g.setComposite(AlphaComposite.SrcOver);
      this.g.scale(this.canvas.getWidth() / 1220.0, this.canvas.getHeight() / 804.0);
      this.g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      this.g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      this.g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      this.box(0, 0, 1220, 804, 37, 3881288);
      this.box(2, 2, 1216, 800, 35, 1052441);
      this.box(157, 27, 1, 748, 0, 2631221);
      this.box(187, 104, 1002, 1, 0, 2434098);
   }

   void finish() {
      this.g.dispose();
      this.g = null;
      class_1011 var1 = this.tx.method_4525();
      int[] var2 = ((DataBufferInt)this.canvas.getRaster().getDataBuffer()).getData();
      int var3 = this.canvas.getWidth();
      int var4 = this.canvas.getHeight();
      int var5 = 0;

      for (int var6 = 0; var5 < var4; var5++) {
         for (int var7 = 0; var7 < var3; var7++) {
            var1.method_61941(var7, var5, var2[var6++]);
         }
      }

      this.tx.method_4524();
      this.dirty = false;
      this.hover = this.under();
   }

   void draw(class_332 var1) {
      var1.method_25302(
         class_10799.field_56883,
         UI,
         this.px,
         this.py,
         0.0F,
         0.0F,
         this.sw,
         this.sh,
         this.canvas.getWidth(),
         this.canvas.getHeight(),
         this.canvas.getWidth(),
         this.canvas.getHeight()
      );
      Pond.draw(var1, this.px, this.py, this.sw, this.sh);
      ItemPage.paint(this, var1, this.px, this.py, this.sw, this.sh);
   }

   void player(class_332 var1, int var2, int var3, int var4, int var5, float var6, boolean var7) {
      Shop.show(
         var1,
         this.px + Math.round(this.sw * var2 / 1220.0F),
         this.py + Math.round(this.sh * var3 / 804.0F),
         Math.round(this.sw * var4 / 1220.0F),
         Math.round(this.sh * var5 / 804.0F),
         var6,
         var7
      );
   }

   boolean over(int var1, int var2, int var3, int var4) {
      return this.mx >= var1 && this.my >= var2 && this.mx < var1 + var3 && this.my < var2 + var4;
   }

   Panel.Zone under() {
      for (int var1 = this.zones.size() - 1; var1 >= 0; var1--) {
         if (this.zones.get(var1).hit(this.mx, this.my)) {
            return this.zones.get(var1);
         }
      }

      return null;
   }

   void move(double var1, double var3) {
      this.mx = (int)((var1 - this.px) * 1220.0 / this.sw);
      this.my = (int)((var3 - this.py) * 804.0 / this.sh);
      if (this.hover != this.under()) {
         this.dirty = true;
      }
   }

   boolean tap() {
      Panel.Zone var1 = this.under();
      if (var1 == null) {
         return false;
      } else {
         this.dirty = true;
         if (var1.slider != null) {
            var1.slide(this.mx);
            this.active = var1;
         } else if (var1.click != null) {
            var1.click.run();
         }

         return true;
      }
   }

   boolean sliding() {
      if (this.active == null) {
         return false;
      } else {
         this.active.slide(this.mx);
         this.dirty = true;
         return true;
      }
   }

   void end() {
      this.active = null;
   }

   boolean zone(int var1, int var2, int var3, int var4, Runnable var5) {
      this.zones.add(new Panel.Zone(var1, var2, var3, var4, var5, null));
      return this.over(var1, var2, var3, var4);
   }

   void color(int var1) {
      Closet.color(this, var1);
   }

   void box(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.color(var6);
      this.g.fillRoundRect(var1, var2, var3, var4, var5 * 2, var5 * 2);
   }

   void dot(int var1, int var2, int var3, int var4) {
      this.color(var4);
      this.g.fillOval(var1 - var3, var2 - var3, var3 * 2, var3 * 2);
   }

   void card(int var1, int var2, int var3, int var4) {
      Closet.card(this, var1, var2, var3, var4);
   }

   void stroke(float var1, int var2) {
      this.color(var2);
      this.g.setStroke(new BasicStroke(var1, 1, 1));
   }

   void line(int var1, float var2, int... var3) {
      this.stroke(var2, var1);
      Float var4 = new Float();
      var4.moveTo(var3[0], var3[1]);

      for (int var5 = 2; var5 < var3.length; var5 += 2) {
         var4.lineTo(var3[var5], var3[var5 + 1]);
      }

      this.g.draw(var4);
   }

   void ring(int var1, int var2, int var3, int var4, int var5, float var6) {
      this.stroke(var6, var5);
      this.g.drawOval(var1 - var3, var2 - var4, var3 * 2, var4 * 2);
   }

   void text(String var1, int var2, int var3, int var4, int var5, boolean var6) {
      this.label(var1, var2, var3, var4, var5, var6, 0, 2000);
   }

   void center(String var1, int var2, int var3, int var4, int var5, boolean var6, int var7) {
      this.label(var1, var2, var3, var4, var5, var6, 1, var7);
   }

   void endText(String var1, int var2, int var3, int var4, int var5) {
      this.label(var1, var2, var3, var4, var5, false, 2, 500);
   }

   void label(String var1, int var2, int var3, int var4, int var5, boolean var6, int var7, int var8) {
      var4 = Closet.fontSize(var4);
      Font var9 = (var6 ? bold : regular).deriveFont((float)var4);
      double var10 = var9.getStringBounds(var1, this.g.getFontRenderContext()).getWidth();
      if (var10 > var8) {
         var9 = var9.deriveFont((float)(var4 * var8 / var10));
         var10 = var8;
      }

      this.g.setFont(var9);
      this.color(var5);
      this.g.drawString(var1, (float)(var2 - (var7 == 0 ? 0.0 : (var7 == 1 ? var10 * 0.5 : var10))), var3 + 0.348F * var9.getSize2D());
   }

   void thumbnail(BufferedImage var1, int var2, int var3, int var4, int var5, boolean var6) {
      if (var1 != null) {
         Shape var7 = this.g.getClip();
         this.g.clip(new java.awt.geom.RoundRectangle2D.Float(var2, var3, var4, var5, 7.0F, 7.0F));
         this.g
            .setRenderingHint(
               RenderingHints.KEY_INTERPOLATION, var6 ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );
         this.g.drawImage(var1, var2, var3, var4, var5, null);
         this.g.setClip(var7);
      }
   }

   void gradient(int var1, int var2, int var3, int var4, int var5, int var6) {
      Closet.gradient(this, var1, var2, var3, var4, var5, var6);
   }

   void button(int var1, int var2, int var3, int var4, String var5, boolean var6, Runnable var7) {
      Closet.button(this, var1, var2, var3, var4, var5, var6, var7);
   }

   void switcher(int var1, int var2, boolean var3, Runnable var4) {
      Closet.switcher(this, var1, var2, var3, var4);
   }

   void segment(int var1, int var2, int var3, String[] var4, int var5, IntConsumer var6) {
      Closet.segment(this, var1, var2, var3, var4, var5, var6);
   }

   void slider(String var1, String var2, int var3, int var4, int var5, double var6, DoubleConsumer var8) {
      this.text(var1, var3, var4, 18, 15987199, true);
      this.endText(var2, var3 + var5, var4, 16, 11052479);
      this.zones.add(new Panel.Zone(var3, var4 + 13, var5, 33, null, var8));
      int var9 = (int)Math.round(var5 * Math.clamp(var6, 0.0, 1.0));
      this.box(var3, var4 + 26, var5, 7, 4, 3814989);
      this.box(var3, var4 + 26, var9, 7, 4, 9722367);
      this.dot(var3 + var9, var4 + 30, this.over(var3, var4 + 13, var5, 33) ? 13 : 11, 16777215);
   }

   void icon(int var1, int var2, int var3, int var4) {
      float var5 = 1.85F;
      switch (var1) {
         case 0:
            this.line(var4, var5, var2 - 6, var3 - 8, var2 + 6, var3 - 8, var2 + 9, var3 + 8, var2, var3 + 6, var2 - 9, var3 + 8, var2 - 6, var3 - 8);
            this.line(var4, var5, var2 - 4, var3 - 5, var2 + 4, var3 - 5);
            break;
         case 1:
            this.line(var4, var5, var2 - 9, var3 - 4, var2 - 3, var3 - 4, var2 + 1, var3 - 8, var2 + 1, var3 + 7, var2 + 8, var3 + 2);
            this.line(var4, var5, var2 - 9, var3 + 3, var2 - 4, var3 + 3);
            this.dot(var2 + 7, var3 - 6, 2, var4);
            break;
         case 2:
            this.ring(var2, var3, 9, 9, var4, var5);
            this.dot(var2 - 3, var3 - 2, 1, var4);
            this.dot(var2 + 3, var3 - 2, 1, var4);
            this.line(var4, var5, var2 - 4, var3 + 2, var2 - 2, var3 + 4, var2 + 2, var3 + 4, var2 + 4, var3 + 2);
            break;
         case 3:
            this.stroke(var5, var4);
            this.g.drawRoundRect(var2 - 9, var3 - 8, 18, 13, 3, 3);
            this.line(var4, var5, var2, var3 + 5, var2, var3 + 9);
            this.line(var4, var5, var2 - 4, var3 + 9, var2 + 4, var3 + 9);
            break;
         case 4:
            this.stroke(var5, var4);
            this.g.drawArc(var2 - 10, var3 - 7, 20, 20, -18, 216);
            this.dot(var2, var3 + 3, 2, var4);
            this.line(var4, var5, var2, var3 + 3, var2 + 4, var3 - 3);
            break;
         case 5:
            this.stroke(var5, var4);
            this.g.drawRoundRect(var2 - 10, var3 - 6, 20, 13, 3, 3);

            for (int var8 = -6; var8 <= 6; var8 += 4) {
               for (int var7 = -3; var7 <= 0; var7 += 3) {
                  this.dot(var2 + var8, var3 + var7, 1, var4);
               }
            }

            this.line(var4, var5, var2 - 4, var3 + 4, var2 + 4, var3 + 4);
            break;
         case 6:
            for (int var6 = -1; var6 < 2; var6++) {
               this.line(var4, var5, var2 - 9, var3 + var6 * 6, var2 + 9, var3 + var6 * 6);
               this.dot(var2 + (var6 == 0 ? 4 : -4), var3 + var6 * 6, 3, var4);
            }
      }
   }

   record Zone(int x, int y, int w, int h, Runnable click, DoubleConsumer slider) {
      boolean hit(int var1, int var2) {
         return var1 >= this.x && var2 >= this.y && var1 < this.x + this.w && var2 < this.y + this.h;
      }

      void slide(int var1) {
         if (this.slider != null) {
            this.slider.accept(Math.clamp((double)(var1 - this.x) / this.w, 0.0, 1.0));
         }
      }
   }
}
