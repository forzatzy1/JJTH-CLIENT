package dev.forzatzy.aurora;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

final class CapeEditor {
   static final int X = 219;
   static final int Y = 211;
   static final int WIDTH = 250;
   static final int HEIGHT = 400;
   static final Map<Wardrobe, CapeEditor> drafts = new WeakHashMap<>();
   final BufferedImage image;
   double cx;
   double cy;
   double zoom = 1.0;
   int px;
   int py;
   boolean held;
   static final Map<Wardrobe, Double> rotation = new WeakHashMap<>();

   CapeEditor(BufferedImage var1) {
      this.image = var1;
      this.resetView();
   }

   void resetView() {
      this.cx = this.image.getWidth() * 0.5;
      this.cy = this.image.getHeight() * 0.5;
      this.zoom = 1.0;
      this.held = false;
   }

   double scale() {
      return Math.max(250.0 / this.image.getWidth(), 400.0 / this.image.getHeight()) * this.zoom;
   }

   void clamp() {
      double var1 = Math.min(this.image.getWidth() * 0.5, 250.0 / (2.0 * this.scale()));
      double var3 = Math.min(this.image.getHeight() * 0.5, 400.0 / (2.0 * this.scale()));
      this.cx = Math.clamp(this.cx, var1, this.image.getWidth() - var1);
      this.cy = Math.clamp(this.cy, var3, this.image.getHeight() - var3);
   }

   void zoomTo(double var1, double var3, double var5) {
      double var7 = this.scale();
      this.zoom = Math.clamp(var1, 1.0, 6.0);
      this.cx = this.cx + (var3 - 219.0 - 125.0) * (1.0 / var7 - 1.0 / this.scale());
      this.cy = this.cy + (var5 - 211.0 - 200.0) * (1.0 / var7 - 1.0 / this.scale());
      this.clamp();
   }

   BufferedImage result(int var1, int var2) {
      this.clamp();
      BufferedImage var3 = new BufferedImage(var1, var2, 1);
      Graphics2D var4 = var3.createGraphics();
      var4.setColor(new Color(1644841));
      var4.fillRect(0, 0, var1, var2);
      var4.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      var4.translate(var1 * 0.5, var2 * 0.5);
      var4.scale(this.scale() * var1 / 250.0, this.scale() * var2 / 400.0);
      var4.translate(-this.cx, -this.cy);
      var4.drawImage(this.image, 0, 0, null);
      var4.dispose();
      return var3;
   }

   static BufferedImage read(Path var0) throws IOException {
      if (Files.isRegularFile(var0) && Files.size(var0) <= 8388608L) {
         BufferedImage var7;
         try (FileImageInputStream var1 = new FileImageInputStream(var0.toFile())) {
            Iterator var2 = ImageIO.getImageReaders(var1);
            if (!var2.hasNext()) {
               throw new IOException();
            }

            ImageReader var3 = (ImageReader)var2.next();

            try {
               String var4 = var3.getFormatName().toLowerCase(Locale.ROOT);
               if (!var4.equals("png") && !var4.equals("jpeg")) {
                  throw new IOException();
               }

               var3.setInput(var1, true, true);
               int var5 = var3.getWidth(0);
               int var6 = var3.getHeight(0);
               if (var5 <= 0 || var6 <= 0 || var5 > 4096 || var6 > 4096) {
                  throw new IOException();
               }

               var7 = var3.read(0);
            } finally {
               var3.dispose();
            }
         }

         return var7;
      } else {
         throw new IOException();
      }
   }

   static void drop(Wardrobe var0, List<Path> var1) {
      if (var0.tab == 0 && !var1.isEmpty()) {
         var0.group = 2;
         var0.page = 0;
         var0.p.dirty = true;

         try {
            BufferedImage var2 = read((Path)var1.getFirst());
            drafts.put(var0, new CapeEditor(var2));
            var0.note = "";
         } catch (RuntimeException | IOException var3) {
            var0.note = "Choose a PNG or JPG up to 8 MB and 4096 × 4096.";
         }
      }
   }

   static void choose(Wardrobe var0) {
      try {
         String var1 = TinyFileDialogs.tinyfd_openFileDialog("Choose a cape image (PNG or JPG)", null, null, null, false);
         if (var1 != null && !var1.isBlank()) {
            drop(var0, List.of(Path.of(var1)));
         }
      } catch (LinkageError | RuntimeException var2) {
         var0.note = "Drag and drop a PNG or JPG onto this tab.";
         var0.p.dirty = true;
      }
   }

   static void cancel(Wardrobe var0) {
      drafts.remove(var0);
      var0.note = "";
      var0.p.dirty = true;
   }

   void commit(Wardrobe var1) {
      Path var2 = null;

      try {
         Files.createDirectories(ClothArt.location.getParent());
         var2 = Files.createTempFile(ClothArt.location.getParent(), "crop-", ".png");
         if (!ImageIO.write(this.result(80, 128), "png", var2.toFile()) || !ClothArt.load(var2, true)) {
            throw new IOException();
         }

         Wardrobe.art[63] = null;
         var1.pick(63);
         drafts.remove(var1);
         var1.note = "Crop saved and equipped";
      } catch (RuntimeException | IOException var12) {
         var1.note = "Could not save the crop.";
      } finally {
         if (var2 != null) {
            try {
               Files.deleteIfExists(var2);
            } catch (IOException var11) {
            }
         }

         var1.p.dirty = true;
      }
   }

   static CapeEditor active(Wardrobe var0) {
      return var0.tab == 0 && var0.group == 2 ? drafts.get(var0) : null;
   }

   static boolean scroll(Wardrobe var0, double var1, double var3, double var5) {
      CapeEditor var7 = active(var0);
      if (var7 == null) {
         return false;
      } else {
         var0.p.move(var1, var3);
         boolean var8 = var0.p.over(219, 211, 250, 400);
         var7.zoomTo(var7.zoom * Math.pow(1.11, var5), var8 ? var0.p.mx : 344.0, var8 ? var0.p.my : 411.0);
         var0.p.dirty = true;
         return true;
      }
   }

   static boolean drag(Wardrobe var0, class_11909 var1, double var2, double var4) {
      CapeEditor var6 = active(var0);
      if (var0.drag && var1.method_74245() == 0) {
         rotation.merge(var0, Math.hypot(var2, var4), Double::sum);
      }

      if (var6 != null && var6.held && var1.method_74245() == 0) {
         var0.p.move(var1.comp_4798(), var1.comp_4799());
         var6.cx = var6.cx - (var0.p.mx - var6.px) / var6.scale();
         var6.cy = var6.cy - (var0.p.my - var6.py) / var6.scale();
         var6.px = var0.p.mx;
         var6.py = var0.p.my;
         var6.clamp();
         var0.p.dirty = true;
         return true;
      } else {
         return var0.baseDrag(var1, var2, var4);
      }
   }

   static boolean up(Wardrobe var0, class_11909 var1) {
      CapeEditor var2 = drafts.get(var0);
      if (var2 != null) {
         var2.held = false;
      }

      Double var3 = rotation.remove(var0);
      boolean var4 = var0.drag && active(var0) == null && var1.method_74245() == 0 && (var3 == null || var3 <= 2.0);
      if (var4) {
         var0.p.move(var1.comp_4798(), var1.comp_4799());
         var4 = var0.p.over(918, 228, 164, 332);
      }

      boolean var5 = var0.baseUp(var1);
      if (var4 && class_310.method_1551().field_1755 == var0) {
         class_310.method_1551().method_1507(new QuickWheel(var0));
      }

      return var4 || var5;
   }

   static void show(Wardrobe var0) {
      Panel var1 = var0.p;
      CapeEditor var2 = active(var0);
      if (var2 == null) {
         var0.baseCustom();
         if (ClothArt.own() != null) {
            var1.button(454, 120, 144, 37, "Edit crop", false, () -> drop(var0, List.of(ClothArt.location)));
         }

         var1.button(609, 120, 179, 37, "Choose image", true, () -> choose(var0));
      } else {
         var1.button(608, 120, 180, 37, "Change image", false, () -> choose(var0));
         var1.card(188, 169, 600, 525);
         var1.box(217, 209, 254, 404, 14, 12953599);
         var1.thumbnail(var2.result(250, 400), 219, 211, 250, 400, false);
         var1.zone(219, 211, 250, 400, () -> {
            var2.held = true;
            var2.px = var1.mx;
            var2.py = var1.my;
         });
         if (var2.held) {
            for (int var3 = 1; var3 <= 2; var3++) {
               var1.box(219 + 250 * var3 / 3, 211, 1, 400, 0, 12761045);
               var1.box(219, 211 + 400 * var3 / 3, 250, 1, 0, 12761045);
            }
         }

         var1.center("5 × 8   /   Cape crop", 344, 643, 15, 12953599, true, 239);
         var1.text("Crop image", 498, 224, 25, 15987199, true);
         var1.text("Drag the image to move it.", 498, 267, 16, 11052479, false);
         var1.text("Scroll to zoom in or out.", 498, 295, 16, 11052479, false);
         var1.slider("Zoom", Math.round(var2.zoom * 100.0) + "%", 500, 351, 251, (var2.zoom - 1.0) / 5.0, var2x -> {
            var2.zoomTo(1.0 + 5.0 * var2x, 344.0, 411.0);
            var1.dirty = true;
         });
         var1.button(500, 420, 249, 40, "Reset crop", false, () -> {
            var2.resetView();
            var1.dirty = true;
         });
         var1.text("Only the cropped area is saved.", 498, 496, 15, 11052479, false);
         var1.text(Aurora.locker.share ? "Shared when worn on JJTH servers." : "Sharing is off.", 498, 521, 14, 12953599, false);
         var1.button(499, 564, 251, 47, "Save and wear", true, () -> var2.commit(var0));
         var1.button(499, 621, 251, 38, "Cancel", false, () -> cancel(var0));
         if (!var0.note.isEmpty()) {
            var1.center(var0.note, 488, 677, 14, 16759462, true, 570);
         }
      }
   }
}
